
import java.net.*;
import java.io.*;
import java.nio.file.*;
import java.util.Scanner;

public class tcpfileclient {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try (
            Socket socket = new Socket("localhost", 5000);

            DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(socket.getOutputStream())
            );

            DataInputStream in = new DataInputStream(
                new BufferedInputStream(socket.getInputStream())
            )
        ) {

            System.out.println("Connected to TCP Server!");

            int choice;

            do {

                System.out.println("\n===== TCP CLIENT MENU =====");
                System.out.println("1. Say Hello");
                System.out.println("2. File Transfer");
                System.out.println("3. Exit");

                System.out.print("Enter choice: ");

                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:

                        // Send Hello request
                        out.writeUTF("HELLO");

                        out.writeUTF("Hello Server!");

                        out.flush();

                        System.out.println(
                            "Client Says: Hello Server!"
                        );

                        // Receive server response
                        String response = in.readUTF();

                        System.out.println(
                            "Server Response: " + response
                        );

                        break;

                    case 2:

                        System.out.print("Enter file path: ");

                        String filePath = sc.nextLine();

                        File file = new File(filePath);

                        if (!file.exists() || !file.isFile()) {

                            System.out.println("File Not Found!");
                            break;
                        }

                        String fileName = file.getName();

                        long fileSize = file.length();

                        // Send file request and metadata
                        out.writeUTF("FILE");

                        out.writeUTF(fileName);

                        out.writeLong(fileSize);

                        System.out.println(
                            "\nSending File: " + fileName
                        );

                        System.out.println(
                            "File Size: " + fileSize + " bytes"
                        );

                        // Send actual file data
                        try (FileInputStream fileIn =
                            new FileInputStream(file)) {

                            byte[] buffer = new byte[4096];

                            int count;

                            while ((count = fileIn.read(buffer)) != -1) {

                                out.write(buffer, 0, count);
                            }

                            out.flush();
                        }

                        System.out.println("File Sent Successfully!");

                        // Receive server confirmation
                        String fileResponse = in.readUTF();

                        System.out.println(
                            "Server Response: " + fileResponse
                        );

                        break;

                    case 3:

                        out.writeUTF("EXIT");

                        out.flush();

                        System.out.println(
                            "Server Response: " + in.readUTF()
                        );

                        System.out.println("Client Disconnected.");

                        break;

                    default:

                        System.out.println("Invalid Choice!");
                }

            } while (choice != 3);

        } catch (Exception e) {

            System.out.println("Client Error: " + e.getMessage());
        }
    }
}
