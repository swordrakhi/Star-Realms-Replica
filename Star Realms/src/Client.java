import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Client {

    private Socket socket;
    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;
    private String username;

    public static void main(String[] args) {
        Client client = new Client();
        client.start();
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Star Realms - Join Game");
        System.out.print("Enter host IP address (127.0.0.1 for same computer): ");
        String ipAddress = scanner.nextLine().trim();
        int port = 5000;
        System.out.print("Enter port (default 5000): ");
        String portInput = scanner.nextLine().trim();
        if (!portInput.isEmpty()) {
            try {
                port = Integer.parseInt(portInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port. Using default: 5000");
            }
        }
        System.out.print("Enter your username: ");
        username = scanner.nextLine().trim();

        if (username.isEmpty()) {
            System.out.println("Username cannot be empty. Exiting.");
            return;
        }
        System.out.println("\nConnecting to " + ipAddress + ":" + port + " ...");

        boolean connected = false;
        while (!connected) {
            try {
                socket = new Socket(ipAddress, port);
                outputStream = new ObjectOutputStream(socket.getOutputStream());
                inputStream  = new ObjectInputStream(socket.getInputStream());
                System.out.println("Connected! Sending username...");
                outputStream.writeObject(new Message(Message.Type.JOIN_REQUEST, username));
                outputStream.reset();
                Message response = (Message) inputStream.readObject();
                if (response.getType() == Message.Type.JOIN_ACCEPTED) {
                    System.out.println("\nA " + response.getContent());
                    System.out.println("--------------------------------------------");
                    connected = true;

                } else if (response.getType() == Message.Type.JOIN_REJECTED) {
                    System.out.println("\nX Rejected: " + response.getContent());
                    socket.close();
                    System.out.print("\nEnter a different username: ");
                    username = scanner.nextLine().trim();

                    if (username.isEmpty()) {
                        System.out.println("Username cannot be empty. Exiting.");
                        return;
                    }
                    System.out.println("Reconnecting...");
                }

            } catch (Exception e) {
                System.out.println("Could not connect to server: " + e.getMessage());
                System.out.println("Make sure the host is running and the IP/port are correct.");

                System.out.print("Try again? (y/n): ");
                String retry = scanner.nextLine().trim();
                if (!retry.equalsIgnoreCase("y")) {
                    System.out.println("Exiting.");
                    return;
                }
            }
        }

        Thread listenerThread = new Thread(new ServerListener());
        listenerThread.setDaemon(true);
        listenerThread.start();

        System.out.println("You are in the lobby. Waiting for the game to start...");
        System.out.println("(Type messages and press Enter to chat)\n");

        while (true) {
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("/quit")) {
                System.out.println("Leaving lobby...");
                break;
            }
            if (!input.isEmpty()) {
                try {
                    outputStream.writeObject(new Message(Message.Type.CHAT, input));
                    outputStream.reset();
                    System.out.println(username + " (you): " + input);
                } catch (Exception e) {
                    System.out.println("Lost connection to server.");
                    break;
                }
            }
        }

        try { socket.close(); } catch (Exception ignored) {}
    }

    class ServerListener implements Runnable {
        @Override
        public void run() {
            try {
                while (true) {
                    Message message = (Message) inputStream.readObject();
                    handleMessage(message);
                }
            } catch (Exception e) {
                System.out.println("\n[Disconnected from server]");
            }
        }

        private void handleMessage(Message message) {
            switch (message.getType()) {
                case PLAYER_JOINED:
                    System.out.println("[Lobby] " + message.getContent());
                    break;
                case CHAT:
                    System.out.println("[Chat] " + message.getContent());
                    break;
                default:
                    System.out.println("[Server] " + message.getContent());
                    break;
            }
        }
    }
}
