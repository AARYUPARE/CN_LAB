
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Scanner;

public class tcpaudiovideoclient {

    static final String HOST = "localhost";
    static final int PORT = 5000;

    static void sendFile(Socket socket, String type, String filePath,
                         InputStream in, OutputStream out)
                         throws IOException {

        File file = new File(filePath);

        if (!file.exists() || !file.isFile()) {
            System.out.println("File does not exist!");
            return;
        }

        String fileName = file.getName();

        // Send command, filename and file size
        writeLine(out, type);
        writeLine(out, fileName);
        writeLine(out, String.valueOf(file.length()));

        // Send actual binary file contents
        try (FileInputStream fileIn = new FileInputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;

            while ((bytesRead = fileIn.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }

            out.flush();
        }

        System.out.println("Server: " + readLine(in));
    }

    static void writeLine(OutputStream out, String message)
            throws IOException {

        out.write((message + "\n").getBytes("UTF-8"));
        out.flush();
    }

    static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream data = new ByteArrayOutputStream();

        while (true) {
            int ch = in.read();

            if (ch == -1) {
                throw new EOFException("Server disconnected");
            }

            if (ch == '\n') {
                return data.toString("UTF-8");
            }

            data.write(ch);
        }
    }

    static void audioMenu(Socket socket, InputStream in,
                          OutputStream out, Scanner sc)
                          throws IOException {

        System.out.println("\n--- AUDIO FILE TRANSFER ---");
        System.out.println("Supported formats: MP3, WAV, AAC, FLAC, OGG");
        System.out.print("Enter audio file path: ");

        String path = sc.nextLine();

        String lower = path.toLowerCase();

        if (!(lower.endsWith(".mp3") || lower.endsWith(".wav")
                || lower.endsWith(".aac") || lower.endsWith(".flac")
                || lower.endsWith(".ogg"))) {

            System.out.println("Please select a valid audio file!");
            return;
        }

        sendFile(socket, "AUDIO", path, in, out);
    }

    static void videoMenu(Socket socket, InputStream in,
                          OutputStream out, Scanner sc)
                          throws IOException {

        System.out.println("\n--- VIDEO FILE TRANSFER ---");
        System.out.println("Supported formats: MP4, MKV, AVI, MOV, WMV");
        System.out.print("Enter video file path: ");

        String path = sc.nextLine();

        String lower = path.toLowerCase();

        if (!(lower.endsWith(".mp4") || lower.endsWith(".mkv")
                || lower.endsWith(".avi") || lower.endsWith(".mov")
                || lower.endsWith(".wmv"))) {

            System.out.println("Please select a valid video file!");
            return;
        }

        sendFile(socket, "VIDEO", path, in, out);
    }

    public static void main(String[] args) {

        try (
            Scanner sc = new Scanner(System.in);
            Socket socket = new Socket(HOST, PORT)
        ) {

            InputStream in = socket.getInputStream();
            OutputStream out = socket.getOutputStream();

            System.out.println("Connected to TCP Server!");

            while (true) {

                System.out.println("\n===== FILE TRANSFER MENU =====");
                System.out.println("1. Audio File Transfer");
                System.out.println("2. Video File Transfer");
                System.out.println("3. Exit");

                System.out.print("Enter your choice: ");
                String choice = sc.nextLine();

                switch (choice) {

                    case "1":
                        audioMenu(socket, in, out, sc);
                        break;

                    case "2":
                        videoMenu(socket, in, out, sc);
                        break;

                    case "3":
                        writeLine(out, "EXIT");
                        System.out.println("Server: " + readLine(in));
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// Enter your choice: 1
// Enter audio file path: C:\Users\YourName\Music\song.mp3
//
// Enter your choice: 2
// Enter video file path: C:\Users\YourName\Videos\sample.mp4
//
// Enter your choice: 3
// Exit
