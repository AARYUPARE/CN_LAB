
import java.net.*;
import java.util.HashSet;
import java.util.Set;

public class selectiverepeatclient {

    public static void main(String[] args) {

        int expectedPacket = 1;
        int totalPackets = 0;
        int windowSize = 0;

        Set<Integer> receivedPackets = new HashSet<>();

        try (DatagramSocket client = new DatagramSocket(5001)) {

            InetAddress serverAddress =
                InetAddress.getByName("127.0.0.1");

            System.out.println("Selective Repeat Client Started...");

            // Send READY message
            byte[] ready = "READY".getBytes();

            DatagramPacket readyPacket = new DatagramPacket(
                ready, ready.length, serverAddress, 5000
            );

            client.send(readyPacket);

            System.out.println("Connected to Server!");

            // Receive configuration
            byte[] configBuffer = new byte[1024];

            DatagramPacket configPacket = new DatagramPacket(
                configBuffer, configBuffer.length
            );

            client.receive(configPacket);

            String config = new String(
                configPacket.getData(),
                0,
                configPacket.getLength()
            );

            String[] configParts = config.split("\\|");

            totalPackets = Integer.parseInt(configParts[1]);
            windowSize = Integer.parseInt(configParts[2]);

            System.out.println("Total Packets: " + totalPackets);
            System.out.println("Window Size: " + windowSize);

            while (true) {

                byte[] buffer = new byte[1024];

                DatagramPacket packet = new DatagramPacket(
                    buffer, buffer.length
                );

                client.receive(packet);

                String received = new String(
                    packet.getData(),
                    0,
                    packet.getLength()
                );

                if (received.equals("END")) {

                    System.out.println(
                        "\nAll packets received successfully!"
                    );

                    break;
                }

                String[] parts = received.split("\\|");

                if (parts.length != 2 ||
                    !parts[0].equals("DATA")) {

                    continue;
                }

                int seq = Integer.parseInt(parts[1]);

                System.out.println(
                    "\nReceiver <- Packet " + seq + " RECEIVED"
                );

                int windowEnd = Math.min(
                    expectedPacket + windowSize - 1,
                    totalPackets
                );

                if (seq >= expectedPacket && seq <= windowEnd) {

                    if (!receivedPackets.contains(seq)) {

                        receivedPackets.add(seq);

                        System.out.println(
                            "Packet " + seq + " Accepted and Buffered!"
                        );

                    } else {

                        System.out.println(
                            "Duplicate Packet " + seq + " Detected!"
                        );
                    }

                    // Move expected position when consecutive
                    // packets are available
                    while (receivedPackets.contains(expectedPacket)) {

                        receivedPackets.remove(expectedPacket);

                        System.out.println(
                            "Packet " + expectedPacket
                            + " Delivered to Application."
                        );

                        expectedPacket++;
                    }

                } else if (seq < expectedPacket) {

                    System.out.println(
                        "Duplicate Packet " + seq + " Received!"
                    );

                } else {

                    System.out.println(
                        "Packet " + seq + " Outside Receiving Window!"
                    );

                    continue;
                }

                // Send individual ACK
                String ack = "ACK|" + seq;

                byte[] ackData = ack.getBytes();

                DatagramPacket ackPacket = new DatagramPacket(
                    ackData,
                    ackData.length,
                    packet.getAddress(),
                    packet.getPort()
                );

                client.send(ackPacket);

                System.out.println(
                    "Receiver -> " + ack + " SENT"
                );
            }

            // Send completion message
            byte[] done = "DONE".getBytes();

            DatagramPacket donePacket = new DatagramPacket(
                done,
                done.length,
                serverAddress,
                5000
            );

            client.send(donePacket);

        } catch (Exception e) {

            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
