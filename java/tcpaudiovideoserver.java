
import java.io.*;
import java.net.*;
import java.nio.file.*;

public class tcpaudiovideoserver {

    static final int PORT = 5000;

    static void receiveFile(Socket socket, String folder,
                            BufferedReader in, PrintWriter out)
                            throws IOException {

        String fileName = in.readLine();
        String sizeLine = in.readLine();

        if (fileName == null || sizeLine == null) {
            throw new IOException("Incomplete file information");
        }

        long fileSize = Long.parseLong(sizeLine);

        if (fileSize < 0) {
            throw new IOException("Invalid file size");
        }

        // Keep only the filename, not any client-supplied path
        fileName = Paths.get(fileName.replace("\\", "/"))
                        .getFileName().toString();

        if (fileName.isEmpty()) {
            throw new IOException("Invalid filename");
        }

        Path directory = Paths.get(folder);
        Files.createDirectories(directory);

        Path destination = directory.resolve(fileName);

        long remaining = fileSize;

        try (OutputStream fileOut = new BufferedOutputStream(
                Files.newOutputStream(destination))) {

            byte[] buffer = new byte[4096];

            while (remaining > 0) {
                int bytesToRead = (int) Math.min(buffer.length, remaining);

                int bytesRead = socket.getInputStream()
                                      .read(buffer, 0, bytesToRead);

                if (bytesRead == -1) {
                    throw new EOFException("File transfer interrupted");
                }

                fileOut.write(buffer, 0, bytesRead);
                remaining -= bytesRead;
            }
        }

        System.out.println("Received file: " + fileName);
        System.out.println("Saved at: " + destination.toAbsolutePath());

        out.println("File Received Successfully!");
    }

    static void handleClient(Socket socket) {

        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true)
        ) {

            System.out.println("\nClient connected: "
                    + socket.getInetAddress().getHostAddress());

            String command;

            while ((command = in.readLine()) != null) {

                if (command.equals("AUDIO")) {

                    System.out.println("Audio transfer requested.");
                    receiveFile(socket, "received_audio", in, out);

                } else if (command.equals("VIDEO")) {

                    System.out.println("Video transfer requested.");
                    receiveFile(socket, "received_video", in, out);

                } else if (command.equals("EXIT")) {

                    out.println("Goodbye Client!");
                    System.out.println("Client disconnected.");
                    break;

                } else {

                    out.println("Invalid Command!");
                }
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Transfer error: " + e.getMessage());

        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error closing connection.");
            }
        }
    }

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("TCP File Transfer Server running on port "
                    + PORT);

            while (true) {
                Socket socket = server.accept();
                handleClient(socket);
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// No input required.
// Run TCPServer.java first.
// Audio files are saved in the received_audio folder.
// Video files are saved in the received_video folder.
