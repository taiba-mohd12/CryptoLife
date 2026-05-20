package aes;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class AESManager {

    public static void encryptFile(File inputFile, File outputFile, SecretKey key, IvParameterSpec iv,
                                   String transformation, String aesType, String mode) throws Exception {
        byte[] inputBytes = readFileToBytes(inputFile);

        Cipher cipher = Cipher.getInstance(transformation);
        if ("ECB".equalsIgnoreCase(mode)) {
            cipher.init(Cipher.ENCRYPT_MODE, key);
        } else {
            cipher.init(Cipher.ENCRYPT_MODE, key, iv);
        }

        byte[] encryptedBytes = cipher.doFinal(inputBytes);

        // Base64 encode encrypted bytes for safe textual storage
        String base64Encoded = Base64.getEncoder().encodeToString(encryptedBytes);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {
            // Writes metadata
            String metadata = getFileExtension(inputFile.getName()) + "|" + aesType + "|" + mode;
            writer.write(metadata);
            writer.newLine();
            writer.write(base64Encoded);
        }
    }

    public static void decryptFile(File inputFile, File outputFile, SecretKey key, IvParameterSpec iv,
                                   String transformation, String aesType, String mode) throws Exception {
        try (BufferedReader reader = new BufferedReader(new FileReader(inputFile))) {
            String metadata = reader.readLine();
            if (metadata == null || !metadata.contains("|"))
                throw new IllegalArgumentException("Invalid AES file format: missing metadata.");

            StringBuilder base64Content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                base64Content.append(line);
            }

            byte[] encryptedBytes = Base64.getDecoder().decode(base64Content.toString());

            Cipher cipher = Cipher.getInstance(transformation);
            if ("ECB".equalsIgnoreCase(mode)) {
                cipher.init(Cipher.DECRYPT_MODE, key);
            } else {
                cipher.init(Cipher.DECRYPT_MODE, key, iv);
            }

            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            writeBytesToFile(outputFile, decryptedBytes);
        }
    }

    private static byte[] readFileToBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        }
    }

    private static void writeBytesToFile(File file, byte[] bytes) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(bytes);
        }
    }

    private static String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot == -1 || lastDot == filename.length() - 1)
            return "dat";
        return filename.substring(lastDot + 1);
    }
}
