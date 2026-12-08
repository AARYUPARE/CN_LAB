
import java.net.*;
import java.util.Scanner;

public class onebitarqclient {

    public static void main(String[] args) {
        int seq = 0;
        int timeout = 3000;

        try (DatagramSocket client = new DatagramSocket();
            Scanner sc = new Scanner(System.in);) {

            InetAddress address =
                InetAddress.getByName("127.0.0.1");

            client.setSoTimeout(timeout);

            System.out.println("One Bit ARQ Client Started...");

            while (true) {

                System.out.print("\nEnter message (EXIT to stop): ");
                String message = sc.nextLine();

                String frame = "DATA|" + seq + "|" + message;

                byte[] data = frame.getBytes();

                DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    address,
                    5000
                );

                boolean acknowledged = false;
                int attempts = 0;

                while (!acknowledged) {

                    attempts++;

                    System.out.println("\nSending Frame: " + frame);
                    System.out.println("Sequence Number: " + seq);
                    System.out.println("Attempt: " + attempts);

                    client.send(packet);

                    try {

                        byte[] ackBuffer = new byte[1024];

                        DatagramPacket ackPacket = new DatagramPacket(
                            ackBuffer, ackBuffer.length
                        );

                        client.receive(ackPacket);

                        String ack = new String(
                            ackPacket.getData(),
                            0,
                            ackPacket.getLength()
                        );

                        System.out.println("Received: " + ack);

                        if (ack.equals("ACK|" + seq)) {

                            System.out.println("Correct ACK Received!");
                            System.out.println("Frame Successfully Delivered.");

                            acknowledged = true;

                        } else {

                            System.out.println("Incorrect ACK. Waiting...");
                        }

                    } catch (SocketTimeoutException e) {

                        System.out.println("ACK Timeout!");
                        System.out.println("Retransmitting Frame...");
                    }
                }

                // Alternate sequence number
                seq = 1 - seq;

                if (message.equals("EXIT")) {
                    System.out.println("Client Closed.");
                    break;
                }
            }

        } catch (Exception e) {

            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
