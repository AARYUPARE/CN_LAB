
import java.net.*;
import java.io.*;
import java.nio.file.*;

public class tcpfileserver {

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(5000)) {

            System.out.println("TCP Server Started...");
            System.out.println("Waiting for client on port 5000...");

            while (true) {

                try (
                    Socket socket = server.accept();

                    DataInputStream in = new DataInputStream(
                        new BufferedInputStream(socket.getInputStream())
                    );

                    DataOutputStream out = new DataOutputStream(
                        new BufferedOutputStream(socket.getOutputStream())
                    )
                ) {

                    System.out.println("\nClient Connected: "
                        + socket.getInetAddress().getHostAddress());

                    boolean connected = true;

                    while (connected) {

                        String choice = in.readUTF();

                        switch (choice) {

                            case "HELLO":

                                String message = in.readUTF();

                                System.out.println(
                                    "Client Says: " + message
                                );

                                out.writeUTF("Hello Client!");
                                out.flush();

                                System.out.println(
                                    "Server Says: Hello Client!"
                                );

                                break;

                            case "FILE":

                                String fileName = in.readUTF();

                                long fileSize = in.readLong();

                                if (fileSize < 0) {
                                    throw new IOException("Invalid file size!");
                                }

                                System.out.println(
                                    "\nReceiving File: " + fileName
                                );

                                System.out.println(
                                    "File Size: " + fileSize + " bytes"
                                );

                                Path directory =
                                    Paths.get("received_files");

                                Files.createDirectories(directory);

                                // Keep only the filename
                                String safeName =
                                    Paths.get(fileName).getFileName().toString();

                                Path filePath =
                                    directory.resolve(safeName);

                                try (FileOutputStream fileOut =
                                    new FileOutputStream(filePath.toFile())) {

                                    byte[] buffer = new byte[4096];

                                    long remaining = fileSize;

                                    while (remaining > 0) {

                                        int count = in.read(
                                            buffer,
                                            0,
                                            (int) Math.min(
                                                buffer.length, remaining
                                            )
                                        );

                                        if (count == -1) {
                                            throw new EOFException(
                                                "File transfer interrupted!"
                                            );
                                        }

                                        fileOut.write(buffer, 0, count);

                                        remaining -= count;
                                    }
                                }

                                System.out.println(
                                    "File Received Successfully!"
                                );

                                System.out.println(
                                    "Saved At: " + filePath.toAbsolutePath()
                                );

                                out.writeUTF(
                                    "File Received Successfully!"
                                );

                                out.flush();

                                break;

                            case "EXIT":

                                out.writeUTF("Goodbye Client!");
                                out.flush();

                                System.out.println("Client Disconnected.");

                                connected = false;

                                break;

                            default:

                                out.writeUTF("Invalid Request!");
                                out.flush();
                        }
                    }

                } catch (IOException e) {

                    System.out.println(
                        "Client Communication Error: " + e.getMessage()
                    );
                }
            }

        } catch (IOException e) {

            System.out.println("Server Error: " + e.getMessage());
        }
    }
}
