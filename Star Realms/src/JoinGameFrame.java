import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class JoinGameFrame extends JFrame {
    private JTextField ipField;
    private JTextField portField;
    private JTextField usernameField;
    private JButton joinButton;
    private Consumer<ConnectionData> onJoinListener;

    public static class ConnectionData {
        public String ip;
        public int port;
        public String username;

        public ConnectionData(String ip, int port, String username) {
            this.ip = ip;
            this.port = port;
            this.username = username;
        }
    }

    public JoinGameFrame() {
        setTitle("Star Realms - Join Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(45, 45, 48));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel titleLabel = new JLabel("Join Game");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        JLabel ipLabel = new JLabel("Host IP Address:");
        ipLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(ipLabel, gbc);

        ipField = new JTextField(15);
        ipField.setText("127.0.0.1");
        gbc.gridx = 1;
        gbc.gridy = 1;
        panel.add(ipField, gbc);
        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(portLabel, gbc);

        portField = new JTextField(15);
        portField.setText("5000");
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(portField, gbc);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(usernameLabel, gbc);

        usernameField = new JTextField(15);
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(usernameField, gbc);
        joinButton = new JButton("Join Game");
        joinButton.setBackground(new Color(0, 120, 215));
        joinButton.setForeground(Color.WHITE);
        joinButton.setFont(new Font("Arial", Font.BOLD, 14));
        joinButton.addActionListener(this::onJoinClicked);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        panel.add(joinButton, gbc);

        getContentPane().add(panel);
        setVisible(true);
    }

    private void onJoinClicked(ActionEvent e) {
        String ip = ipField.getText().trim();
        String portText = portField.getText().trim();
        String username = usernameField.getText().trim();

        if (ip.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a host IP address.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int port;
        try {
            port = Integer.parseInt(portText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid port number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a username.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (onJoinListener != null) {
            joinButton.setEnabled(false);
            onJoinListener.accept(new ConnectionData(ip, port, username));
        }
    }

    public void setOnJoinListener(Consumer<ConnectionData> listener) {
        this.onJoinListener = listener;
    }

    public void enableInput(boolean enabled) {
        ipField.setEnabled(enabled);
        portField.setEnabled(enabled);
        usernameField.setEnabled(enabled);
        joinButton.setEnabled(enabled);
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Connection Error", JOptionPane.ERROR_MESSAGE);
        enableInput(true);
    }
}
