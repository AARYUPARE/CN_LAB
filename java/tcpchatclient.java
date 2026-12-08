
import java.io.*;
import java.net.*;
import java.util.Scanner;

public class tcpchatclient {

    static final String HOST = "localhost";
    static final int PORT = 5000;

    public static void main(String[] args) {

        try (
            Socket socket = new Socket(HOST, PORT);
            Scanner sc = new Scanner(System.in);

            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter out = new PrintWriter(
                    socket.getOutputStream(), true)
        ) {

            System.out.println("Connected to Chat Server!");

            // Receive username prompt
            System.out.println("Server: " + in.readLine());

            System.out.print("Enter username: ");
            String username = sc.nextLine();

            out.println(username);

            // Separate thread for receiving messages
            Thread receiver = new Thread(() -> {

                try {
                    String message;

                    while ((message = in.readLine()) != null) {
                        System.out.println("\n" + message);
                        System.out.print("You: ");
                    }

                    System.out.println("\nServer disconnected.");

                } catch (IOException e) {
                    System.out.println("\nConnection closed.");
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            System.out.println("\n===== CHAT STARTED =====");
            System.out.println("Type your messages below.");
            System.out.println("Type /exit to leave the chat.\n");

            // Main thread sends messages
            while (true) {

                System.out.print("You: ");
                String message = sc.nextLine();

                out.println(message);

                if (message.equalsIgnoreCase("/exit")) {
                    System.out.println("Leaving chat...");
                    break;
                }
            }

        } catch (IOException e) {
            System.out.println("Connection error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
//
// Client 1:
// Enter username: Aary
// Hello everyone!
// How are you?
// /exit
//
// Client 2:
// Enter username: Rahul
// Hi Aary!
// I am fine.
// /exit
//
// Client 3:
// Enter username: Sam
// Hello everyone!
// /exit
