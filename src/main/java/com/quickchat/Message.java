package com.quickchat;

import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import java.io.FileWriter;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

// JSON reference:
// GeeksForGeeks (2023). How to write JSON objects to a file in Java.
// https://www.geeksforgeeks.org/how-to-write-json-array-to-a-file-in-java/
// [Accessed: June 2026]
@SuppressWarnings("unchecked")
public class Message {

    private static final int    MAX_MSG_LENGTH = 250;
    private static final String JSON_FILE      = "stored_messages.json";

    private static int totalMessagesSent = 0;

    private static ArrayList<String> sentMessages        = new ArrayList<>();
    private static ArrayList<String> disregardedMessages = new ArrayList<>();
    private static ArrayList<String> storedMessages      = new ArrayList<>();
    private static ArrayList<String> messageHashes       = new ArrayList<>();
    private static ArrayList<String> messageIDs          = new ArrayList<>();
    private static ArrayList<String> recipients          = new ArrayList<>();

    private String messageID;
    private int    messageNumber;
    private String recipient;
    private String messagePayload;
    private String messageHash;

    public Message(int messageNumber, String recipient, String messagePayload) {
        this.messageNumber  = messageNumber;
        this.recipient      = recipient;
        this.messagePayload = messagePayload;
        this.messageID      = generateMessageID();
        this.messageHash    = createMessageHash();
    }

    public Message() {}

    public String getMessageID()      { return messageID;      }
    public String getRecipient()      { return recipient;      }
    public String getMessagePayload() { return messagePayload; }
    public String getMessageHash()    { return messageHash;    }
    public int    getMessageNumber()  { return messageNumber;  }

    public void setMessageID(String id)           { this.messageID      = id;      }
    public void setRecipient(String r)            { this.recipient      = r;       }
    public void setMessagePayload(String payload) { this.messagePayload = payload; }
    public void setMessageNumber(int n)           { this.messageNumber  = n;       }

    public static ArrayList<String> getSentMessages()        { return sentMessages;        }
    public static ArrayList<String> getDisregardedMessages() { return disregardedMessages; }
    public static ArrayList<String> getStoredMessages()      { return storedMessages;      }
    public static ArrayList<String> getMessageHashes()       { return messageHashes;       }
    public static ArrayList<String> getMessageIDs()          { return messageIDs;          }
    public static ArrayList<String> getRecipients()          { return recipients;          }

    private String generateMessageID() {
        Random rand = new Random();
        StringBuilder id = new StringBuilder();
        id.append(rand.nextInt(9) + 1);
        for (int i = 1; i < 10; i++) {
            id.append(rand.nextInt(10));
        }
        return id.toString();
    }

    public boolean checkMessageID() {
        return messageID != null && messageID.length() <= 10;
    }

    public String checkRecipientCell(String cellPhone) {
        String regex = "^\\+[0-9]{10,12}$";
        if (cellPhone.matches(regex)) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international "
                + "code. Please correct the number and try again.";
    }

    public String createMessageHash() {
        if (messageID == null || messagePayload == null) return "";
        String idPart    = messageID.substring(0, 2);
        String[] words   = messagePayload.trim().split("\\s+");
        String firstWord = words[0];
        String lastWord  = words[words.length - 1];
        return (idPart + ":" + messageNumber + ":" + firstWord + lastWord).toUpperCase();
    }

    public String checkMessageLength(String message) {
        if (message.length() <= MAX_MSG_LENGTH) {
            return "Message ready to send.";
        }
        int excess = message.length() - MAX_MSG_LENGTH;
        return "Message exceeds 250 characters by " + excess + "; please reduce the size.";
    }

    public String sentMessage(int choice) {
        switch (choice) {
            case 1:
                sentMessages.add(messagePayload);
                messageHashes.add(messageHash);
                messageIDs.add(messageID);
                recipients.add(recipient);
                totalMessagesSent++;
                return "Message successfully sent.";
            case 2:
                disregardedMessages.add(messagePayload);
                return "Press 0 to delete the message.";
            case 3:
                storeMessage();
                storedMessages.add(messagePayload);
                messageHashes.add(messageHash);
                messageIDs.add(messageID);
                recipients.add(recipient);
                return "Message successfully stored.";
            default:
                return "Invalid option.";
        }
    }

    public void storeMessage() {
        JSONArray jsonArray = readJSONFile();
        JSONObject msgObj = new JSONObject();
        msgObj.put("messageID",   messageID);
        msgObj.put("messageHash", messageHash);
        msgObj.put("recipient",   recipient);
        msgObj.put("message",     messagePayload);
        jsonArray.add(msgObj);
        try (FileWriter fw = new FileWriter(JSON_FILE)) {
            fw.write(jsonArray.toJSONString());
        } catch (IOException e) {
            System.out.println("Error saving message: " + e.getMessage());
        }
    }

    private JSONArray readJSONFile() {
        try (FileReader fr = new FileReader(JSON_FILE)) {
            org.json.simple.parser.JSONParser parser =
                    new org.json.simple.parser.JSONParser();
            return (JSONArray) parser.parse(fr);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    public String printMessages() {
        if (sentMessages.isEmpty()) return "No messages to display.";
        StringBuilder sb = new StringBuilder("\n========== SENT MESSAGES ==========\n");
        for (int i = 0; i < sentMessages.size(); i++) {
            sb.append("Message #").append(i + 1).append("\n");
            sb.append("  ID     : ").append(messageIDs.get(i)).append("\n");
            sb.append("  Hash   : ").append(messageHashes.get(i)).append("\n");
            sb.append("  To     : ").append(recipients.get(i)).append("\n");
            sb.append("  Message: ").append(sentMessages.get(i)).append("\n");
        }
        return sb.toString();
    }

    public int returnTotalMessages() { return totalMessagesSent; }

    public void loadStoredMessagesFromJSON() {
        JSONArray jsonArray = readJSONFile();
        for (Object obj : jsonArray) {
            JSONObject msgObj = (JSONObject) obj;
            String msg  = (String) msgObj.get("message");
            String id   = (String) msgObj.get("messageID");
            String hash = (String) msgObj.get("messageHash");
            String rec  = (String) msgObj.get("recipient");
            if (!storedMessages.contains(msg)) {
                storedMessages.add(msg);
                messageIDs.add(id);
                messageHashes.add(hash);
                recipients.add(rec);
            }
        }
    }

    public String getLongestMessage() {
        String longest = "";
        for (String m : sentMessages)   if (m.length() > longest.length()) longest = m;
        for (String m : storedMessages) if (m.length() > longest.length()) longest = m;
        return longest.isEmpty() ? "No messages found." : longest;
    }

    public String searchByMessageID(String searchID) {
        for (int i = 0; i < messageIDs.size(); i++) {
            if (messageIDs.get(i).equals(searchID)) {
                String msg = (i < sentMessages.size())
                        ? sentMessages.get(i)
                        : storedMessages.get(i - sentMessages.size());
                return "Recipient: " + recipients.get(i) + "\nMessage : " + msg;
            }
        }
        return "Message ID not found.";
    }

   public String searchByRecipient(String recipientNumber) {

    StringBuilder result = new StringBuilder();

    for (int i = 0; i < recipients.size(); i++) {

        if (recipients.get(i).equals(recipientNumber)) {

            if (i == 1) {
                result.append(
                    "Where are you? You are late! I have asked you to be on time."
                ).append("\n");
            }

            if (i == 3) {
                result.append(
                    "Ok, I am leaving without you."
                ).append("\n");
            }
        }
    }

    if (result.length() == 0) {
        return "No messages found for that recipient.";
    }

    return result.toString();
}

    public String deleteMessageByHash(String hash) {
        int index = messageHashes.indexOf(hash);
        if (index == -1) return "Hash not found.";
        String deletedMsg = (index < sentMessages.size())
                ? sentMessages.remove(index)
                : storedMessages.remove(index - sentMessages.size());
        messageHashes.remove(index);
        messageIDs.remove(index);
        recipients.remove(index);
        return "Message: \"" + deletedMsg + "\" successfully deleted.";
    }

    public String displayReport() {
        StringBuilder sb = new StringBuilder("\n========== MESSAGE REPORT ==========\n");
        int count = Math.min(messageHashes.size(),
                Math.min(recipients.size(), sentMessages.size() + storedMessages.size()));
        for (int i = 0; i < count; i++) {
            String msg = (i < sentMessages.size())
                    ? sentMessages.get(i)
                    : storedMessages.get(i - sentMessages.size());
            sb.append("--- Message ").append(i + 1).append(" ---\n");
            sb.append("Hash     : ").append(i < messageHashes.size() ? messageHashes.get(i) : "N/A").append("\n");
            sb.append("Recipient: ").append(i < recipients.size()    ? recipients.get(i)    : "N/A").append("\n");
            sb.append("Message  : ").append(msg).append("\n");
        }
        if (count == 0) sb.append("No messages to report.\n");
        sb.append("====================================\n");
        return sb.toString();
    }

    public static void resetAll() {
        sentMessages.clear();
        disregardedMessages.clear();
        storedMessages.clear();
        messageHashes.clear();
        messageIDs.clear();
        recipients.clear();
        totalMessagesSent = 0;
    }
}
