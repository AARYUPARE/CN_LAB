
import java.net.*;
import java.util.Scanner;

public class selectiverepeatserver {

    static int totalPackets;
    static int windowSize;
    static int failPacket;
    static boolean failureUsed = false;

    static DatagramSocket server;
    static InetAddress clientAddress;
    static int clientPort;

    static boolean[] acked;

    static void sendPacket(int packet) throws Exception {

        System.out.println("Sender   -> Sending Packet " + packet);

        // Simulate packet loss only once
        if (packet == failPacket && !failureUsed) {

            failureUsed = true;

            System.out.println("Receiver <- Packet " + packet
                               + " FAILED / LOST");

            System.out.println("Receiver <- ACK " + packet
                               + " NOT RECEIVED");

            return;
        }

        String message = "DATA|" + packet;

        byte[] data = message.getBytes();

        DatagramPacket dp = new DatagramPacket(
            data, data.length, clientAddress, clientPort
        );

        server.send(dp);
    }

    static void selectiveRepeat() throws Exception {

        System.out.println("\n===== SELECTIVE REPEAT PROTOCOL =====");

        acked = new boolean[totalPackets + 1];

        int base = 1;

        while (base <= totalPackets) {

            int end = Math.min(
                base + windowSize - 1,
                totalPackets
            );

            System.out.println("\nWindow: [" + base + " to " + end + "]");

            // Send packets that are not acknowledged
            for (int i = base; i <= end; i++) {

                if (!acked[i]) {
                    sendPacket(i);
                }
            }

            // Receive individual acknowledgements
            while (true) {

                boolean allAcked = true;

                for (int i = base; i <= end; i++) {

                    if (!acked[i]) {
                        allAcked = false;
                        break;
                    }
                }

                if (allAcked) {
                    break;
                }

                try {

                    server.setSoTimeout(3000);

                    byte[] buffer = new byte[1024];

                    DatagramPacket ackPacket =
                        new DatagramPacket(buffer, buffer.length);

                    server.receive(ackPacket);

                    String ack = new String(
                        ackPacket.getData(),
                        0,
                        ackPacket.getLength()
                    );

                    if (!ack.startsWith("ACK|")) {
                        continue;
                    }

                    int ackNumber = Integer.parseInt(
                        ack.split("\\|")[1]
                    );

                    if (ackNumber >= base &&
                        ackNumber <= end &&
                        !acked[ackNumber]) {

                        acked[ackNumber] = true;

                        System.out.println(
                            "Sender   <- " + ack + " RECEIVED"
                        );
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("\n*** TIMEOUT ***");

                    // Retransmit only unacknowledged packets
                    for (int i = base; i <= end; i++) {

                        if (!acked[i]) {

                            System.out.println(
                                "Selective Repeat: Resending Packet " + i
                            );

                            sendPacket(i);
                        }
                    }
                }
            }

            // Move window forward
            while (base <= totalPackets && acked[base]) {
                base++;
            }
        }

        System.out.println(
            "\nAll packets processed using Selective Repeat."
        );

        // Notify client
        byte[] endData = "END".getBytes();

        DatagramPacket endPacket = new DatagramPacket(
            endData,
            endData.length,
            clientAddress,
            clientPort
        );

        server.send(endPacket);
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            server = new DatagramSocket(5000);

            System.out.println("Selective Repeat Server Started...");
            System.out.println("Waiting for client on port 5000...");

            // Receive READY message
            byte[] buffer = new byte[1024];

            DatagramPacket readyPacket =
                new DatagramPacket(buffer, buffer.length);

            server.receive(readyPacket);

            clientAddress = readyPacket.getAddress();
            clientPort = readyPacket.getPort();

            System.out.println("\nClient Connected!");

            System.out.print("Enter total packets: ");
            totalPackets = sc.nextInt();

            System.out.print("Enter window size: ");
            windowSize = sc.nextInt();

            System.out.print(
                "Enter packet number to simulate loss (0 for none): "
            );

            failPacket = sc.nextInt();

            if (totalPackets <= 0 ||
                windowSize <= 0 ||
                failPacket < 0 ||
                failPacket > totalPackets) {

                System.out.println("Invalid input!");
                return;
            }

            // Send configuration to client
            String config = "CONFIG|" + totalPackets + "|" + windowSize;

            byte[] configData = config.getBytes();

            DatagramPacket configPacket = new DatagramPacket(
                configData,
                configData.length,
                clientAddress,
                clientPort
            );

            server.send(configPacket);

            selectiveRepeat();

            // Receive completion message
            byte[] doneBuffer = new byte[1024];

            DatagramPacket donePacket = new DatagramPacket(
                doneBuffer, doneBuffer.length
            );

            server.setSoTimeout(3000);

            try {
                server.receive(donePacket);
                System.out.println("Client: "
                    + new String(donePacket.getData(), 0,
                                 donePacket.getLength()));
            } catch (SocketTimeoutException e) {
                System.out.println("Client completion ACK not received.");
            }

            server.close();

        } catch (Exception e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
