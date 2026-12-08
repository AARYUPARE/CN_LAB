
import java.net.*;
import java.util.Scanner;

public class onebitarqserver {

    public static void main(String[] args) {      

        int expectedSeq = 0;
        boolean dropFirst = false;
        boolean dropped = false;

        try (DatagramSocket server = new DatagramSocket(5000);
            Scanner sc = new Scanner(System.in);) {

            System.out.println("One Bit ARQ Server Started...");
            System.out.println("Server listening on port 5000");

            System.out.print("Simulate loss of first DATA packet? (yes/no): ");
            dropFirst = sc.nextLine().equalsIgnoreCase("yes");

            while (true) {

                byte[] buffer = new byte[1024];

                DatagramPacket packet =
                    new DatagramPacket(buffer, buffer.length);

                server.receive(packet);

                String received = new String(
                    packet.getData(), 0, packet.getLength()
                );

                String[] parts = received.split("\\|", 3);

                if (parts.length != 3 ||
                    !parts[0].equals("DATA") ||
                    !(parts[1].equals("0") || parts[1].equals("1"))) {

                    System.out.println("Invalid frame received!");
                    continue;
                }

                int seq = Integer.parseInt(parts[1]);
                String message = parts[2];

                System.out.println("\nFrame Received: " + received);

                // Simulate packet loss
                if (dropFirst && !dropped) {

                    System.out.println("Simulating packet loss!");
                    System.out.println("Frame discarded without ACK.");

                    dropped = true;
                    continue;
                }

                if (seq == expectedSeq) {

                    System.out.println("Expected Sequence Number: "
                                       + expectedSeq);

                    System.out.println("Frame Accepted!");
                    System.out.println("Received Message: " + message);

                    expectedSeq = 1 - expectedSeq;

                } else {

                    System.out.println("Duplicate Frame Detected!");
                    System.out.println("Frame not delivered again.");
                }

                // Send ACK
                String ack = "ACK|" + seq;

                byte[] ackData = ack.getBytes();

                DatagramPacket ackPacket = new DatagramPacket(
                    ackData,
                    ackData.length,
                    packet.getAddress(),
                    packet.getPort()
                );

                server.send(ackPacket);

                System.out.println("Acknowledgement Sent: " + ack);

                if (message.equals("EXIT")) {
                    System.out.println("Client disconnected.");
                    break;
                }
            }

        } catch (Exception e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
