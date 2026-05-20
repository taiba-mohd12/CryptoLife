package main;

import decode.XnaDecoder;
import aes.AESManager;
import aes.KeyUtil;
import security.AuthenticationManager;
import security.LivenessRunner;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Scanner;

public class ReceiverMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthenticationManager auth = new AuthenticationManager();

        // Updated fixed directories
        String aesInputDir = "C:\\Users\\BEST SOLUTIONS\\Desktop\\OUTPUTS\\Encryption\\ENAES\\";
        String xnaOutputDir = "C:\\Users\\BEST SOLUTIONS\\Desktop\\OUTPUTS\\Decryption\\DEXNA\\";
        String finalOutputDir = "C:\\Users\\BEST SOLUTIONS\\Desktop\\OUTPUTS\\Decryption\\Outputs\\";

        // Create required directories if they don't exist
        new File(aesInputDir).mkdirs();
        new File(xnaOutputDir).mkdirs();
        new File(finalOutputDir).mkdirs();

        try {
            System.out.print("Enter username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Enter password: ");
            String password = scanner.nextLine().trim();

            if (!auth.authenticateUser("receiver", username, password)) {
                System.out.println("Invalid receiver username or password. Exiting...");
                return;
            }

            System.out.println("Running liveness detection for receiver...");
            boolean isLivenessPassed = LivenessRunner.runLivenessCheck();
            if (!isLivenessPassed) {
                System.out.println("Liveness verification failed on receiver side. Access denied.");
                return;
            }
            System.out.println("Receiver liveness passed. Proceeding to decryption...");

            File inputFolder = new File(aesInputDir);
            File[] files = inputFolder.listFiles((dir, name) -> name.toLowerCase().endsWith(".aes"));

            if (files == null || files.length == 0) {
                System.out.println("No AES files found in input folder.");
                return;
            }

            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            String aesInputPath = files[0].getAbsolutePath();
            String aesInputFileName = files[0].getName();

            String baseName = aesInputFileName.replaceFirst("[.][^.]+$", "");
            String xnaOutputPath = xnaOutputDir + baseName + ".xna";
            String restoredFilePath = finalOutputDir + baseName + "_restored";

            BufferedReader reader = new BufferedReader(new FileReader(aesInputPath));
            String metadata = reader.readLine();
            reader.close();

            if (metadata == null || !metadata.contains("|")) {
                System.out.println("Invalid AES file format: missing metadata.");
                return;
            }
            String[] parts = metadata.split("\\|");
            if (parts.length < 3) {
                System.out.println("Invalid AES metadata.");
                return;
            }
            String aesType = parts[1];
            String mode = parts[2];
            int keySize = aesType.equals("AES-128") ? 128 : aesType.equals("AES-192") ? 192 : 256;

            System.out.println("Detected AES type: " + aesType + ", mode: " + mode);

            System.out.println("Enter AES Key:");
            SecretKey secretKey = KeyUtil.getAESKey(scanner.nextLine().trim(), keySize);
            IvParameterSpec iv = null;
            if (!mode.equals("ECB")) {
                System.out.println("Enter IV:");
                iv = KeyUtil.getIV(scanner.nextLine().trim());
            }

            String transformation = mode.equals("CTR") ? "AES/CTR/NoPadding" : "AES/" + mode + "/PKCS5Padding";

            AESManager.decryptFile(new File(aesInputPath), new File(xnaOutputPath), secretKey, iv, transformation, aesType, mode);

            String restoredFileFull = XnaDecoder.decryptFileWithCustomPath(xnaOutputPath, restoredFilePath);

            System.out.println("Final Decryption successful! Restored file: " + restoredFileFull);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}
