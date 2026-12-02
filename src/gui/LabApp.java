package gui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import common.LabForm;
import common.LabOutput;
import lab1.Point2DDemo;
import lab2.EmployeePaySlipDemo;
import lab3.ShapeAreaDemo;
import lab4.pkg2.AccessSpecifierDemo;
import lab5.ResizableRectangleDemo;
import lab6.JobApplicationDemo;
import lab7.MultiThreadDemo;
import lab8.ProducerConsumerDemo;
import lab9.ElectricityBillDemo;

/**
 * Java Laboratory Programs Launcher - 9 labs in one Swing application.
 *
 * - Click a lab button in the 3x3 grid at the bottom -> the lab runs on a background thread.
 * - Input is taken through a pop-up form (labelled fields, OK / Cancel).
 * - Everything the lab prints appears in "Program Output".
 */
public class LabApp extends JFrame {

    // ---- Modern Dark Theme Colour Constants
    private static final Color WINDOW_BG = new Color(0x0F172A);
    private static final Color HEADER_BG = new Color(0x1E1B4B);
    private static final Color HEADER_TITLE_FG = Color.WHITE;
    private static final Color HEADER_SUBTITLE_FG = new Color(0xC7D2FE);

    private static final Color OUTPUT_BG = new Color(0x020617);
    private static final Color OUTPUT_FG = new Color(0xE2E8F0);

    private static final Color LAB_BTN_BG = new Color(0x1E293B);
    private static final Color LAB_BTN_FG = new Color(0xF1F5F9);
    private static final Color LAB_BTN_BORDER = new Color(0x334155);
    private static final Color LAB_BTN_HOVER_BG = new Color(0x312E81);
    private static final Color LAB_BTN_HOVER_BORDER = new Color(0x818CF8);
    private static final Color LAB_BTN_RUNNING_BG = new Color(0x4F46E5);
    private static final Color LAB_BTN_RUNNING_FG = Color.WHITE;

    private static final Color STOP_BTN_BG = new Color(0xDC2626);
    private static final Color STOP_BTN_FG = Color.WHITE;
    private static final Color STOP_BTN_DISABLED_BG = new Color(0x475569);
    private static final Color CLEAR_BTN_BG = new Color(0x334155);
    private static final Color CLEAR_BTN_FG = Color.WHITE;

    private static final Color STATUS_BAR_BG = new Color(0x1E293B);
    private static final Color STATUS_BAR_FG = new Color(0x94A3B8);
    private static final Color ACCENT_COLOR = new Color(0x818CF8);

    private static final Font BUTTON_FONT = new Font(Font.SANS_SERIF, Font.BOLD, 14);

    private final JTextArea output = new JTextArea();
    private final JLabel status = new JLabel("Status: Ready");
    private final RoundedButton stopButton = createActionButton(
            "Stop Running Lab", STOP_BTN_BG, STOP_BTN_FG, STOP_BTN_DISABLED_BG);
    private final RoundedButton clearButton = createActionButton(
            "Clear Output", CLEAR_BTN_BG, CLEAR_BTN_FG, null);

    private Thread runner;          // touched on the Swing thread only
    private RoundedButton activeButton;

    interface Lab { void run() throws Exception; }

    // ================================================================ UI

    public LabApp() {
        super("Java Laboratory Programs Launcher (9 Labs)");
        LabForm.setParent(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(WINDOW_BG);

        // ---- 1. Header bar
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(HEADER_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, LAB_BTN_BORDER),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        JLabel title = new JLabel("Java OOP & Multithreading Lab Suite");
        title.setForeground(HEADER_TITLE_FG);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
        JLabel subtitle = new JLabel("Select any of the 9 lab programs below to execute and view output");
        subtitle.setForeground(HEADER_SUBTITLE_FG);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        header.add(title);
        header.add(subtitle);

        // ---- 2. Output panel (fills all remaining center space)
        output.setEditable(false);
        output.setBackground(OUTPUT_BG);
        output.setForeground(OUTPUT_FG);
        output.setCaretColor(Color.WHITE);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        output.setMargin(new Insets(10, 12, 10, 12));

        JScrollPane scroll = new JScrollPane(output);
        scroll.setBackground(WINDOW_BG);
        scroll.getViewport().setBackground(OUTPUT_BG);
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 10));
        scroll.setBorder(BorderFactory.createCompoundBorder(
                createAccentTitledBorder("Program Output"),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(WINDOW_BG);
        center.setBorder(BorderFactory.createEmptyBorder(10, 12, 6, 12));
        center.add(scroll, BorderLayout.CENTER);

        // ---- 3. Lab button panel (3x3 grid at bottom above status bar)
        JPanel labGrid = new JPanel(new GridLayout(3, 3, 10, 10));
        labGrid.setBackground(WINDOW_BG);
        labGrid.setBorder(BorderFactory.createCompoundBorder(
                createAccentTitledBorder("Lab Programs"),
                BorderFactory.createEmptyBorder(6, 8, 8, 8)));

        // Point2DDemo and AccessSpecifierDemo print their own heading line
        addLab(labGrid, "1. 2D Plane Points (Overloading)", null,
                () -> Point2DDemo.run(createLabOutput(), this));
        addLab(labGrid, "2. Employee Pay Slip (Inheritance)", "Lab 2: Employee Pay Slip (Inheritance)",
                EmployeePaySlipDemo::run);
        addLab(labGrid, "3. Shape Area (Polymorphism)", "Lab 3: Shape Area (Polymorphism)",
                ShapeAreaDemo::run);
        addLab(labGrid, "4. Access Specifiers (Packages)", null,
                () -> AccessSpecifierDemo.run(createLabOutput()));
        addLab(labGrid, "5. Resizable Rectangle (Interface)", "Lab 5: Resizable Rectangle (Interface)",
                ResizableRectangleDemo::run);
        addLab(labGrid, "6. Job Application (Exceptions)", "Lab 6: Job Application Exception Handling",
                JobApplicationDemo::run);
        addLab(labGrid, "7. Random / Square / Cube (3 Threads)", "Lab 7: Multithreading - Random / Square / Cube",
                MultiThreadDemo::run);
        addLab(labGrid, "8. Producer-Consumer (wait/notify)", "Lab 8: Producer-Consumer (wait/notify)",
                ProducerConsumerDemo::run);
        addLab(labGrid, "9. Electricity Bill (File I/O)", "Lab 9: Electricity Bill (File I/O)",
                ElectricityBillDemo::run);

        JPanel labGridWrapper = new JPanel(new BorderLayout());
        labGridWrapper.setBackground(WINDOW_BG);
        labGridWrapper.setBorder(BorderFactory.createEmptyBorder(2, 12, 10, 12));
        labGridWrapper.add(labGrid, BorderLayout.CENTER);

        // ---- 4. Status bar at the very bottom
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(STATUS_BAR_BG);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, LAB_BTN_BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));
        status.setForeground(STATUS_BAR_FG);
        status.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        statusBar.add(status, BorderLayout.WEST);

        JPanel actionButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionButtons.setBackground(STATUS_BAR_BG);
        actionButtons.add(stopButton);
        actionButtons.add(clearButton);
        statusBar.add(actionButtons, BorderLayout.EAST);

        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopLab());
        clearButton.addActionListener(e -> output.setText(""));

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setBackground(WINDOW_BG);
        bottomContainer.add(labGridWrapper, BorderLayout.CENTER);
        bottomContainer.add(statusBar, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(bottomContainer, BorderLayout.SOUTH);
    }

    private static TitledBorder createAccentTitledBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font(Font.SANS_SERIF, Font.BOLD, 13),
                ACCENT_COLOR);
    }

    private static RoundedButton createActionButton(String text, Color bg, Color fg, Color disabledBg) {
        RoundedButton btn = new RoundedButton(text, bg, bg, bg, ACCENT_COLOR, fg);
        btn.setDisabledBackground(disabledBg);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        return btn;
    }

    private void addLab(JPanel panel, String text, String headerText, Lab lab) {
        RoundedButton b = new RoundedButton(
                text, LAB_BTN_BG, LAB_BTN_HOVER_BG, LAB_BTN_BORDER, LAB_BTN_HOVER_BORDER, LAB_BTN_FG);
        b.setRunningColors(LAB_BTN_RUNNING_BG, LAB_BTN_RUNNING_FG);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        styleButton(b, false);
        b.addActionListener(e -> runLab(b, headerText, lab));
        panel.add(b);
    }

    private void styleButton(RoundedButton b, boolean active) {
        if (b != null) {
            b.setRunning(active);
        }
    }

    /** Custom rounded JButton ensuring consistent dark-theme rendering in Metal L&F. */
    private static class RoundedButton extends JButton {
        private static final int CORNER_RADIUS = 12;

        private final Color normalBg;
        private final Color hoverBg;
        private final Color normalBorder;
        private final Color hoverBorder;
        private final Color normalFg;
        private Color runningBg;
        private Color runningFg;
        private Color disabledBg;
        private boolean running = false;
        private boolean hovered = false;

        RoundedButton(String text, Color normalBg, Color hoverBg,
                      Color normalBorder, Color hoverBorder, Color normalFg) {
            super(text);
            this.normalBg = normalBg;
            this.hoverBg = hoverBg;
            this.normalBorder = normalBorder;
            this.hoverBorder = hoverBorder;
            this.normalFg = normalFg;

            setFont(BUTTON_FONT);
            setForeground(normalFg);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        void setRunningColors(Color runningBg, Color runningFg) {
            this.runningBg = runningBg;
            this.runningFg = runningFg;
        }

        void setDisabledBackground(Color disabledBg) {
            this.disabledBg = disabledBg;
        }

        void setRunning(boolean running) {
            this.running = running;
            setForeground(running && runningFg != null ? runningFg : normalFg);
            repaint();
        }

        @Override
        public void setEnabled(boolean enabled) {
            super.setEnabled(enabled);
            setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color border;
            if (!isEnabled() && disabledBg != null) {
                bg = disabledBg;
                border = disabledBg;
            } else if (running && runningBg != null) {
                bg = runningBg;
                border = hoverBorder != null ? hoverBorder : runningBg;
            } else if (hovered && isEnabled()) {
                bg = hoverBg;
                border = hoverBorder;
            } else {
                bg = normalBg;
                border = normalBorder;
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w - 1, h - 1, CORNER_RADIUS, CORNER_RADIUS);

            if (border != null) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, w - 1, h - 1, CORNER_RADIUS, CORNER_RADIUS);
            }

            if (!isEnabled()) {
                // Draw clean readable disabled text without Metal L&F emboss shadow
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                int tx = (w - fm.stringWidth(txt)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, tx, ty);
                g2.dispose();
                return;
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Custom dark-theme scrollbar using the accent colour for the thumb. */
    private static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = ACCENT_COLOR;
            this.trackColor = OUTPUT_BG;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            btn.setMinimumSize(new Dimension(0, 0));
            btn.setMaximumSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(OUTPUT_BG);
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(ACCENT_COLOR);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                    Math.max(1, thumbBounds.width - 4), Math.max(1, thumbBounds.height - 4), 8, 8);
            g2.dispose();
        }
    }

    /** LabOutput adapter forwarding print/println calls to the redirected System.out stream. */
    private LabOutput createLabOutput() {
        return new LabOutput() {
            @Override
            public void print(String text) {
                System.out.print(text);
            }

            @Override
            public void println(String text) {
                System.out.println(text);
            }
        };
    }

    // ================================================================ running labs

    /** Runs a lab on a background thread; System.out is redirected to the output area. */
    private void runLab(RoundedButton button, String headerText, Lab lab) {
        if (runner != null) {
            status.setText("Status: A lab is already running - click 'Stop Running Lab' first");
            return;
        }
        activeButton = button;
        styleButton(button, true);
        stopButton.setEnabled(true);
        status.setText("Status: Running " + button.getText());
        if (output.getDocument().getLength() > 0) {
            output.append("\n");
        }
        if (headerText != null && !headerText.isEmpty()) {
            output.append("=== " + headerText + " ===\n");
        }

        final String[] endStatus = {"Finished " + button.getText()};
        runner = new Thread(() -> {
            PrintStream originalOut = System.out;
            PrintStream ps = new PrintStream(new TextAreaStream(), true);
            System.setOut(ps);
            try {
                lab.run();
            } catch (LabForm.CancelledException e) {
                System.out.println("Cancelled by user.");
                endStatus[0] = "Cancelled " + button.getText();
            } catch (InterruptedException e) {
                System.out.println("\nStopped by user.");
                endStatus[0] = "Stopped " + button.getText();
            } catch (NumberFormatException e) {
                System.out.println("\nInvalid number entered: " + e.getMessage());
                endStatus[0] = "Invalid input in " + button.getText();
            } catch (Exception e) {
                System.out.println("\nError: " + e);
                endStatus[0] = "Error in " + button.getText();
            } finally {
                ps.flush();
                System.setOut(originalOut);
                SwingUtilities.invokeLater(() -> {
                    runner = null;
                    styleButton(activeButton, false);
                    activeButton = null;
                    stopButton.setEnabled(false);
                    status.setText("Status: " + endStatus[0]);
                });
            }
        }, "Lab-Runner");
        runner.start();
    }

    private void stopLab() {
        Thread t = runner;
        if (t != null) t.interrupt();
        LabForm.closeActiveDialog();
    }

    /** OutputStream that appends text to the output area (thread-safe). */
    private class TextAreaStream extends OutputStream {
        @Override public void write(int b) {
            append(String.valueOf((char) b));
        }
        @Override public void write(byte[] b, int off, int len) {
            append(new String(b, off, len, StandardCharsets.UTF_8));
        }
        private void append(String s) {
            SwingUtilities.invokeLater(() -> {
                output.append(s);
                output.setCaretPosition(output.getDocument().getLength());
            });
        }
    }

    // ---------------------------------------------------------------- main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LabApp().setVisible(true));
    }
}

