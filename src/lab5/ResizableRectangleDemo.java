package lab5;

import static common.LabForm.*;
import java.util.Scanner;

/**
 * Lab 5: Interface Resizable implemented by Rectangle.
 */
interface Resizable {
    void resizeWidth(int width);
    void resizeHeight(int height);
}

class Rectangle implements Resizable {
    private int width, height;

    Rectangle(int width, int height) {
        this.width = width;
        this.height = height;
    }

    @Override
    public void resizeWidth(int width) {
        System.out.println("Resizing width : " + this.width + " -> " + width);
        this.width = width;
    }

    @Override
    public void resizeHeight(int height) {
        System.out.println("Resizing height: " + this.height + " -> " + height);
        this.height = height;
    }

    void display() {
        System.out.println("Rectangle: " + width + " x " + height + "  (area = " + (width * height) + ")");
    }
}

public class ResizableRectangleDemo {
    public static void run() {
        Scanner sc = form("Lab 5 - Resizable Rectangle",
                "Initial width:", "Initial height:", "New width:", "New height:");
        int w = readInt(sc);
        int h = readInt(sc);
        int newW = readInt(sc);
        int newH = readInt(sc);

        Rectangle r = new Rectangle(w, h);
        System.out.print("Initial -> "); r.display();
        r.resizeWidth(newW);
        r.resizeHeight(newH);
        System.out.print("Final   -> "); r.display();
    }
}

