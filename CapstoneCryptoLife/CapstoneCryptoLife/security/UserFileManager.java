package security;

import java.io.*;

public class UserFileManager {

    public static void saveUser(String filePath, String username, String password) {
        try (FileWriter fw = new FileWriter(filePath, true)) {
            String salt = PasswordUtils.generateSalt();
            String hash = PasswordUtils.hashPassword(password, salt);
            fw.write(username + ":" + salt + ":" + hash + "\n");
        } catch (IOException e) {
            throw new RuntimeException("Error saving user credentials", e);
        }
    }

    public static boolean verifyUser(String filePath, String username, String password) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                if (parts.length == 3 && parts[0].equals(username)) {
                    String salt = parts[1];
                    String storedHash = parts[2];
                    return PasswordUtils.verifyPassword(password, salt, storedHash);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Error verifying user", e);
        }
        return false;
    }
}
