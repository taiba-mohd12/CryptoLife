package main;

import encode.XnaEncoder;
import aes.AESManager;
import aes.KeyUtil;
import security.AuthenticationManager;
import security.LivenessRunner;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.File;
import java.util.Scanner;

public class SenderMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthenticationManager auth = new AuthenticationManager();

        // Output directories
        String xnaOutputDir = "C:\\Users\\BEST SOLUTIONS\\Desktop\\OUTPUTS\\Encryption\\ENXNA\\";
        String aesOutputDir = "C:\\Users\\BEST SOLUTIONS\\Desktop\\OUTPUTS\\Encryption\\ENAES\\";

        // Ensure directories exist
        new File(xnaOutputDir).mkdirs();
        new File(aesOutputDir).mkdirs();

        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Enter password: ");
            String password = scanner.nextLine().trim();

            if (!auth.authenticateUser("sender", username, password)) {
                System.out.println("Invalid sender username or password. Exiting...");
                return;
            }

            System.out.println("Running liveness detection for sender...");
            if (!LivenessRunner.runLivenessCheck()) {
                System.out.println("Liveness verification failed on sender side. Access denied.");
                return;
            }
            System.out.println("Sender liveness passed. Proceeding to encryption...");

            System.out.println("\nChoose Input Type:");
            System.out.println("1. Text");
            System.out.println("2. File");
            int inputChoice = Integer.parseInt(scanner.nextLine().trim());

            String timestamp = String.valueOf(System.currentTimeMillis());
            String baseName;
            String xnaOutputPath;

            if (inputChoice == 1) {
                System.out.println("Enter text to encrypt:");
                String inputText = scanner.nextLine();
                baseName = "text_" + timestamp;
                xnaOutputPath = xnaOutputDir + baseName + ".xna";
                XnaEncoder.encryptText(inputText, xnaOutputPath);
            } else if (inputChoice == 2) {
                System.out.println("Enter input file path:");
                String inputFilePath = scanner.nextLine().trim();
                File inputFile = new File(inputFilePath);
                baseName = inputFile.getName().replaceFirst("[.][^.]+$", "") + "_" + timestamp;
                xnaOutputPath = xnaOutputDir + baseName + ".xna";
                XnaEncoder.encryptFile(inputFilePath, xnaOutputPath);
            } else {
                System.out.println("Invalid input choice.");
                return;
            }
            System.out.println("XNA Encryption successful! Output: " + xnaOutputPath);

            int aesChoice = getAESChoice(scanner);
            int keySize = (aesChoice == 1) ? 128 : (aesChoice == 2) ? 192 : 256;
            String aesType = (aesChoice == 1) ? "AES-128" : (aesChoice == 2) ? "AES-192" : "AES-256";

            int modeChoice = getModeChoice(scanner);
            String mode = getModeString(modeChoice);

            System.out.println("Enter AES Key (any string):");
            String keyInput = scanner.nextLine().trim();
            SecretKey secretKey = KeyUtil.getAESKey(keyInput, keySize);
            IvParameterSpec iv = null;
            if (!mode.equals("ECB")) {
                System.out.println("Enter IV:");
                iv = KeyUtil.getIV(scanner.nextLine().trim());
            }

            // AES output file path in ENAES directory
            String aesOutputPath = aesOutputDir + baseName + ".aes";
            String transformation = mode.equals("CTR") ? "AES/CTR/NoPadding" : "AES/" + mode + "/PKCS5Padding";

            AESManager.encryptFile(new File(xnaOutputPath), new File(aesOutputPath), secretKey, iv, transformation, aesType, mode);

            System.out.println("AES Encryption successful! Output: " + aesOutputPath);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static int getAESChoice(Scanner scanner) {
        System.out.println("Choose AES Type:\n1. AES-128\n2. AES-192\n3. AES-256");
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static int getModeChoice(Scanner scanner) {
        System.out.println("Choose AES Mode:\n1. ECB\n2. CBC\n3. CFB\n4. OFB\n5. CTR");
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static String getModeString(int choice) {
        return switch (choice) {
            case 1 -> "ECB";
            case 2 -> "CBC";
            case 3 -> "CFB";
            case 4 -> "OFB";
            case 5 -> "CTR";
            default -> throw new IllegalArgumentException("Invalid mode");
        };
    }
}
