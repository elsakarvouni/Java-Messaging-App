import java.io.*;
import java.net.*;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {

    private static int token = 1000;
    private static int mID = 1;

    private static List<Account> accounts = new CopyOnWriteArrayList<>();

    public static class Account {
        String username;
        int authToken;
        List<Message> messageBox;

        public Account(String username, int authToken) {
            this.username = username;
            this.authToken = authToken;
            this.messageBox = new ArrayList<>();
        }
    }

    public static class Message {
        boolean isRead;
        String sender, receiver, body;
        int id;

        public Message(boolean isRead, String sender, String receiver, String body) {
            this.body = body;
            this.id = mID++;
            this.receiver = receiver;
            this.isRead = isRead;
            this.sender = sender;
        }
    }

    //Δημιουργία λογαριασμού
    public static int createAccount(String username) {
        //Έλεγχος χαρακτήρων
        for (int i = 0; i < username.length(); i++) {
            char char1 = username.charAt(i);
            if ((char1 < 'a' || char1 > 'z') && (char1 < 'A' || char1 > 'Z') && (char1 < '0' || char1 > '9') && char1 != '_') {
                return 0;
            }
        }

        //Έλεγχος αν υπάρχει ήδη
        for (Account acc : accounts) {
            if (username.equals(acc.username)) {
                return 1; // User exists
            }
        }
        token++;
        return token;
    }

    //Εμφάνιση λογαριασμών
    public static List<String> showAccounts() {
        List<String> usernames = new ArrayList<>();
        for (int i = 0; i < accounts.size(); i++) {
            usernames.add((i + 1) + ". " + accounts.get(i).username);
        }
        return usernames;
    }

    //Εύρεση index παραλήπτη
    public static int findRecipientIndex(String recipient) {
        for (int k = 0; k < accounts.size(); k++) {
            if (recipient.equals(accounts.get(k).username)) {
                return k;
            }
        }
        return -1;
    }

    //Εμφάνιση Inbox
    public static List<String> showInbox(int token) {
        List<String> res = new ArrayList<>();
        for (Account acc : accounts) {
            if (acc.authToken == token) {
                for (Message msg : acc.messageBox) {
                    StringBuilder str = new StringBuilder();
                    str.append(msg.id).append(". from: ").append(msg.sender);
                    if (!msg.isRead) {
                        str.append("*");
                    }
                    res.add(str.toString());
                }
            }
        }
        return res;
    }

    //Ανάγνωση μηνύματος
    public static String readMessage(int id, int token) {
        for (Account acc : accounts) {
            if (acc.authToken == token) {
                for (Message msg : acc.messageBox) {
                    if (id == msg.id) {
                        msg.isRead = true;
                        return "(" + msg.sender + ") " + msg.body;
                    }
                }
            }
        }
        return "Message ID does not exist";
    }

    //Διαγραφή μηνύματος
    public static String deleteMessage(int token, int id) {
        for (Account acc : accounts) {
            if (acc.authToken == token) {
                for (int j = 0; j < acc.messageBox.size(); j++) {
                    if (id == acc.messageBox.get(j).id) {
                        acc.messageBox.remove(j);
                        return "OK";
                    }
                }
            }
        }
        return "Message does not exist";
    }

    //Έλεγχος αν υπάρχει το token
    public static boolean exists(int token) {
        for (Account acc : accounts) {
            if (token == acc.authToken) {
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) throws IOException {
        if (args.length == 0) {
            System.out.println("Please provide a port number.");
            return;
        }

        int port_number = Integer.parseInt(args[0]);
        ServerSocket ss = new ServerSocket(port_number);
        System.out.println("Server started on port " + port_number);

        while (true) {
            Socket s = ss.accept();
            new Thread(() -> {
                try {
                    DataInputStream dis = new DataInputStream(s.getInputStream());
                    DataOutputStream dos = new DataOutputStream(s.getOutputStream());

                    String in = dis.readUTF();
                    String[] input = in.split(",");

                    int fn_id = Integer.parseInt(input[2]);
                    int auth_token;
                    int message_id;

                    switch (fn_id) {
                        case 1:
                            String newUsername = input[3];
                            int result = createAccount(newUsername);
                            if (result == 0) { dos.writeUTF("Invalid Username"); }
                            else if (result == 1) { dos.writeUTF("Sorry, the user already exists"); }
                            else {
                                accounts.add(new Account(newUsername, result));
                                dos.writeUTF(Integer.toString(result));
                            }
                            break;

                        case 2:
                            auth_token = Integer.parseInt(input[3]);
                            if (!exists(auth_token)) {
                                dos.writeUTF("Invalid Auth Token");
                            } else {
                                List<String> userList = showAccounts();
                                dos.writeUTF(String.join(",", userList));
                            }
                            break;

                        case 3:
                            auth_token = Integer.parseInt(input[3]);
                            String recipient = input[4];

                            StringBuilder bodyBuilder = new StringBuilder();
                            for (int k = 5; k < input.length; k++) {
                                bodyBuilder.append(input[k]);
                                if (k < input.length - 1) bodyBuilder.append(",");
                            }
                            String message_body = bodyBuilder.toString();

                            if (!exists(auth_token)) {
                                dos.writeUTF("Invalid Auth Token");
                            } else {
                                int recipientIndex = findRecipientIndex(recipient);
                                if (recipientIndex == -1) {
                                    dos.writeUTF("User does not exist");
                                } else {
                                    String senderName = "";
                                    for (Account acc : accounts) {
                                        if (acc.authToken == auth_token) senderName = acc.username;
                                    }
                                    Message m = new Message(false, senderName, recipient, message_body);
                                    accounts.get(recipientIndex).messageBox.add(m);
                                    dos.writeUTF("OK");
                                }
                            }
                            break;

                        case 4:
                            auth_token = Integer.parseInt(input[3]);
                            if (!exists(auth_token)) {
                                dos.writeUTF("Invalid Auth Token");
                            } else {
                                List<String> inbox = showInbox(auth_token);
                                dos.writeUTF(String.join(",", inbox));
                            }
                            break;

                        case 5:
                            auth_token = Integer.parseInt(input[3]);
                            message_id = Integer.parseInt(input[4]);
                            if (!exists(auth_token)) {
                                dos.writeUTF("Invalid Auth Token");
                            } else {
                                dos.writeUTF(readMessage(message_id, auth_token));
                            }
                            break;

                        case 6:
                            auth_token = Integer.parseInt(input[3]);
                            message_id = Integer.parseInt(input[4]);
                            if (!exists(auth_token)) {
                                dos.writeUTF("Invalid Auth Token");
                            } else {
                                dos.writeUTF(deleteMessage(auth_token, message_id));
                            }
                            break;
                    }

                    dis.close();
                    dos.flush();
                    dos.close();
                    s.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}