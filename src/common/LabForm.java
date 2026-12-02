package common;

import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Supplier;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Shared Swing pop-up input form, Scanner parsers, and thread-join utilities
 * used across laboratory programs.
 */
public class LabForm {

    /** Thrown when the user cancels a pop-up input form or stops the lab. */
    public static class CancelledException extends RuntimeException { }

    private static volatile Component parentComponent;
    private static volatile JDialog currentDialog;

    private LabForm() { }

    /** Sets the parent frame used to center modal input dialogs. */
    public static void setParent(Component parent) {
        parentComponent = parent;
    }

    /** Closes any currently open input form dialog (called when stopping a lab). */
    public static void closeActiveDialog() {
        JDialog d = currentDialog;
        if (d != null) {
            SwingUtilities.invokeLater(d::dispose);
        }
    }

    /**
     * Shows a pop-up form and returns a Scanner over the entered values
     * (one value per line, in field order).
     *
     * Field spec formats:
     *   "Label:"                    plain text field
     *   "Label:=default"            text field with a default value
     *   "Label:|Option1,Option2"    drop-down list
     * Pressing Cancel (or closing the form) cancels the lab.
     */
    public static Scanner form(String title, String... specs) {
        final String[] values = new String[specs.length];
        final boolean[] accepted = {false};

        try {
            SwingUtilities.invokeAndWait(() -> {
                JPanel panel = new JPanel(new GridLayout(0, 2, 10, 8));
                List<Supplier<String>> getters = new ArrayList<>();
                JComponent firstField = null;

                for (String spec : specs) {
                    String label = spec;
                    JComponent comp;
                    if (spec.contains("|")) {
                        label = spec.substring(0, spec.indexOf('|'));
                        JComboBox<String> box = new JComboBox<>(spec.substring(spec.indexOf('|') + 1).split(","));
                        comp = box;
                        getters.add(() -> String.valueOf(box.getSelectedItem()));
                    } else {
                        String def = "";
                        int eq = spec.indexOf('=');
                        if (eq >= 0) {
                            label = spec.substring(0, eq);
                            def = spec.substring(eq + 1);
                        }
                        JTextField tf = new JTextField(def, 18);
                        comp = tf;
                        getters.add(() -> tf.getText().trim());
                    }
                    panel.add(new JLabel(label));
                    panel.add(comp);
                    if (firstField == null) firstField = comp;
                }
                final JComponent focus = firstField;

                while (true) {
                    JOptionPane pane = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
                    JDialog dialog = pane.createDialog(parentComponent, title);
                    dialog.addWindowListener(new WindowAdapter() {
                        @Override public void windowOpened(WindowEvent e) {
                            if (focus != null) SwingUtilities.invokeLater(focus::requestFocusInWindow);
                        }
                    });
                    currentDialog = dialog;
                    dialog.setVisible(true);            // blocks until the form is closed
                    currentDialog = null;
                    dialog.dispose();

                    Object chosen = pane.getValue();
                    if (!(chosen instanceof Integer) || (Integer) chosen != JOptionPane.OK_OPTION) return;

                    boolean complete = true;
                    for (Supplier<String> g : getters) {
                        if (g.get().isEmpty()) complete = false;
                    }
                    if (complete) {
                        for (int i = 0; i < values.length; i++) values[i] = getters.get(i).get();
                        accepted[0] = true;
                        return;
                    }
                    JOptionPane.showMessageDialog(parentComponent, "Please fill in all fields.", title, JOptionPane.WARNING_MESSAGE);
                }
            });
        } catch (InterruptedException e) {
            throw new CancelledException();
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new RuntimeException(e.getCause());
        }

        if (!accepted[0]) throw new CancelledException();
        return new Scanner(String.join("\n", values));
    }

    public static String readText(Scanner sc) { return sc.nextLine().trim(); }

    public static int readInt(Scanner sc) { return Integer.parseInt(sc.nextLine().trim()); }

    public static double readDouble(Scanner sc) { return Double.parseDouble(sc.nextLine().trim()); }

    /** Waits for all threads; if the lab is stopped, the threads are interrupted too. */
    public static void joinAll(Thread... threads) throws InterruptedException {
        try {
            for (Thread t : threads) t.join();
        } catch (InterruptedException e) {
            for (Thread t : threads) t.interrupt();
            throw e;
        }
    }
}

