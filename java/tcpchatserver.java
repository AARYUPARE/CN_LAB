
import java.io.*;
import java.net.*;
import java.util.*;

public class tcpchatserver {

    static final int PORT = 5000;

    static Set<ClientHandler> clients =
            Collections.synchronizedSet(new HashSet<>());

    // Broadcast message to all connected clients
    static void broadcast(String message, ClientHandler sender) {

        synchronized (clients) {
            for (ClientHandler client : clients) {
                client.sendMessage(message);
            }
        }

        System.out.println(message);
    }

    // Handle each client in a separate thread
    static class ClientHandler extends Thread {

        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        void sendMessage(String message) {
            out.println(message);
        }

        public void run() {

            try {
                in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));

                out = new PrintWriter(
                        socket.getOutputStream(), true);

                // Receive username
                out.println("Enter your username:");
                username = in.readLine();

                if (username == null || username.trim().isEmpty()) {
                    return;
                }

                username = username.trim();

                clients.add(this);

                System.out.println(username + " joined the chat.");

                broadcast("SERVER: " + username + " joined the chat.", this);

                String message;

                // Receive messages continuously
                while ((message = in.readLine()) != null) {

                    if (message.equalsIgnoreCase("/exit")) {
                        break;
                    }

                    if (!message.trim().isEmpty()) {
                        broadcast(username + ": " + message, this);
                    }
                }

            } catch (IOException e) {
                System.out.println("Connection error: " + e.getMessage());

            } finally {

                clients.remove(this);

                if (username != null) {
                    broadcast("SERVER: " + username + " left the chat.", this);
                }

                try {
                    socket.close();
                } catch (IOException e) {
                    System.out.println("Error closing client connection.");
                }
            }
        }
    }

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(PORT)) {

            System.out.println("Chat Server started on port " + PORT);
            System.out.println("Waiting for clients...");

            while (true) {

                Socket socket = server.accept();

                System.out.println("New client connected: "
                        + socket.getInetAddress().getHostAddress());

                ClientHandler client = new ClientHandler(socket);

                // Start a separate thread for each client
                client.start();
            }

        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }
}


// SAMPLE INPUT FOR TESTING:
// No input required.
// Run ChatServer.java first.
// Start multiple ChatClient.java instances in separate terminals.
