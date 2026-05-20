package aes;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;

public class KeyUtil {
    // Generates AES key from string input and key size (128/192/256)
    public static SecretKey getAESKey(String keyStr, int keySize) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = sha.digest(keyStr.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(Arrays.copyOf(keyBytes, keySize / 8), "AES");
    }

    // Generates 16-byte IV for AES modes
    public static IvParameterSpec getIV(String ivStr) {
        byte[] ivBytes = Arrays.copyOf(ivStr.getBytes(StandardCharsets.UTF_8), 16);
        return new IvParameterSpec(ivBytes);
    }
}
