package com.quickchat;

import java.util.Scanner;
import java.util.ArrayList;
public class QuickChat {

    private static final Scanner scanner = new Scanner(System.in);
    private static Login loggedInUser = null;

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("   Welcome to QuickChat            ");
        System.out.println("====================================\n");

        System.out.println("--- REGISTER ---");
        System.out.print("Enter your first name: ");
        String firstName = scanner.nextLine();

        System.out.print("Enter your last name: ");
        String lastName = scanner.nextLine();

        System.out.print("Enter a username (max 5 chars, must include _): ");
        String username = scanner.nextLine();

        System.out.print("Enter a password (8+ chars, uppercase, digit, special): ");
        String password = scanner.nextLine();

        System.out.print("Enter your cell phone (e.g. +27831234567): ");
        String cellPhone = scanner.nextLine();

        Login login = new Login();
        String regResult = login.registerUser(firstName, lastName, username, password, cellPhone);
        System.out.println("\n" + regResult + "\n");

        if (!regResult.contains("Registration successful")) {
            System.out.println("Registration failed. Please restart and try again.");
            return;
        }

        System.out.println("--- LOGIN ---");
        System.out.print("Username: ");
        String loginUser = scanner.nextLine();

        System.out.print("Password: ");
        String loginPass = scanner.nextLine();

        System.out.println("\n" + login.returnLoginStatus(loginUser, loginPass) + "\n");

        if (!login.loginUser(loginUser, loginPass)) {
            System.out.println("Login failed. Exiting.");
            return;
        }

        loggedInUser = login;

        System.out.print("How many messages do you want to send? ");
        int numMessages = 1;
        try {
            numMessages = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number. Defaulting to 1.");
        }

        boolean running = true;
        while (running) {
            System.out.println("\n============================");
            System.out.println("       MAIN MENU            ");
            System.out.println("============================");
            System.out.println("1) Send Messages");
            System.out.println("2) Show Recently Sent Messages");
            System.out.println("3) Stored Messages");
            System.out.println("4) Quit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1": sendMessages(numMessages);         break;
                case "2": System.out.println("Coming Soon."); break;
                case "3": storedMessagesMenu();              break;
                case "4": running = false; System.out.println("Goodbye!"); break;
                default:  System.out.println("Invalid option. Please enter 1-4.");
            }
        }
    }

    private static void sendMessages(int numMessages) {
        Message msgHelper = new Message();

        for (int i = 1; i <= numMessages; i++) {
            System.out.println("\n--- Message " + i + " of " + numMessages + " ---");

            String recipient;
            while (true) {
                System.out.print("Recipient cell number (+27...): ");
                recipient = scanner.nextLine().trim();
                String check = msgHelper.checkRecipientCell(recipient);
                System.out.println(check);
                if (check.contains("successfully")) break;
            }

            String payload;
            while (true) {
                System.out.print("Enter message (max 250 chars): ");
                payload = scanner.nextLine();
                String check = msgHelper.checkMessageLength(payload);
                System.out.println(check);
                if (check.equals("Message ready to send.")) break;
            }

            Message msg = new Message(i, recipient, payload);
            System.out.println("\nMessage ID  : " + msg.getMessageID());
            System.out.println("Message Hash: " + msg.getMessageHash());
            System.out.println("Recipient   : " + msg.getRecipient());
            System.out.println("Message     : " + msg.getMessagePayload());

            System.out.println("\n1) Send Message");
            System.out.println("2) Disregard Message");
            System.out.println("3) Store Message");
            System.out.print("Your choice: ");

            int action = 1;
            try { action = Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Defaulting to Send."); }

            System.out.println(msg.sentMessage(action));
        }

        System.out.println("\nTotal messages sent: " + Message.getSentMessages().size());
    }

    private static void storedMessagesMenu() {
        Message msgHelper = new Message();
        msgHelper.loadStoredMessagesFromJSON();

        boolean back = false;
        while (!back) {
            System.out.println("\n--- STORED MESSAGES MENU ---");
            System.out.println("a) Show all senders & recipients");
            System.out.println("b) Show longest message");
            System.out.println("c) Search by Message ID");
            System.out.println("d) Search by recipient");
            System.out.println("e) Delete message by hash");
            System.out.println("f) Display full report");
            System.out.println("g) Back to main menu");
            System.out.print("Choice: ");

            String sub = scanner.nextLine().trim().toLowerCase();
            switch (sub) {
                case "a":
                    ArrayList<String> recs = Message.getRecipients();
                    if (recs.isEmpty()) { System.out.println("No messages yet."); break; }
                    for (int i = 0; i < recs.size(); i++)
                        System.out.println("Message " + (i + 1) + " -> " + recs.get(i));
                    break;
                case "b":
                    System.out.println("Longest: " + msgHelper.getLongestMessage()); break;
                case "c":
                    System.out.print("Enter Message ID: ");
                    System.out.println(msgHelper.searchByMessageID(scanner.nextLine().trim())); break;
                case "d":
                    System.out.print("Enter recipient number: ");
                    System.out.println(msgHelper.searchByRecipient(scanner.nextLine().trim())); break;
                case "e":
                    System.out.print("Enter message hash to delete: ");
                    System.out.println(msgHelper.deleteMessageByHash(
                            scanner.nextLine().trim().toUpperCase())); break;
                case "f":
                    System.out.println(msgHelper.displayReport()); break;
                case "g":
                    back = true; break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}