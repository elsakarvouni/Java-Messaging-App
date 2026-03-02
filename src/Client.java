import java.io.*;
import java.net.*;

public class Client {

    public static void main(String[] args) throws IOException {
        if (args.length < 3) {
            System.out.println("Usage: java Client <ip> <port> <fn_id> <args>");
            return;
        }

        String ip = args[0];
        int port_number = Integer.parseInt(args[1]);
        int fn_id = Integer.parseInt(args[2]);
        String input = String.join(",", args);

        Socket s = new Socket(ip, port_number);
        DataInputStream dis = new DataInputStream(s.getInputStream());
        DataOutputStream dos = new DataOutputStream(s.getOutputStream());

        dos.writeUTF(input);

        String out;
        String[] output;

        switch (fn_id) {
            case 1, 3, 5, 6:
                out = dis.readUTF();
                System.out.println(out);
                break;

            case 2, 4:
                out = dis.readUTF();
                if (out.equals("Invalid Auth Token")) {
                    System.out.println(out);
                } else if (!out.isEmpty()) {
                    output = out.split(",");
                    for (String line : output) {
                        System.out.println(line);
                    }
                }
                break;
        }

        dos.close();
        dis.close();
        s.close();
    }
}