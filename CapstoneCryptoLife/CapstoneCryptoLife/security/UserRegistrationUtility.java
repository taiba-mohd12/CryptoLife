package security;

import java.util.Scanner;

public class UserRegistrationUtility {

    public static void main(String[] args) {
        AuthenticationManager auth = new AuthenticationManager();
        Scanner sc = new Scanner(System.in);

        System.out.println("User Registration Utility");

        while (true) {
            System.out.print("Register (1) Sender or (2) Receiver or (0) Exit: ");
            int choice = Integer.parseInt(sc.nextLine().trim());
            if (choice == 0) break;

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            System.out.print("Enter password: ");
            String password = sc.nextLine();

            if (choice == 1) {
                auth.registerSender(username, password);
                System.out.println("Sender registered.");
            } else if (choice == 2) {
                auth.registerReceiver(username, password);
                System.out.println("Receiver registered.");
            } else {
                System.out.println("Invalid choice.");
            }
        }

        sc.close();
        System.out.println("Registration complete.");
    }
}
