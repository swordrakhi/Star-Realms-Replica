import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.LineBorder;

/**
 * Shared helpers for building card UI components used by both GameBoardFrame
 * and ServerBoardFrame.
 *
 * Two main pieces:
 *  - createCardComponent(): a JLabel with the card art at base size that
 *    pops up a larger floating preview on hover. The popup uses a JWindow
 *    so the zoomed card always floats above other components, regardless
 *    of layout manager.
 *  - simple image cache so the same card art isn't re-decoded constantly.
 */
public class CardComponentFactory {

    // Cache scaled icons keyed on path|w|h to avoid reloading.
    private static final Map<String, ImageIcon> ICON_CACHE = new HashMap<>();
    private static final ImageIcon MISSING = null;

    public static ImageIcon loadIcon(String path, int w, int h) {
        if (path == null) return MISSING;
        String key = path + "|" + w + "|" + h;
        ImageIcon cached = ICON_CACHE.get(key);
        if (cached != null) return cached;
        try {
            File f = new File(path);
            if (!f.exists()) return MISSING;
            ImageIcon raw = new ImageIcon(path);
            if (raw.getIconWidth() <= 0) return MISSING;
            Image scaled = raw.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            ImageIcon icon = new ImageIcon(scaled);
            ICON_CACHE.put(key, icon);
            return icon;
        } catch (Exception e) {
            return MISSING;
        }
    }

    /**
     * Create a card-shaped JLabel. If the image at cardPath cannot be loaded,
     * the label falls back to a simple colored placeholder showing the card
     * name. Hovering shows a larger zoomed preview floating above everything.
     */
    public static JLabel createCardComponent(Card card, int width, int height,
                                             boolean enableHoverZoom) {
        String path = card != null ? card.getImagePath() : null;
        String label = card != null ? card.getName() : "Card";

        JLabel comp = new JLabel();
        comp.setHorizontalAlignment(JLabel.CENTER);
        comp.setVerticalAlignment(JLabel.CENTER);
        comp.setPreferredSize(new Dimension(width, height));
        comp.setBorder(new LineBorder(new Color(180, 180, 200), 1));

        ImageIcon icon = loadIcon(path, width, height);
        if (icon != null) {
            comp.setIcon(icon);
        } else {
            comp.setText("<html><center>" + label + "</center></html>");
            comp.setOpaque(true);
            comp.setBackground(new Color(60, 60, 80));
            comp.setForeground(Color.WHITE);
            comp.setFont(new Font("Arial", Font.BOLD, 10));
        }

        if (enableHoverZoom && path != null) {
            attachHoverZoom(comp, path, label);
        }
        return comp;
    }

    /** Convenience overload taking a path directly (used for card backs etc). */
    public static JLabel createImageLabel(String cardPath, int width, int height,
                                          boolean enableHoverZoom) {
        JLabel comp = new JLabel();
        comp.setHorizontalAlignment(JLabel.CENTER);
        comp.setVerticalAlignment(JLabel.CENTER);
        comp.setPreferredSize(new Dimension(width, height));
        ImageIcon icon = loadIcon(cardPath, width, height);
        if (icon != null) {
            comp.setIcon(icon);
        } else {
            comp.setText("Card");
            comp.setOpaque(true);
            comp.setBackground(new Color(60, 60, 80));
            comp.setForeground(Color.WHITE);
        }
        if (enableHoverZoom && cardPath != null) {
            attachHoverZoom(comp, cardPath, "Card");
        }
        return comp;
    }

    /**
     * Make the component grow into a floating zoom preview when hovered.
     * Uses a JWindow so the zoomed image renders on top of everything,
     * unaffected by parent layout managers.
     */
    public static void attachHoverZoom(JComponent comp, String imagePath, String fallbackLabel) {
        final int zoomW = 280;
        final int zoomH = 440;

        comp.addMouseListener(new MouseAdapter() {
            JWindow popup;

            @Override
            public void mouseEntered(MouseEvent e) {
                showPopup(comp);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hidePopup();
            }

            private void showPopup(JComponent anchor) {
                if (popup != null) return;
                Window owner = SwingUtilities.getWindowAncestor(anchor);
                popup = new JWindow(owner);
                JLabel big = new JLabel();
                big.setHorizontalAlignment(JLabel.CENTER);
                big.setVerticalAlignment(JLabel.CENTER);
                big.setPreferredSize(new Dimension(zoomW, zoomH));
                big.setBackground(new Color(20, 20, 30));
                big.setOpaque(true);
                big.setBorder(new LineBorder(new Color(255, 215, 0), 3));
                ImageIcon big_icon = loadIcon(imagePath, zoomW - 8, zoomH - 8);
                if (big_icon != null) {
                    big.setIcon(big_icon);
                } else {
                    big.setText("<html><center><b>" + fallbackLabel + "</b></center></html>");
                    big.setForeground(Color.WHITE);
                    big.setFont(new Font("Arial", Font.BOLD, 18));
                }
                popup.getContentPane().add(big);
                popup.pack();
                Point p = anchor.getLocationOnScreen();
                int x = p.x + anchor.getWidth() / 2 - zoomW / 2;
                int y = p.y - zoomH - 10;
                Rectangle screen = anchor.getGraphicsConfiguration().getBounds();
                if (y < screen.y) y = p.y + anchor.getHeight() + 10;
                if (x < screen.x) x = screen.x;
                if (x + zoomW > screen.x + screen.width) x = screen.x + screen.width - zoomW;
                popup.setLocation(x, y);
                popup.setVisible(true);
            }

            private void hidePopup() {
                if (popup != null) {
                    popup.setVisible(false);
                    popup.dispose();
                    popup = null;
                }
            }
        });
    }

    /**
     * Show a modal dialog listing every card in `cards`, used when a player
     * clicks on their deck pile to inspect what's in it.
     */
    public static void showCardListDialog(Window parent, String title, java.util.List<Card> cards) {
        JDialog dialog = new JDialog(parent, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(900, 700);
        dialog.setLocationRelativeTo(parent);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBackground(new Color(15, 15, 25));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel header = new JLabel(title + "  (" + cards.size() + " cards)");
        header.setFont(new Font("Arial", Font.BOLD, 16));
        header.setForeground(new Color(220, 220, 255));
        content.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 6, 8, 8));
        grid.setBackground(new Color(15, 15, 25));
        for (Card c : cards) {
            grid.add(createCardComponent(c, 120, 180, true));
        }
        JScrollPane scroll = new JScrollPane(grid);
        scroll.getViewport().setBackground(new Color(15, 15, 25));
        scroll.setBorder(null);
        content.add(scroll, BorderLayout.CENTER);

        JButton close = new JButton("Close");
        close.addActionListener(ev -> dialog.dispose());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonRow.setBackground(new Color(15, 15, 25));
        buttonRow.add(close);
        content.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.setVisible(true);
    }
}
