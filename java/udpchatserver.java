
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

public class udpchatserver {

    private static final int PORT = 5000;

    // Stores username and client address
    private static final ConcurrentHashMap<String, InetSocketAddress> clients =
            new ConcurrentHashMap<>();

    // Queue for messages waiting to be broadcast
    private static final BlockingQueue<String> messageQueue =
            new LinkedBlockingQueue<>();

    public static void main(String[] args) {

        try (DatagramSocket serverSocket = new DatagramSocket(PORT)) {

            System.out.println("UDP Chat Server started on port " + PORT);

            // Thread 1: Broadcast messages
            Thread broadcaster = new Thread(() -> {
                while (true) {
                    try {
                        String message = messageQueue.take();
                        byte[] data = message.getBytes(StandardCharsets.UTF_8);

                        for (InetSocketAddress address : clients.values()) {
                            DatagramPacket packet = new DatagramPacket(
                                    data, data.length,
                                    address.getAddress(), address.getPort()
                            );
                            serverSocket.send(packet);
                        }

                    } catch (Exception e) {
                        System.out.println("Broadcast error: " + e.getMessage());
                    }
                }
            });

            broadcaster.start();

            // Main thread: Receive messages from clients
            while (true) {

                byte[] buffer = new byte[2048];

                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                serverSocket.receive(packet);

                String received = new String(
                        packet.getData(), 0, packet.getLength(),
                        StandardCharsets.UTF_8
                );

                InetSocketAddress clientAddress =
                        new InetSocketAddress(
                                packet.getAddress(), packet.getPort()
                        );

                String[] parts = received.split("\\|", 3);

                if (parts.length < 2) {
                    continue;
                }

                String command = parts[0];
                String username = parts[1];

                if (command.equals("JOIN")) {

                    clients.put(username, clientAddress);

                    System.out.println(username + " joined the chat.");

                    messageQueue.offer(
                            username + " joined the chat."
                    );

                } else if (command.equals("MSG") && parts.length == 3) {

                    String message = parts[2];

                    System.out.println(username + ": " + message);

                    messageQueue.offer(username + ": " + message);

                } else if (command.equals("EXIT")) {

                    clients.remove(username);

                    System.out.println(username + " left the chat.");

                    messageQueue.offer(
                            username + " left the chat."
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}

/*
SAMPLE OUTPUT:

UDP Chat Server started on port 5000
Aary joined the chat.
Rahul joined the chat.
Aary: Hello everyone!
Rahul: Hi Aary!
Aary left the chat.
*/
