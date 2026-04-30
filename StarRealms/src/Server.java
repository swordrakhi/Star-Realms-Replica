import java.io.File;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.*;

/**
 * Authoritative server. Owns the canonical GameState and exposes one mutation
 * path: applyActionAndBroadcast(). Both the connected client (via its socket)
 * and the host (via the ServerBoardFrame action listener) funnel through that
 * single method, so the state can never diverge.
 */
public class Server {

    private static final List<ClientHandler> connectedClients = new ArrayList<>();
    private static final List<String> takenUsernames = new ArrayList<>();

    private static String hostUsername;
    private static ServerBoardFrame serverBoardFrame;
    private static GameState gameState;
    private static boolean gameStarted = false;

    public static void main(String[] args) {
        System.out.println(new File(".").getAbsolutePath());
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
        } catch (Exception e) {
            System.out.println("Invalid port. Using default: 5000");
        }

        System.out.println("Welcome, " + hostUsername + "! Starting server on port " + port);
        final int finalPort = port;
        SwingUtilities.invokeLater(() -> {
            serverBoardFrame = new ServerBoardFrame(hostUsername);
            serverBoardFrame.addChatMessage("[SYSTEM] Server started on port " + finalPort);
            try {
                serverBoardFrame.addChatMessage("[SYSTEM] IP Address: "
                        + java.net.InetAddress.getLocalHost().getHostAddress());
            } catch (Exception e) {
                serverBoardFrame.addChatMessage("[SYSTEM] IP Address: localhost");
            }
            serverBoardFrame.addChatMessage("[SYSTEM] Waiting for players...");

            serverBoardFrame.setOnMessageSentListener(message -> {
                String formatted = hostUsername + " (host): " + message;
                serverBoardFrame.addChatMessage(formatted);
                broadcast(new Message(Message.Type.CHAT, formatted), null);
            });

            // Host actions feed the same path as remote actions.
            serverBoardFrame.setOnActionListener(Server::applyActionAndBroadcast);
        });

        try (ServerSocket serverSocket = new ServerSocket(port)) {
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
        System.out.println("[Lobby] " + username + " joined.");
        if (serverBoardFrame != null) {
            SwingUtilities.invokeLater(() -> {
                serverBoardFrame.setOpponentName(username);
                serverBoardFrame.addChatMessage("[SYSTEM] " + username + " has joined the game");
            });
        }
        if (connectedClients.size() == 1 && !gameStarted) {
            startGame();
        }
    }

    private static synchronized void startGame() {
        if (gameStarted || connectedClients.size() != 1) return;
        gameStarted = true;
        gameState = new GameState();
        String player2Name = takenUsernames.stream()
                .filter(u -> !u.equals(hostUsername)).findFirst().orElse("Player 2");
        gameState.initializeGame(hostUsername, player2Name);

        System.out.println("[Game] Starting Star Realms game between " + hostUsername + " and " + player2Name);
        broadcast(new Message(Message.Type.GAME_START, "Game starting!"), null);

        new Thread(() -> {
            try {
                Thread.sleep(500);
                broadcast(new Message(Message.Type.GAME_STATE_UPDATE, "Initial state", gameState), null);
            } catch (InterruptedException ignored) {}
        }).start();

        if (serverBoardFrame != null) {
            SwingUtilities.invokeLater(() -> {
                serverBoardFrame.addChatMessage("[SYSTEM] Game started! " + hostUsername + " goes first.");
                serverBoardFrame.updateGameState(gameState);
            });
        }
    }

    /**
     * The single mutation path. Called from both the host's UI listener and
     * remote ClientHandler messages. Applies the action to the canonical
     * GameState, then broadcasts the new state to everyone (host's UI included).
     */
    public static synchronized void applyActionAndBroadcast(GameAction action) {
        if (gameState == null || !gameStarted) return;
        boolean ok = gameState.applyAction(action);
        if (!ok) {
            // Reject silently — could send a NACK to just the actor.
            return;
        }
        // Notify all clients of the new state.
        broadcast(new Message(Message.Type.GAME_STATE_UPDATE,
                action.toString(), gameState), null);
        // And refresh the host's own view.
        if (serverBoardFrame != null) {
            SwingUtilities.invokeLater(() -> {
                serverBoardFrame.updateGameState(gameState);
                serverBoardFrame.addChatMessage("[GAME] " + action);
            });
        }
    }

    public static synchronized boolean isUsernameTaken(String username) {
        for (String taken : takenUsernames) {
            if (taken.equalsIgnoreCase(username)) return true;
        }
        return false;
    }

    public static synchronized void broadcast(Message message, ClientHandler sender) {
        for (ClientHandler client : connectedClients) {
            if (client != sender) client.sendMessage(message);
        }
    }

    public static synchronized void removeClient(ClientHandler client) {
        connectedClients.remove(client);
    }

    public static synchronized void notifyClientDisconnected(String clientUsername) {
        if (serverBoardFrame != null) {
            SwingUtilities.invokeLater(() -> {
                serverBoardFrame.addChatMessage("[SYSTEM] " + clientUsername + " has disconnected");
                serverBoardFrame.setOpponentName("Waiting for opponent...");
            });
        }
    }

    static class ClientHandler implements Runnable {
        private final Socket socket;
        private ObjectInputStream inputStream;
        private ObjectOutputStream outputStream;
        private String username;

        public ClientHandler(Socket socket) { this.socket = socket; }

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
                                "Username \"" + requestedName + "\" is already taken."));
                        socket.close();
                        return;
                    }
                    username = requestedName;
                    sendMessage(new Message(Message.Type.JOIN_ACCEPTED,
                            "Welcome, " + username));
                    Server.registerClient(this, username);

                    while (true) {
                        Message msg = (Message) inputStream.readObject();
                        switch (msg.getType()) {
                            case CHAT:
                                String formatted = username + ": " + msg.getContent();
                                System.out.println("[Chat] " + formatted);
                                Server.broadcast(new Message(Message.Type.CHAT, formatted), null);
                                if (serverBoardFrame != null) {
                                    SwingUtilities.invokeLater(() ->
                                            serverBoardFrame.addChatMessage(formatted));
                                }
                                break;
                            case PLAYER_ACTION:
                                if (msg.getAction() != null) {
                                    Server.applyActionAndBroadcast(msg.getAction());
                                }
                                break;
                            case TURN_END:
                                Server.applyActionAndBroadcast(
                                        new GameAction(GameAction.Type.END_TURN, username));
                                break;
                            default:
                                break;
                        }
                    }
                }
            } catch (Exception e) {
                if (username != null) {
                    System.out.println("[Lobby] " + username + " disconnected.");
                    Server.removeClient(this);
                    Server.notifyClientDisconnected(username);
                    Server.broadcast(new Message(Message.Type.PLAYER_JOINED,
                            username + " has left the lobby."), null);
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
