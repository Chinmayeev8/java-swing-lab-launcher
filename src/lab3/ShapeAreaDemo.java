package lab3;

import static common.LabForm.*;
import java.util.Scanner;

/**
 * Lab 3: Runtime polymorphism with abstract class Shape.
 */
abstract class Shape {
    int a, b;

    Shape(int a, int b) {
        this.a = a;
        this.b = b;
    }

    abstract void area();   // empty method, overridden by subclasses
}

class Rectangle extends Shape {
    Rectangle(int l, int w) { super(l, w); }

    @Override
    void area() {
        System.out.println("Area of Rectangle (" + a + " x " + b + ") = " + (a * b));
    }
}

class Triangle extends Shape {
    Triangle(int base, int height) { super(base, height); }

    @Override
    void area() {
        System.out.println("Area of Triangle (base " + a + ", height " + b + ") = " + (0.5 * a * b));
    }
}

class Circle extends Shape {
    Circle(int r) { super(r, 0); }

    @Override
    void area() {
        System.out.printf("Area of Circle (radius %d) = %.2f%n", a, Math.PI * a * a);
    }
}

public class ShapeAreaDemo {
    public static void run() {
        Scanner sc = form("Lab 3 - Shape Dimensions",
                "Rectangle length:", "Rectangle width:",
                "Triangle base:", "Triangle height:",
                "Circle radius:");
        int length = readInt(sc);
        int width = readInt(sc);
        int base = readInt(sc);
        int height = readInt(sc);
        int radius = readInt(sc);

        Shape s;                 // one reference, many forms
        s = new Rectangle(length, width); s.area();
        s = new Triangle(base, height);   s.area();
        s = new Circle(radius);           s.area();
    }
}

