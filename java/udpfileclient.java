
import java.io.*;
import java.net.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Scanner;

public class udpfileclient {

    static final int PORT = 5000;
    static final int BUFFER_SIZE = 1024;
    static final int TIMEOUT = 1000;
    static final int MAX_RETRIES = 5;

    static InetAddress serverAddress;

    static String receiveMessage(DatagramSocket socket)
            throws IOException {

        byte[] buffer = new byte[2048];

        DatagramPacket packet =
                new DatagramPacket(buffer, buffer.length);

        socket.receive(packet);

        return new String(packet.getData(), packet.getOffset(),
                packet.getLength(), StandardCharsets.UTF_8);
    }

    static void sendMessage(DatagramSocket socket, String message)
            throws IOException {

        byte[] data = message.getBytes(StandardCharsets.UTF_8);

        DatagramPacket packet = new DatagramPacket(
                data, data.length, serverAddress, PORT);

        socket.send(packet);
    }

    static void transferFile(DatagramSocket socket,
                             String category, String filePath)
                             throws IOException {

        File file = new File(filePath);

        if (!file.exists() || !file.isFile()) {
            System.out.println("File does not exist!");
            return;
        }

        String fileName = file.getName();
        long fileSize = file.length();

        // Send file information
        String startMessage = "START|" + category + "|"
                + fileName + "|" + fileSize;

        socket.setSoTimeout(TIMEOUT);

        boolean ready = false;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {

            sendMessage(socket, startMessage);

            try {
                String response = receiveMessage(socket);

                if (response.equals("READY")) {
                    ready = true;
                    break;
                }

                if (response.startsWith("ERROR|")) {
                    System.out.println(response);
                    return;
                }

            } catch (SocketTimeoutException e) {
                System.out.println("Waiting for server... Retry "
                        + attempt);
            }
        }

        if (!ready) {
            System.out.println("Server did not respond. Transfer cancelled.");
            return;
        }

        System.out.println("Server is ready. Sending file...");

        int sequence = 0;

        try (FileInputStream fileIn = new FileInputStream(file)) {

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;

            while ((bytesRead = fileIn.read(buffer)) != -1) {

                // Create packet: 4-byte sequence number + file data
                ByteBuffer packetData =
                        ByteBuffer.allocate(4 + bytesRead);

                packetData.putInt(sequence);
                packetData.put(buffer, 0, bytesRead);

                byte[] data = packetData.array();

                DatagramPacket packet = new DatagramPacket(
                        data, data.length, serverAddress, PORT);

                boolean acknowledged = false;

                for (int attempt = 1;
                     attempt <= MAX_RETRIES; attempt++) {

                    socket.send(packet);

                    try {
                        String response = receiveMessage(socket);

                        if (response.equals("ACK|" + sequence)) {
                            acknowledged = true;
                            break;
                        }

                    } catch (SocketTimeoutException e) {
                        System.out.println("Packet " + sequence
                                + " timeout. Retransmitting...");
                    }
                }

                if (!acknowledged) {
                    System.out.println("Packet " + sequence
                            + " failed after maximum retries.");
                    return;
                }

                System.out.println("Packet " + sequence
                        + " acknowledged.");

                sequence++;
            }
        }

        // Wait briefly for server completion message
        try {
            String response = receiveMessage(socket);

            if (response.equals("DONE")) {
                System.out.println("File transferred successfully!");
            } else {
                System.out.println("Transfer completed. Server: " + response);
            }

        } catch (SocketTimeoutException e) {
            System.out.println("All packets acknowledged. Transfer completed.");
        }
    }

    static void showMenu() {
        System.out.println("\n===== UDP FILE TRANSFER MENU =====");
        System.out.println("1. Script File Transfer");
        System.out.println("2. Text File Transfer");
        System.out.println("3. Audio File Transfer");
        System.out.println("4. Video File Transfer");
        System.out.println("5. Exit");
    }

    static void mainMenu(DatagramSocket socket, Scanner sc)
            throws IOException {

        while (true) {

            showMenu();

            System.out.print("Enter your choice: ");
            String choice = sc.nextLine();

            String category;
            String extension;

            switch (choice) {

                case "1":
                    category = "SCRIPT";
                    extension = ".py, .java, .js, .cpp";
                    break;

                case "2":
                    category = "TEXT";
                    extension = ".txt";
                    break;

                case "3":
                    category = "AUDIO";
                    extension = ".mp3, .wav, .aac";
                    break;

                case "4":
                    category = "VIDEO";
                    extension = ".mp4, .mkv, .avi";
                    break;

                case "5":
                    System.out.println("Client exiting...");
                    return;

                default:
                    System.out.println("Invalid choice!");
                    continue;
            }

            System.out.println("Supported formats: " + extension);
            System.out.print("Enter file path: ");

            String path = sc.nextLine();

            String lower = path.toLowerCase();

            boolean valid = false;

            switch (category) {
                case "SCRIPT":
                    valid = lower.endsWith(".py")
                            || lower.endsWith(".java")
                            || lower.endsWith(".js")
                            || lower.endsWith(".cpp");
                    break;

                case "TEXT":
                    valid = lower.endsWith(".txt");
                    break;

                case "AUDIO":
                    valid = lower.endsWith(".mp3")
                            || lower.endsWith(".wav")
                            || lower.endsWith(".aac");
                    break;

                case "VIDEO":
                    valid = lower.endsWith(".mp4")
                            || lower.endsWith(".mkv")
                            || lower.endsWith(".avi");
                    break;
            }

            if (!valid) {
                System.out.println("Invalid file format!");
                continue;
            }

            transferFile(socket, category, path);
        }
    }

    public static void main(String[] args) {

        try (
            Scanner sc = new Scanner(System.in);
            DatagramSocket socket = new DatagramSocket()
        ) {

            serverAddress = InetAddress.getByName("127.0.0.1");

            System.out.println("UDP Client started.");
            System.out.println("Client connected to server: "
                    + serverAddress.getHostAddress());

            mainMenu(socket, sc);

        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// Enter your choice: 1
// Enter file path: C:\Users\YourName\Desktop\script.py
//
// Enter your choice: 2
// Enter file path: C:\Users\YourName\Desktop\notes.txt
//
// Enter your choice: 3
// Enter file path: C:\Users\YourName\Music\song.mp3
//
// Enter your choice: 4
// Enter file path: C:\Users\YourName\Videos\sample.mp4
//
// Enter your choice: 5
// Exit
