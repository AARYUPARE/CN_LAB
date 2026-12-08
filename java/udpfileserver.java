
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class udpfileserver {

    static final int PORT = 5000;
    static final int BUFFER_SIZE = 1024;

    static void sendMessage(DatagramSocket socket, String message,
                            InetAddress address, int port)
                            throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, address, port);

        socket.send(packet);
    }

    static String receiveMessage(DatagramSocket socket,
                                 DatagramPacket packet) {
        return new String(packet.getData(), packet.getOffset(),
                packet.getLength(), StandardCharsets.UTF_8);
    }

    static void handleTransfer(DatagramSocket socket,
                               DatagramPacket startPacket)
                               throws IOException {

        InetAddress clientAddress = startPacket.getAddress();
        int clientPort = startPacket.getPort();

        String request = receiveMessage(socket, startPacket);
        String[] parts = request.split("\\|", 4);

        if (parts.length != 4 || !parts[0].equals("START")) {
            sendMessage(socket, "ERROR|Invalid request",
                    clientAddress, clientPort);
            return;
        }

        String category = parts[1];
        String fileName = parts[2];
        long fileSize;

        try {
            fileSize = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            sendMessage(socket, "ERROR|Invalid file size",
                    clientAddress, clientPort);
            return;
        }

        if (fileSize < 0 || fileName.isEmpty()
                || fileName.contains("|")) {
            sendMessage(socket, "ERROR|Invalid file information",
                    clientAddress, clientPort);
            return;
        }

        String folder;

        switch (category) {
            case "SCRIPT":
                folder = "received_scripts";
                break;
            case "TEXT":
                folder = "received_text";
                break;
            case "AUDIO":
                folder = "received_audio";
                break;
            case "VIDEO":
                folder = "received_video";
                break;
            default:
                sendMessage(socket, "ERROR|Invalid file category",
                        clientAddress, clientPort);
                return;
        }

        fileName = Paths.get(fileName.replace("\\", "/"))
                        .getFileName().toString();

        if (fileName.isEmpty()) {
            sendMessage(socket, "ERROR|Invalid filename",
                    clientAddress, clientPort);
            return;
        }

        Path directory = Paths.get(folder);
        Files.createDirectories(directory);

        Path destination = directory.resolve(fileName);

        long totalChunks = (fileSize + BUFFER_SIZE - 1) / BUFFER_SIZE;
        long remaining = fileSize;
        int expectedSequence = 0;

        sendMessage(socket, "READY", clientAddress, clientPort);

        System.out.println("\nReceiving " + category + " file: " + fileName);

        try (OutputStream fileOut = new BufferedOutputStream(
                Files.newOutputStream(destination))) {

            while (remaining > 0) {

                byte[] buffer = new byte[BUFFER_SIZE + 4];
                DatagramPacket dataPacket =
                        new DatagramPacket(buffer, buffer.length);

                socket.receive(dataPacket);

                // Accept packets only from the current client
                if (!dataPacket.getAddress().equals(clientAddress)
                        || dataPacket.getPort() != clientPort) {
                    continue;
                }

                if (dataPacket.getLength() < 4) {
                    continue;
                }

                ByteBuffer byteBuffer = ByteBuffer.wrap(
                        dataPacket.getData(),
                        dataPacket.getOffset(),
                        dataPacket.getLength());

                int sequence = byteBuffer.getInt();
                int payloadLength = dataPacket.getLength() - 4;

                if (sequence == expectedSequence) {

                    int expectedLength =
                            (int) Math.min(BUFFER_SIZE, remaining);

                    if (payloadLength != expectedLength) {
                        continue;
                    }

                    fileOut.write(dataPacket.getData(),
                            dataPacket.getOffset() + 4,
                            payloadLength);

                    remaining -= payloadLength;

                    sendMessage(socket, "ACK|" + sequence,
                            clientAddress, clientPort);

                    expectedSequence++;

                    System.out.println("Received packet "
                            + sequence + " / " + totalChunks);

                } else if (sequence < expectedSequence) {

                    // Duplicate packet: acknowledge it again
                    sendMessage(socket, "ACK|" + sequence,
                            clientAddress, clientPort);
                }
            }
        }

        sendMessage(socket, "DONE", clientAddress, clientPort);

        System.out.println("File received successfully!");
        System.out.println("Saved at: " + destination.toAbsolutePath());
    }

    public static void main(String[] args) {

        try (DatagramSocket server = new DatagramSocket(PORT)) {

            System.out.println("UDP File Transfer Server running on port "
                    + PORT);

            while (true) {

                byte[] buffer = new byte[2048];

                DatagramPacket packet =
                        new DatagramPacket(buffer, buffer.length);

                server.receive(packet);

                try {
                    handleTransfer(server, packet);
                } catch (IOException | RuntimeException e) {
                    System.out.println("Transfer error: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// No input required.
// Run UDPServer.java first.
// Received files are saved in:
// received_scripts
// received_text
// received_audio
// received_video
