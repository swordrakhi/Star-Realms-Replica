import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;


public class Server {

    private static final List<ClientHandler> connectedClients = new ArrayList<>();
    private static final List<String> takenUsernames = new ArrayList<>();

    private static String hostUsername;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Star Realms - Host Setup");
        System.out.print("Enter your username: ");
        hostUsername = scanner.nextLine().trim();

        if (hostUsername.isEmpty()) {
            System.out.println("Username cannot be empty. Exiting.");
            return;
        }

        takenUsernames.add(hostUsername);

        System.out.print("Enter port to host on: ");
        int port = 5000;
        try {
            port = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid port. Using default: 5000");
        }

        System.out.println("Welcome, " + hostUsername + "! Starting server on port " + port);
        final String finalHostUsername = hostUsername;
        Thread hostChatThread = new Thread(() -> {
            Scanner hostScanner = new Scanner(System.in);
            while (true) {
                String input = hostScanner.nextLine().trim();
                if (!input.isEmpty()) {
                    String formatted = finalHostUsername + " (host): " + input;
                    System.out.println("[Chat] " + formatted);
                    broadcast(new Message(Message.Type.CHAT, formatted), null);
                }
            }

        });
        hostChatThread.setDaemon(true);
        hostChatThread.start();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server is running. Waiting for players to join");
            System.out.println("(Your IP address: " + java.net.InetAddress.getLocalHost().getHostAddress() + ")");
            System.out.println("(Type messages and press Enter to chat)\n");
            while (connectedClients.isEmpty()) {
                Socket clientSocket = serverSocket.accept();
                if (!connectedClients.isEmpty()) {
                    System.out.println("Lobby is full");
                    clientSocket.close();
                    continue;
                }
                System.out.println("New connection from: " + clientSocket.getInetAddress().getHostAddress());
                ClientHandler handler = new ClientHandler(clientSocket);
                Thread thread = new Thread(handler);
                thread.start();
            }
            System.out.println("Lobby is now full, no longer accepting connections");

        } catch (Exception e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    public static synchronized void registerClient(ClientHandler newClient, String username) {
        connectedClients.add(newClient);
        takenUsernames.add(username);
        broadcast(new Message(Message.Type.PLAYER_JOINED, username + " has joined the lobby"), newClient);
        System.out.println("[Lobby] " + username + " joined. Players in lobby: " + takenUsernames.size());
    }

    public static synchronized boolean isUsernameTaken(String username) {
        for (String taken : takenUsernames) {
            if (taken.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }
    public static synchronized void broadcast(Message message, ClientHandler sender) {
        for (ClientHandler client : connectedClients) {
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    public static synchronized void removeClient(ClientHandler client) {
        connectedClients.remove(client);
    }

    static class ClientHandler implements Runnable {

        private final Socket socket;
        private ObjectInputStream inputStream;
        private ObjectOutputStream outputStream;
        private String username;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try {
                outputStream = new ObjectOutputStream(socket.getOutputStream());
                inputStream  = new ObjectInputStream(socket.getInputStream());
                Message joinRequest = (Message) inputStream.readObject();

                if (joinRequest.getType() == Message.Type.JOIN_REQUEST) {
                    String requestedName = joinRequest.getContent().trim();

                    if (requestedName.isEmpty()) {
                        sendMessage(new Message(Message.Type.JOIN_REJECTED, "Username cannot be empty"));
                        socket.close();
                        return;
                    }

                    if (Server.isUsernameTaken(requestedName)) {
                        sendMessage(new Message(Message.Type.JOIN_REJECTED,
                                "Username \"" + requestedName + "\" is already taken. Please choose another"));
                        System.out.println("[Rejected] Username \"" + requestedName + "\" is already taken");
                        socket.close();
                        return;
                    }

                    username = requestedName;
                    sendMessage(new Message(Message.Type.JOIN_ACCEPTED,
                            "Welcome to the lobby, " + username));
                    Server.registerClient(this, username);

                    while (true) {
                        Message msg = (Message) inputStream.readObject();
                        if (msg.getType() == Message.Type.CHAT) {
                            String formatted = username + ": " + msg.getContent();
                            System.out.println("[Chat] " + formatted);
                            Server.broadcast(new Message(Message.Type.CHAT, formatted), null);
                        }
                    }
                }

            } catch (Exception e) {
                if (username != null) {
                    System.out.println("[Lobby] " + username + " disconnected.");
                    Server.removeClient(this);
                    Server.broadcast(new Message(Message.Type.PLAYER_JOINED, username + " has left the lobby."), null);
                }
            } finally {
                try { socket.close(); } catch (Exception ignored) {}
            }
        }

        public void sendMessage(Message message) {
            try {
                outputStream.writeObject(message);
                outputStream.reset();
            } catch (Exception e) {
                System.out.println("Failed to send message to " + username + ": " + e.getMessage());
            }
        }
    }
}
