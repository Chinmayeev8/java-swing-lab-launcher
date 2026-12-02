package lab1;

import common.LabOutput;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Lab 1: 2D Plane Points with constructor overloading, move, add, and display.
 */
class Point2D {
    private double x;
    private double y;

    // 1. Default constructor
    public Point2D() {
        this.x = 0.0;
        this.y = 0.0;
    }

    // 2. Parameterized constructor
    public Point2D(double x, double y) {
        this.x = x;
        this.y = y;
    }

    // 3. Copy constructor
    public Point2D(Point2D other) {
        this.x = other.x;
        this.y = other.y;
    }

    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    public Point2D add(Point2D other) {
        return new Point2D(this.x + other.x, this.y + other.y);
    }

    public void display(String label, LabOutput out) {
        out.println(String.format("%s: (%.2f, %.2f)", label, x, y));
    }
}

public class Point2DDemo {
    public static void run(LabOutput out, Component parent) {
        out.println("=== Lab 1: 2D Plane Points (Constructor Overloading) ===");

        JTextField x1Field = new JTextField("3.0");
        JTextField y1Field = new JTextField("4.0");
        JTextField dxField = new JTextField("2.5");
        JTextField dyField = new JTextField("-1.5");
        JTextField x2Field = new JTextField("5.0");
        JTextField y2Field = new JTextField("6.0");

        JPanel panel = new JPanel(new GridLayout(6, 2, 6, 6));
        panel.add(new JLabel("Point 1 X:"));
        panel.add(x1Field);
        panel.add(new JLabel("Point 1 Y:"));
        panel.add(y1Field);
        panel.add(new JLabel("Move Point 1 by dX:"));
        panel.add(dxField);
        panel.add(new JLabel("Move Point 1 by dY:"));
        panel.add(dyField);
        panel.add(new JLabel("Point 2 X:"));
        panel.add(x2Field);
        panel.add(new JLabel("Point 2 Y:"));
        panel.add(y2Field);

        int result = JOptionPane.showConfirmDialog(
            parent, panel, "Lab 1 - Enter 2D Point Coordinates",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) {
            out.println("Execution cancelled by user.\n");
            return;
        }

        try {
            double x1 = Double.parseDouble(x1Field.getText().trim());
            double y1 = Double.parseDouble(y1Field.getText().trim());
            double dx = Double.parseDouble(dxField.getText().trim());
            double dy = Double.parseDouble(dyField.getText().trim());
            double x2 = Double.parseDouble(x2Field.getText().trim());
            double y2 = Double.parseDouble(y2Field.getText().trim());

            Point2D origin = new Point2D();
            Point2D p1 = new Point2D(x1, y1);
            Point2D p1Copy = new Point2D(p1);
            Point2D p2 = new Point2D(x2, y2);

            origin.display("Origin (Default Constructor)", out);
            p1.display("Point 1 (Parameterized Constructor)", out);
            p1Copy.display("Point 1 Copy (Copy Constructor)", out);
            p2.display("Point 2 (Parameterized Constructor)", out);

            p1.move(dx, dy);
            p1.display(String.format("Point 1 after move(%.2f, %.2f)", dx, dy), out);

            Point2D sum = p1.add(p2);
            sum.display("Sum (Point 1 + Point 2)", out);
            out.println("");
        } catch (NumberFormatException ex) {
            out.println("Error: Please enter valid numeric coordinates.\n");
        }
    }
}

