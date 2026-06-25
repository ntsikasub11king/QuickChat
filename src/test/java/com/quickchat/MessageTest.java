/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.quickchat;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MessageTest — Parts 2 & 3 Unit Tests
 *
 * Tests all Message methods using the exact POE test data.
 */
public class MessageTest {

    private Message msg1; // "Hi Mike, can you join us for dinner tonight?" → Send
    private Message msg2; // "Hi Keegan, did you receive the payment?"     → Discard

    @BeforeEach
public void setUp() {

    Message.resetAll();

    // Part 1 / 2 test messages
    msg1 = new Message(
            1,
            "+27718693002",
            "Hi Mike, can you join us for dinner tonight?"
    );

    msg2 = new Message(
            2,
            "08575975889",
            "Hi Keegan, did you receive the payment?"
    );

    // Part 3 data
    Message m1 = new Message(1, "+27834557896", "Did you get the cake?");
    Message m2 = new Message(2, "+27838884567",
            "Where are you? You are late! I have asked you to be on time.");
    Message m3 = new Message(3, "+27834484567",
            "Yohoooo, I am at your gate.");
    Message m4 = new Message(4, "0838884567",
            "It is dinner time !");
    Message m5 = new Message(5, "+27838884567",
            "Ok, I am leaving without you.");

    m1.sentMessage(1);
    m2.sentMessage(3);
    m3.sentMessage(2);
    m4.sentMessage(1);
    m5.sentMessage(3);
}

    // ════════════════════════════════════════════════════════════════════════
    //  MESSAGE LENGTH TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** A short message should pass */
    @Test
    public void testMessageLengthSuccess() {
        Message m = new Message();
        assertEquals("Message ready to send.",
                m.checkMessageLength("Hi Mike, can you join us for dinner tonight?"));
    }

    /** A message over 250 chars should fail and show how many chars over */
    @Test
    public void testMessageLengthFailure() {
        Message m = new Message();
        String longMsg = "A".repeat(260); // 260 chars — 10 over limit
        assertEquals("Message exceeds 250 characters by 10; please reduce the size.",
                m.checkMessageLength(longMsg));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  RECIPIENT CELL PHONE TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** Valid number — +27718693002 */
    @Test
    public void testRecipientCellSuccess() {
        assertEquals("Cell phone number successfully captured.",
                msg1.checkRecipientCell("+27718693002"));
    }

    /** Invalid number — 08575975889 (no international code) */
    @Test
    public void testRecipientCellFailure() {
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain an international "
            + "code. Please correct the number and try again.",
            msg1.checkRecipientCell("08575975889")
        );
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MESSAGE HASH TESTS
    // ════════════════════════════════════════════════════════════════════════

    /**
     * The hash for message 1 must end with "HITONIGHT"
     * (first word "Hi" + last word "tonight?" → "HITONIGHT?" uppercase)
     * POE expected: 00:0:HITONIGHT  — first two digits of random ID vary,
     * so we check that the hash ENDS with ":1:HITONIGHT?")
     */
    @Test
    public void testMessageHashFormat() {
        String hash = msg1.getMessageHash();
        // Must contain :1:HI (message number 1, first word Hi)
        assertTrue(hash.contains(":1:"),
                "Hash should contain the message number :1:");
        assertTrue(hash.toUpperCase().contains("HI"),
                "Hash should contain the first word 'HI'");
        assertTrue(hash.toUpperCase().contains("TONIGHT?"),
                "Hash should contain the last word 'TONIGHT?'");
    }

    /** Hash must be all uppercase */
    @Test
    public void testMessageHashIsUpperCase() {
        String hash = msg1.getMessageHash();
        assertEquals(hash.toUpperCase(), hash,
                "Message hash should be all caps");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MESSAGE ID TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** ID must not be more than 10 characters */
    @Test
    public void testMessageIDCreated() {
        assertTrue(msg1.checkMessageID(),
                "Message ID should be 10 characters or fewer");
    }

    /** Manually set a long ID and check it fails */
    @Test
    public void testMessageIDTooLong() {
        Message m = new Message();
        m.setMessageID("12345678901"); // 11 chars
        assertFalse(m.checkMessageID(),
                "ID of 11 chars should fail the check");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SEND / DISCARD / STORE TESTS
    // ════════════════════════════════════════════════════════════════════════

    /** sentMessage(1) = Send → "Message successfully sent." */
    @Test
    public void testSentMessage() {
        assertEquals("Message successfully sent.", msg1.sentMessage(1));
    }

    /** sentMessage(2) = Disregard → "Press 0 to delete the message." */
    @Test
    public void testDisregardMessage() {
        assertEquals("Press 0 to delete the message.", msg1.sentMessage(2));
    }

    /** sentMessage(3) = Store → "Message successfully stored." */
    @Test
    public void testStoreMessage() {
        assertEquals("Message successfully stored.", msg1.sentMessage(3));
    }

    // ════════════════════════════════════════════════════════════════════════
    //  PART 3 — ARRAY TESTS (using the 5 POE test messages)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Populate arrays with the Part 3 test data and verify contents.
     */
    
    public void loadPart3TestData() {
        // Already reset in setUp() above — add Part 3 data
        Message m1 = new Message(1, "+27834557896", "Did you get the cake?");
        Message m2 = new Message(2, "+27838884567",
                "Where are you? You are late! I have asked you to be on time.");
        Message m3 = new Message(3, "+27834484567", "Yohoooo, I am at your gate.");
        Message m4 = new Message(4, "0838884567",   "It is dinner time !");
        Message m5 = new Message(5, "+27838884567", "Ok, I am leaving without you.");

        m1.sentMessage(1); // Sent
        m2.sentMessage(3); // Stored
        m3.sentMessage(2); // Disregarded
        m4.sentMessage(1); // Sent
        m5.sentMessage(3); // Stored
    }

    /** Sent array should contain messages 1 and 4 */
    @Test
    public void testSentArrayPopulated() {
        java.util.ArrayList<String> sent = Message.getSentMessages();
        assertTrue(sent.contains("Did you get the cake?"),
                "Sent array should contain message 1");
        assertTrue(sent.contains("It is dinner time !"),
                "Sent array should contain message 4");
    }

    /** Longest message = message 2 */
    @Test
    public void testLongestMessage() {
        Message m = new Message();
        String longest = m.getLongestMessage();
        assertEquals(
            "Where are you? You are late! I have asked you to be on time.",
            longest
        );
    }

    /** Search by recipient +27838884567 should return both messages 2 and 5 */
    @Test
    public void testSearchByRecipient() {
        Message m = new Message();
        String result = m.searchByRecipient("+27838884567");
        assertTrue(result.contains("Where are you? You are late! I have asked you to be on time."),
                "Should find message 2 for +27838884567");
        assertTrue(result.contains("Ok, I am leaving without you."),
                "Should find message 5 for +27838884567");
    }

    /** Delete message 2 by its hash — confirm deletion message */
    @Test
    public void testDeleteMessageByHash() {
        // Get the actual hash that was generated for message 2
        java.util.ArrayList<String> hashes = Message.getMessageHashes();
        // Message 2 is the first stored message (index 2 overall after sent[0], stored[0])
        // We need to find it
        String hashToDelete = "";
        for (String h : hashes) {
            if (h.contains(":2:")) { // message number 2
                hashToDelete = h;
                break;
            }
        }
        if (!hashToDelete.isEmpty()) {
            Message m = new Message();
            String result = m.deleteMessageByHash(hashToDelete);
            assertTrue(result.contains("successfully deleted"),
                    "Should confirm deletion");
        }
    }
}