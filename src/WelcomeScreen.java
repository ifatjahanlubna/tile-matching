import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/*
Main title screen featuring difficulty selection and progress status.
*/
public class WelcomeScreen extends JFrame implements ActionListener {
    private final UIComponents.RoundedButton startButton;
    private final UIComponents.RoundedButton exitButton;
    public WelcomeScreen() {
        setTitle("Tile Matching Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 800);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                GradientPaint bg = new GradientPaint(0, 0, UIComponents.BG_DARK_TOP, 0, getHeight(), UIComponents.BG_DARK_BOTTOM);
                g2.setPaint(bg);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };

        JPanel heroCard = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UIComponents.enableGraphicsAntialiasing(g2);
                g2.setColor(UIComponents.CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 32, 32);
                g2.setColor(UIComponents.CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 32, 32);
                g2.dispose();
            }
        };
        heroCard.setOpaque(false);
        heroCard.setPreferredSize(new Dimension(560, 520));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(15, 20, 5, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel gameName = new JLabel("TILES MATCHING", SwingConstants.CENTER);
        gameName.setFont(UIComponents.FONT_TITLE);
        gameName.setForeground(UIComponents.TEXT_PRIMARY);
        heroCard.add(gameName, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 20, 15, 20);
        JLabel subtitle = new JLabel("PUZZLE ADVENTURE", SwingConstants.CENTER);
        subtitle.setFont(UIComponents.FONT_SUBTITLE);
        subtitle.setForeground(UIComponents.ACCENT_CYAN);
        heroCard.add(subtitle, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 20, 12, 20);
        startButton = new UIComponents.RoundedButton("START GAME", UIComponents.createPlayIcon(24, UIComponents.TEXT_PRIMARY));
        startButton.setPreferredSize(new Dimension(280, 56));
        startButton.setFont(UIComponents.FONT_BUTTON);
        startButton.setGradientEndColor(UIComponents.ACCENT_PURPLE_END);
        startButton.setCornerRadius(28);
        startButton.addActionListener(this);
        heroCard.add(startButton, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(5, 20, 15, 20);
        exitButton = new UIComponents.RoundedButton("EXIT", UIComponents.BTN_SECONDARY_BASE, UIComponents.BTN_SECONDARY_HOVER,
                UIComponents.TEXT_SECONDARY, UIComponents.createExitIcon(20, UIComponents.TEXT_SECONDARY));
        exitButton.setPreferredSize(new Dimension(280, 44));
        exitButton.setFont(UIComponents.FONT_BUTTON);
        exitButton.setCornerRadius(22);
        exitButton.addActionListener(this);
        heroCard.add(exitButton, gbc);

        mainPanel.add(heroCard);
        add(mainPanel, BorderLayout.CENTER);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == startButton) {
            new LevelWindow();
            dispose();
        } else if (e.getSource() == exitButton) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new WelcomeScreen();
    }
}
