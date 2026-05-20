package security;

public class AuthenticationManager {

    private final String senderFile = "C:\\Users\\BEST SOLUTIONS\\Desktop\\CapstoneCryptoLife\\Sender\\users\\sender.hash";
    private final String receiverFile = "C:\\Users\\BEST SOLUTIONS\\Desktop\\CapstoneCryptoLife\\Receiver\\users\\receiver.hash";

    public void registerSender(String username, String password) {
        UserFileManager.saveUser(senderFile, username, password);
    }

    public void registerReceiver(String username, String password) {
        UserFileManager.saveUser(receiverFile, username, password);
    }

    public boolean authenticateSender(String username, String password) {
        return UserFileManager.verifyUser(senderFile, username, password);
    }

    public boolean authenticateReceiver(String username, String password) {
        return UserFileManager.verifyUser(receiverFile, username, password);
    }

    // Added method to authenticate based on role
    public boolean authenticateUser(String role, String username, String password) {
        if ("sender".equalsIgnoreCase(role)) {
            return authenticateSender(username, password);
        } else if ("receiver".equalsIgnoreCase(role)) {
            return authenticateReceiver(username, password);
        }
        return false;
    }
}
