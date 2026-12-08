
import java.net.*;

public class gobacknclient {

    public static void main(String[] args) {

        int expectedPacket = 1;

        try (DatagramSocket client = new DatagramSocket(5001)) {

            InetAddress serverAddress =
                InetAddress.getByName("127.0.0.1");

            System.out.println("Go-Back-N Client Started...");

            // Send READY message to server
            byte[] ready = "READY".getBytes();

            DatagramPacket readyPacket = new DatagramPacket(
                ready,
                ready.length,
                serverAddress,
                5000
            );

            client.send(readyPacket);

            System.out.println("Connected to Server!");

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

                if (seq == expectedPacket) {

                    System.out.println(
                        "Packet " + seq + " Accepted!"
                    );

                    expectedPacket++;

                } else {

                    System.out.println(
                        "Packet " + seq + " DISCARDED!"
                    );

                    System.out.println(
                        "Expected Packet: " + expectedPacket
                    );
                }

                // Send cumulative ACK
                int ackNumber = expectedPacket - 1;

                String ack = "ACK|" + ackNumber;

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

        } catch (Exception e) {

            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
