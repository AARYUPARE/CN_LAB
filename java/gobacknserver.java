
import java.net.*;
import java.util.Scanner;

public class gobacknserver {

    static int totalPackets;
    static int windowSize;
    static int failPacket;
    static boolean failureUsed = false;

    static DatagramSocket server;
    static InetAddress clientAddress;
    static int clientPort;

    static boolean sendPacket(int packet) throws Exception {

        System.out.println("Sender   -> Sending Packet " + packet);

        // Simulate packet loss once
        if (packet == failPacket && !failureUsed) {

            failureUsed = true;

            System.out.println("Receiver <- Packet " + packet
                               + " FAILED / LOST");

            System.out.println("Receiver <- ACK NOT RECEIVED");

            return false;
        }

        String message = "DATA|" + packet;

        byte[] data = message.getBytes();

        DatagramPacket dp = new DatagramPacket(
            data, data.length, clientAddress, clientPort
        );

        server.send(dp);

        return true;
    }

    static void goBackN() throws Exception {

        System.out.println("\n===== GO-BACK-N PROTOCOL =====");

        int base = 1;

        while (base <= totalPackets) {

            int end = Math.min(
                base + windowSize - 1,
                totalPackets
            );

            System.out.println("\nWindow: [" + base + " to " + end + "]");

            // Send all packets in current window
            for (int i = base; i <= end; i++) {
                sendPacket(i);
            }

            boolean acknowledged = false;

            while (!acknowledged) {

                try {

                    byte[] buffer = new byte[1024];

                    DatagramPacket ackPacket =
                        new DatagramPacket(buffer, buffer.length);

                    server.setSoTimeout(3000);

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

                    System.out.println("Sender   <- " + ack
                                       + " RECEIVED");

                    if (ackNumber >= end) {

                        base = end + 1;
                        acknowledged = true;

                    } else if (ackNumber >= base - 1) {

                        System.out.println(
                            "Cumulative ACK received: " + ackNumber
                        );

                        System.out.println(
                            "Waiting for remaining acknowledgements..."
                        );
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("\n*** TIMEOUT ***");

                    System.out.println(
                        "Go-Back-N: Resending from Packet "
                        + base + " to " + end
                    );

                    // Resend all unacknowledged packets
                    for (int i = base; i <= end; i++) {
                        sendPacket(i);
                    }
                }
            }
        }

        System.out.println(
            "\nAll packets processed using Go-Back-N."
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

        try(Scanner sc = new Scanner(System.in);) {

            server = new DatagramSocket(5000);

            System.out.println("Go-Back-N Server Started...");
            System.out.println("Waiting for client on port 5000...");

            // Receive client READY message
            byte[] buffer = new byte[1024];

            DatagramPacket ready = new DatagramPacket(
                buffer, buffer.length
            );

            server.receive(ready);

            clientAddress = ready.getAddress();
            clientPort = ready.getPort();

            System.out.println("\nClient Connected!");

            System.out.print("Enter total packets: ");
            totalPackets = sc.nextInt();

            System.out.print("Enter window size: ");
            windowSize = sc.nextInt();

            System.out.print("Enter packet number to simulate loss (0 for none): ");
            failPacket = sc.nextInt();

            if (totalPackets <= 0 || windowSize <= 0 ||
                failPacket < 0 || failPacket > totalPackets) {

                System.out.println("Invalid input!");
                server.close();
                return;
            }

            goBackN();

            server.close();

        } catch (Exception e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
