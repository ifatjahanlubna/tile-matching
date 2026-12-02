import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

/*
 Central place for all the shared UI pieces - design colors,
 vector icons, modal dialogs, and the rounded button.
 */
public class UIComponents {
    protected UIComponents() {}

    // ModernUI - Colors and Fonts
    // Stores the colors and fonts used throughout the game interface.
    public static final class ModernUI {
        private ModernUI() {}

        public static final Color BG_DARK_TOP = new Color(15, 23, 42);
        public static final Color BG_DARK_BOTTOM = new Color(30, 41, 59);

        public static final Color CARD_BG = new Color(30, 41, 59, 230);
        public static final Color CARD_BORDER = new Color(51, 65, 85);
        public static final Color HUD_BG = new Color(15, 23, 42, 210);

        public static final Color ACCENT_PURPLE_START = new Color(99, 102, 241);
        public static final Color ACCENT_PURPLE_END = new Color(139, 92, 246);
        public static final Color ACCENT_HOVER_START = new Color(129, 140, 248);
        public static final Color ACCENT_HOVER_END = new Color(167, 139, 250);

        public static final Color ACCENT_CYAN = new Color(56, 189, 248);
        public static final Color ACCENT_GOLD = new Color(251, 191, 36);
        public static final Color ACCENT_ROSE = new Color(244, 63, 94);
        public static final Color ACCENT_EMERALD = new Color(52, 211, 153);

        public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
        public static final Color TEXT_SECONDARY = new Color(148, 163, 184);
        public static final Color TEXT_MUTED = new Color(100, 116, 139);

        public static final Color BTN_SECONDARY_BASE = new Color(51, 65, 85);
        public static final Color BTN_SECONDARY_HOVER = new Color(71, 85, 105);

        public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 48);
        public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 24);
        public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 20);
        public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 16);
        public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 18);
        public static final Font FONT_SMALL = new Font("Segoe UI", Font.BOLD, 14);

        public static void enableGraphicsAntialiasing(Graphics2D g2) {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        }
    }

    public static final Color BG_DARK_TOP = ModernUI.BG_DARK_TOP;
    public static final Color BG_DARK_BOTTOM = ModernUI.BG_DARK_BOTTOM;
    public static final Color CARD_BG = ModernUI.CARD_BG;
    public static final Color CARD_BORDER = ModernUI.CARD_BORDER;
    public static final Color HUD_BG = ModernUI.HUD_BG;
    public static final Color ACCENT_PURPLE_START = ModernUI.ACCENT_PURPLE_START;
    public static final Color ACCENT_PURPLE_END = ModernUI.ACCENT_PURPLE_END;
    public static final Color ACCENT_HOVER_START = ModernUI.ACCENT_HOVER_START;
    public static final Color ACCENT_HOVER_END = ModernUI.ACCENT_HOVER_END;
    public static final Color ACCENT_CYAN = ModernUI.ACCENT_CYAN;
    public static final Color ACCENT_GOLD = ModernUI.ACCENT_GOLD;
    public static final Color ACCENT_ROSE = ModernUI.ACCENT_ROSE;
    public static final Color ACCENT_EMERALD = ModernUI.ACCENT_EMERALD;
    public static final Color TEXT_PRIMARY = ModernUI.TEXT_PRIMARY;
    public static final Color TEXT_SECONDARY = ModernUI.TEXT_SECONDARY;
    public static final Color TEXT_MUTED = ModernUI.TEXT_MUTED;
    public static final Color BTN_SECONDARY_BASE = ModernUI.BTN_SECONDARY_BASE;
    public static final Color BTN_SECONDARY_HOVER = ModernUI.BTN_SECONDARY_HOVER;

    public static final Font FONT_TITLE = ModernUI.FONT_TITLE;
    public static final Font FONT_SUBTITLE = ModernUI.FONT_SUBTITLE;
    public static final Font FONT_HEADER = ModernUI.FONT_HEADER;
    public static final Font FONT_BODY = ModernUI.FONT_BODY;
    public static final Font FONT_BUTTON = ModernUI.FONT_BUTTON;
    public static final Font FONT_SMALL = ModernUI.FONT_SMALL;

    public static void enableGraphicsAntialiasing(Graphics2D g2) {
        ModernUI.enableGraphicsAntialiasing(g2);
    }

    // ModernIcons - Drawn Icons
    // Provides the custom icons used for different game actions.
    public static final class ModernIcons {
        private ModernIcons() {}

        public static Icon createTimerIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                int padding = 4;
                int r = Math.min(w, h) - padding * 2;
                int cx = w / 2;
                int cy = h / 2 + 1;

                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);
                g2.drawOval(cx - r / 2, cy - r / 2, r, r);
                g2.drawLine(cx - 3, cy - r / 2 - 3, cx + 3, cy - r / 2 - 3);
                g2.drawLine(cx, cy - r / 2 - 3, cx, cy - r / 2);
                g2.drawLine(cx, cy, cx, cy - r / 3);
                g2.drawLine(cx, cy, cx + r / 4, cy);
            });
        }

        public static Icon createMoveIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);
                int p = 3;
                g2.drawArc(p, p, w - p * 2, h - p * 2, 30, 120);
                g2.drawArc(p, p, w - p * 2, h - p * 2, 210, 120);

                Path2D a1 = new Path2D.Double();
                a1.moveTo(w * 0.70, h * 0.15);
                a1.lineTo(w * 0.85, h * 0.28);
                a1.lineTo(w * 0.65, h * 0.35);
                g2.fill(a1);

                Path2D a2 = new Path2D.Double();
                a2.moveTo(w * 0.30, h * 0.85);
                a2.lineTo(w * 0.15, h * 0.72);
                a2.lineTo(w * 0.35, h * 0.65);
                g2.fill(a2);
            });
        }

        public static Icon createScoreIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                int cx = w / 2;
                int cy = h / 2;
                int outerRadius = Math.min(w, h) / 2 - 2;
                int innerRadius = outerRadius / 2;

                Path2D star = new Path2D.Double();
                for (int i = 0; i < 10; i++) {
                    double angle = Math.PI / 2 + i * Math.PI / 5;
                    double r = (i % 2 == 0) ? outerRadius : innerRadius;
                    double x = cx + r * Math.cos(angle);
                    double y = cy - r * Math.sin(angle);
                    if (i == 0) star.moveTo(x, y);
                    else star.lineTo(x, y);
                }
                star.closePath();

                g2.setColor(color);
                g2.fill(star);
            });
        }

        public static Icon createLockIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);

                g2.drawArc((int)(w * 0.30), (int)(h * 0.15), (int)(w * 0.40), (int)(h * 0.45), 0, 180);

                int bodyX = (int)(w * 0.22);
                int bodyY = (int)(h * 0.42);
                int bodyW = (int)(w * 0.56);
                int bodyH = (int)(h * 0.45);
                g2.fillRoundRect(bodyX, bodyY, bodyW, bodyH, 6, 6);

                g2.setColor(ModernUI.BG_DARK_TOP);
                g2.fillOval(w / 2 - 3, bodyY + 6, 6, 6);
                g2.fillRect(w / 2 - 2, bodyY + 9, 4, 7);
            });
        }

        public static Icon createRestartIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);

                int p = 4;
                g2.drawArc(p, p, w - p * 2, h - p * 2, 45, 270);

                int ax = (int)(w * 0.72);
                int ay = (int)(h * 0.18);
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(ax - 6, ay);
                arrow.lineTo(ax + 4, ay);
                arrow.lineTo(ax, ay + 8);
                arrow.closePath();
                g2.fill(arrow);
            });
        }

        public static Icon createExitIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);

                g2.drawPolyline(new int[]{(int)(w * 0.55), (int)(w * 0.25), (int)(w * 0.25), (int)(w * 0.55)},
                                new int[]{(int)(h * 0.18), (int)(h * 0.18), (int)(h * 0.82), (int)(h * 0.82)}, 4);

                g2.drawLine((int)(w * 0.40), h / 2, (int)(w * 0.82), h / 2);
                Path2D head = new Path2D.Double();
                head.moveTo(w * 0.70, h * 0.35);
                head.lineTo(w * 0.85, h * 0.50);
                head.lineTo(w * 0.70, h * 0.65);
                g2.draw(head);
            });
        }

        public static Icon createMenuIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setColor(color);
                int s = (int)(size * 0.32);
                int gap = (int)(size * 0.14);
                int start = (int)(size * 0.11);

                g2.fillRoundRect(start, start, s, s, 4, 4);
                g2.fillRoundRect(start + s + gap, start, s, s, 4, 4);
                g2.fillRoundRect(start, start + s + gap, s, s, 4, 4);
                g2.fillRoundRect(start + s + gap, start + s + gap, s, s, 4, 4);
            });
        }

        public static Icon createPlayIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setColor(color);
                Path2D triangle = new Path2D.Double();
                triangle.moveTo(w * 0.28, h * 0.20);
                triangle.lineTo(w * 0.82, h * 0.50);
                triangle.lineTo(w * 0.28, h * 0.80);
                triangle.closePath();
                g2.fill(triangle);
            });
        }

        public static Icon createBackIcon(int size, Color color) {
            return new VectorIcon(size, size, (g2, w, h) -> {
                g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(color);

                Path2D chevron = new Path2D.Double();
                chevron.moveTo(w * 0.65, h * 0.20);
                chevron.lineTo(w * 0.30, h * 0.50);
                chevron.lineTo(w * 0.65, h * 0.80);
                g2.draw(chevron);
            });
        }

        // Defines how each custom icon should be drawn.
        private interface IconPainter {
            void paint(Graphics2D g2, int width, int height);
        }

        // Handles drawing and displaying icons using vector graphics.
        private static class VectorIcon implements Icon {
            private final int width;
            private final int height;
            private final IconPainter painter;

            VectorIcon(int width, int height, IconPainter painter) {
                this.width = width;
                this.height = height;
                this.painter = painter;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                ModernUI.enableGraphicsAntialiasing(g2);
                g2.translate(x, y);
                painter.paint(g2, width, height);
                g2.dispose();
            }

            @Override
            public int getIconWidth() { return width; }
            @Override
            public int getIconHeight() { return height; }
        }
    }

    public static Icon createTimerIcon(int size, Color color) { return ModernIcons.createTimerIcon(size, color); }
    public static Icon createMoveIcon(int size, Color color) { return ModernIcons.createMoveIcon(size, color); }
    public static Icon createScoreIcon(int size, Color color) { return ModernIcons.createScoreIcon(size, color); }
    public static Icon createLockIcon(int size, Color color) { return ModernIcons.createLockIcon(size, color); }
    public static Icon createRestartIcon(int size, Color color) { return ModernIcons.createRestartIcon(size, color); }
    public static Icon createExitIcon(int size, Color color) { return ModernIcons.createExitIcon(size, color); }
    public static Icon createMenuIcon(int size, Color color) { return ModernIcons.createMenuIcon(size, color); }
    public static Icon createPlayIcon(int size, Color color) { return ModernIcons.createPlayIcon(size, color); }
    public static Icon createBackIcon(int size, Color color) { return ModernIcons.createBackIcon(size, color); }

    // ModernDialog - Custom Popup Dialog
    public static final class ModernDialog {
        private ModernDialog() {}

        public static int showOptions(JFrame owner, String title, String message,
                                       String[] optionLabels, int primaryIndex) {
            Overlay overlay = new Overlay(owner, title, message, optionLabels, primaryIndex);
            overlay.setVisible(true);
            return overlay.selected;
        }

        // Builds the popup window that appears over the current game screen.
        private static final class Overlay extends JDialog {
            private int selected = -1;

            Overlay(JFrame owner, String title, String message, String[] optionLabels, int primaryIndex) {
                super(owner, ModalityType.APPLICATION_MODAL);
                setUndecorated(true);
                setResizable(false);

                boolean translucent = isTranslucencySupported();
                if (translucent) {
                    setBackground(new Color(0, 0, 0, 0));
                }

                JPanel scrim = buildScrim(translucent);
                JPanel card = buildCard(title, message, optionLabels, primaryIndex);

                GridBagConstraints centered = new GridBagConstraints();
                scrim.add(card, centered);
                setContentPane(scrim);

                setSize(owner.getSize());
                setLocationRelativeTo(owner);
            }

            private JPanel buildScrim(boolean translucent) {
                Color scrimColor = translucent ? new Color(8, 12, 24, 180) : new Color(15, 23, 42);
                JPanel scrim = new JPanel(new GridBagLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(scrimColor);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.dispose();
                    }
                };
                scrim.setOpaque(false);
                return scrim;
            }

            private JPanel buildCard(String title, String message, String[] optionLabels, int primaryIndex) {
                JPanel card = new JPanel(new BorderLayout(0, 20)) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        ModernUI.enableGraphicsAntialiasing(g2);
                        g2.setColor(ModernUI.CARD_BG);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                        g2.setColor(ModernUI.CARD_BORDER);
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                        g2.dispose();
                    }
                };
                card.setOpaque(false);
                card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

                JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
                titleLabel.setFont(ModernUI.FONT_SUBTITLE);
                titleLabel.setForeground(ModernUI.TEXT_PRIMARY);
                card.add(titleLabel, BorderLayout.NORTH);

                JLabel messageLabel = new JLabel(
                        "<html><div style='text-align:center;'>" + message.replace("\n", "<br>") + "</div></html>",
                        SwingConstants.CENTER);
                messageLabel.setFont(ModernUI.FONT_BODY);
                messageLabel.setForeground(ModernUI.TEXT_SECONDARY);
                card.add(messageLabel, BorderLayout.CENTER);

                card.add(buildButtonRow(optionLabels, primaryIndex), BorderLayout.SOUTH);
                return card;
            }

            private JPanel buildButtonRow(String[] optionLabels, int primaryIndex) {
                JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
                buttonRow.setOpaque(false);

                JButton defaultButton = null;
                for (int i = 0; i < optionLabels.length; i++) {
                    boolean primary = (i == primaryIndex);
                    RoundedButton button;

                    if (primary) {
                        button = new RoundedButton(optionLabels[i], ModernUI.ACCENT_PURPLE_START, ModernUI.ACCENT_HOVER_START, ModernUI.TEXT_PRIMARY);
                        button.setGradientEndColor(ModernUI.ACCENT_PURPLE_END);
                    } else {
                        button = new RoundedButton(optionLabels[i], ModernUI.BTN_SECONDARY_BASE, ModernUI.BTN_SECONDARY_HOVER, ModernUI.TEXT_SECONDARY);
                    }

                    button.setCornerRadius(22);
                    int index = i;
                    button.addActionListener(e -> {
                        selected = index;
                        dispose();
                    });

                    if (primary) {
                        defaultButton = button;
                    }
                    buttonRow.add(button);
                }

                if (defaultButton != null) {
                    getRootPane().setDefaultButton(defaultButton);
                }
                return buttonRow;
            }

            private static boolean isTranslucencySupported() {
                GraphicsDevice device = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
                return device.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSLUCENT);
            }
        }
    }

    public static int showOptions(JFrame owner, String title, String message, String[] optionLabels, int primaryIndex) {
        return ModernDialog.showOptions(owner, title, message, optionLabels, primaryIndex);
    }

    // RoundedButton - Pill-Shaped Button
    // Defines the custom rounded button used across the game interface.
    public static class RoundedButton extends JButton {
        private Color baseColor;
        private Color hoverColor;
        private Color gradientEndColor;
        private int cornerRadius = 24;
        private boolean hovered = false;
        private boolean pressed = false;

        public RoundedButton(String text) {
            this(text, ModernUI.ACCENT_PURPLE_START, ModernUI.ACCENT_HOVER_START, ModernUI.TEXT_PRIMARY);
        }

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor) {
            this(text, baseColor, hoverColor, textColor, null);
        }

        public RoundedButton(String text, Icon icon) {
            this(text, ModernUI.ACCENT_PURPLE_START, ModernUI.ACCENT_HOVER_START, ModernUI.TEXT_PRIMARY, icon);
        }

        public RoundedButton(Icon icon) {
            this("", ModernUI.BTN_SECONDARY_BASE, ModernUI.BTN_SECONDARY_HOVER, ModernUI.TEXT_PRIMARY, icon);
        }

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor, Icon icon) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;

            if (icon != null) {
                setIcon(icon);
                setIconTextGap(8);
            }

            setFont(ModernUI.FONT_BUTTON);
            setForeground(textColor);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = true;
                        repaint();
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (isEnabled()) {
                        pressed = false;
                        repaint();
                    }
                }
            });
        }

        public void setCornerRadius(int radius) {
            this.cornerRadius = radius;
            repaint();
        }

        public void setGradientEndColor(Color endColor) {
            this.gradientEndColor = endColor;
            repaint();
        }

        public void setBaseColor(Color color) {
            this.baseColor = color;
            repaint();
        }

        public void setHoverColor(Color color) {
            this.hoverColor = color;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            ModernUI.enableGraphicsAntialiasing(g2);

            int w = getWidth();
            int h = getHeight();

            if (!isEnabled()) {
                g2.setColor(new Color(30, 41, 59, 150));
                g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
                g2.setColor(ModernUI.CARD_BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, cornerRadius, cornerRadius);
                g2.dispose();
                super.paintComponent(g);
                return;
            }

            Color currentColor = hovered ? hoverColor : baseColor;

            if (gradientEndColor != null) {
                GradientPaint gp = new GradientPaint(0, 0, currentColor, 0, h, gradientEndColor);
                g2.setPaint(gp);
            } else {
                g2.setColor(currentColor);
            }

            if (hovered && !pressed) {
                g2.setColor(new Color(currentColor.getRed(), currentColor.getGreen(), currentColor.getBlue(), 60));
                g2.fillRoundRect(0, 0, w, h, cornerRadius, cornerRadius);
                g2.setColor(currentColor);
            }

            int offset = pressed ? 1 : 0;
            g2.fillRoundRect(offset, offset, w - (offset * 2), h - (offset * 2), cornerRadius, cornerRadius);

            g2.setColor(hovered ? ModernUI.ACCENT_CYAN : new Color(255, 255, 255, 30));
            g2.drawRoundRect(offset, offset, w - 1 - (offset * 2), h - 1 - (offset * 2), cornerRadius, cornerRadius);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
