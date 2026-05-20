package utils;

import java.util.HashMap;
import java.util.Map;

public class BinaryUtils {
    private static final Map<String, String> binaryToXnaMap = new HashMap<>();
    private static final Map<String, String> xnaToBinaryMap = new HashMap<>();

    static {
        binaryToXnaMap.put("111", "A");
        binaryToXnaMap.put("110", "B");
        binaryToXnaMap.put("101", "C");
        binaryToXnaMap.put("100", "G");
        binaryToXnaMap.put("011", "P");
        binaryToXnaMap.put("010", "S");
        binaryToXnaMap.put("001", "T");
        binaryToXnaMap.put("000", "Z");
        for (Map.Entry<String, String> entry : binaryToXnaMap.entrySet()) {
            xnaToBinaryMap.put(entry.getValue(), entry.getKey());
        }
    }

    public static String textToBinary(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            String bin = String.format("%8s", Integer.toBinaryString(c)).replace(' ', '0');
            sb.append(bin);
        }
        System.out.println("[Debug] textToBinary length: " + sb.length());
        return sb.toString();
    }

    public static String bytesToBinary(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            String bin = String.format("%8s", Integer.toBinaryString(b & 0xFF)).replace(' ', '0');
            sb.append(bin);
        }
        System.out.println("[Debug] bytesToBinary length: " + sb.length());
        return sb.toString();
    }

    public static byte[] binaryToBytes(String binary) {
        int byteCount = binary.length() / 8;
        System.out.println("[Debug] binaryToBytes total bits: " + binary.length() + " byteCount: " + byteCount);
        byte[] bytes = new byte[byteCount];
        for (int i = 0; i < byteCount; i++) {
            String byteStr = binary.substring(i * 8, (i + 1) * 8);
            bytes[i] = (byte) Integer.parseInt(byteStr, 2);
        }
        return bytes;
    }

    public static String padBinary(String binary, int blockSize) {
        int remainder = binary.length() % blockSize;
        if (remainder == 0) return binary;
        int padding = blockSize - remainder;
        String padded = binary + "0".repeat(padding);
        System.out.println("[Debug] padBinary padded length from " + binary.length() + " to " + padded.length());
        return padded;
    }

    public static String removePadding(String binary, int blockSize) {
        int length = binary.length();
        while (length > 0 && binary.charAt(length - 1) == '0') {
            length--;
            if (length % 8 == 0) {
                break;
            }
        }
        length = (length / 8) * 8;
        System.out.println("[Debug] removePadding trimmed length: " + length);
        return binary.substring(0, length);
    }

    public static String binaryToXna(String binary) {
        String reversedBinary = new StringBuilder(binary).reverse().toString();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < reversedBinary.length(); i += 3) {
            String chunk = reversedBinary.substring(i, i + 3);
            String mapped = binaryToXnaMap.get(chunk);
            if (mapped == null) throw new IllegalArgumentException("Invalid binary chunk: " + chunk);
            sb.append(mapped);
        }
        System.out.println("[Debug] binaryToXna output length: " + sb.length());
        return sb.toString();
    }

    public static String xnaToBinary(String encoded) {
        StringBuilder sb = new StringBuilder();
        for (char c : encoded.toCharArray()) {
            String mapped = xnaToBinaryMap.get(String.valueOf(c));
            if (mapped == null) throw new IllegalArgumentException("Invalid XNA symbol: " + c);
            sb.append(mapped);
        }
        String reversed = sb.reverse().toString();
        System.out.println("[Debug] xnaToBinary length after reverse: " + reversed.length());
        return reversed;
    }
}
