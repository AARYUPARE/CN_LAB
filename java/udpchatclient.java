
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class udpchatclient {

    private static final String SERVER_IP = "127.0.0.1";
    private static final int SERVER_PORT = 5000;

    public static void main(String[] args) {

        try {
            DatagramSocket socket = new DatagramSocket();

            InetAddress serverAddress =
                    InetAddress.getByName(SERVER_IP);

            Scanner sc = new Scanner(System.in);

            System.out.print("Enter your username: ");
            String username = sc.nextLine();

            // Register with server
            sendMessage(socket, serverAddress,
                    "JOIN|" + username);

            System.out.println("Connected to UDP Chat!");
            System.out.println("Type /exit to leave the chat.");

            // Thread to receive messages
            Thread receiver = new Thread(() -> {

                try {
                    while (!socket.isClosed()) {

                        byte[] buffer = new byte[2048];

                        DatagramPacket packet =
                                new DatagramPacket(buffer, buffer.length);

                        socket.receive(packet);

                        String message = new String(
                                packet.getData(), 0, packet.getLength(),
                                StandardCharsets.UTF_8
                        );

                        System.out.println("\n" + message);
                        System.out.print("You: ");
                    }

                } catch (SocketException e) {
                    // Socket closed when user exits
                } catch (Exception e) {
                    System.out.println(
                            "Receive error: " + e.getMessage()
                    );
                }
            });

            receiver.start();

            // Main thread sends messages
            while (true) {

                System.out.print("You: ");
                String message = sc.nextLine();

                if (message.equalsIgnoreCase("/exit")) {

                    sendMessage(socket, serverAddress,
                            "EXIT|" + username);

                    break;
                }

                sendMessage(socket, serverAddress,
                        "MSG|" + username + "|" + message);
            }

            socket.close();
            sc.close();

            System.out.println("Disconnected from chat.");

        } catch (Exception e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }

    private static void sendMessage(
            DatagramSocket socket,
            InetAddress address,
            String message) throws Exception {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, address, SERVER_PORT
        );

        socket.send(packet);
    }
}

/*
SAMPLE INPUT:

Enter your username: Aary
You: Hello everyone!
You: How are you?
You: /exit
*/
