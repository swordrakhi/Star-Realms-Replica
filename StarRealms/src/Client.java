import javax.swing.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class Client {

    private Socket socket;
    private ObjectOutputStream outputStream;
    private ObjectInputStream inputStream;
    private String username;
    private JoinGameFrame joinFrame;
    private GameBoardFrame gameBoardFrame;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Client client = new Client();
            client.showJoinFrame();
        });
    }

    private void showJoinFrame() {
        joinFrame = new JoinGameFrame();
        joinFrame.setOnJoinListener(connectionData -> {
            connectToServer(connectionData.ip, connectionData.port, connectionData.username);
        });
    }

    private void connectToServer(String ipAddress, int port, String user) {
        username = user;

        new Thread(() -> {
            int attempts = 0;
            boolean connected = false;

            while (!connected && attempts < 5) {
                try {
                    socket = new Socket(ipAddress, port);
                    outputStream = new ObjectOutputStream(socket.getOutputStream());
                    inputStream = new ObjectInputStream(socket.getInputStream());

                    outputStream.writeObject(new Message(Message.Type.JOIN_REQUEST, username));
                    outputStream.reset();

                    Message response = (Message) inputStream.readObject();

                    if (response.getType() == Message.Type.JOIN_ACCEPTED) {
                        connected = true;
                        SwingUtilities.invokeLater(() -> {
                            joinFrame.setVisible(false);
                            showGameBoard();
                            gameBoardFrame.addChatMessage("[SYSTEM] Connected! " + response.getContent());
                        });
                        Thread listenerThread = new Thread(new ServerListener());
                        listenerThread.setDaemon(true);
                        listenerThread.start();

                    } else if (response.getType() == Message.Type.JOIN_REJECTED) {
                        socket.close();
                        attempts++;
                        SwingUtilities.invokeLater(() -> {
                            joinFrame.showError("Username taken: " + response.getContent());
                        });
                    }

                } catch (Exception e) {
                    attempts++;
                    String errorMsg = "Connection failed: " + e.getMessage();
                    if (attempts < 5) {
                        errorMsg += "\nRetrying (" + attempts + "/5)...";
                    }
                    final String msg = errorMsg;
                    int finalAttempts = attempts;
                    SwingUtilities.invokeLater(() -> {
                        if (finalAttempts < 5) {
                            joinFrame.enableInput(false);
                            JOptionPane.showMessageDialog(joinFrame, msg, "Connection Error", JOptionPane.WARNING_MESSAGE);
                            joinFrame.enableInput(true);
                        } else {
                            joinFrame.showError("Could not connect after 5 attempts.");
                        }
                    });

                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }).start();
    }

    private void showGameBoard() {
        gameBoardFrame = new GameBoardFrame(username);
        gameBoardFrame.setOnMessageSentListener(message -> {
            try {
                outputStream.writeObject(new Message(Message.Type.CHAT, message));
                outputStream.reset();
                gameBoardFrame.addChatMessage(username + " (you): " + message);
            } catch (Exception e) {
                gameBoardFrame.addChatMessage("[ERROR] Failed to send message");
            }
        });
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
                SwingUtilities.invokeLater(() -> {
                    gameBoardFrame.showDisconnectedMessage();
                });
            }
        }

        private void handleMessage(Message message) {
            switch (message.getType()) {
                case PLAYER_JOINED:
                    SwingUtilities.invokeLater(() ->
                            gameBoardFrame.addChatMessage("[LOBBY] " + message.getContent())
                    );
                    break;
                case CHAT:
                    SwingUtilities.invokeLater(() ->
                            gameBoardFrame.addChatMessage(message.getContent())
                    );
                    break;
                case GAME_START:
                    SwingUtilities.invokeLater(() -> {
                        gameBoardFrame.addChatMessage("[SYSTEM] Game has started!");
                    });
                    break;
                case GAME_STATE_UPDATE:
                    if (message.getGameState() != null) {
                        SwingUtilities.invokeLater(() -> {
                            gameBoardFrame.updateGameState(message.getGameState());
                            String playerName = message.getGameState().getPlayer1Name().equals(username) ? 
                                    message.getGameState().getPlayer1Name() : message.getGameState().getPlayer2Name();
                            String opponentName = message.getGameState().getPlayer1Name().equals(username) ? 
                                    message.getGameState().getPlayer2Name() : message.getGameState().getPlayer1Name();
                            gameBoardFrame.setOpponentName(opponentName);
                            gameBoardFrame.displayPlayerHand(message.getGameState().getPlayerHand(playerName));
                        });
                    }
                    break;
                case TURN_END:
                case PLAYER_ACTION:
                    SwingUtilities.invokeLater(() ->
                            gameBoardFrame.addChatMessage("[GAME] " + message.getContent())
                    );
                    break;
                default:
                    SwingUtilities.invokeLater(() ->
                            gameBoardFrame.addChatMessage("[SERVER] " + message.getContent())
                    );
                    break;
            }
        }
    }
}
