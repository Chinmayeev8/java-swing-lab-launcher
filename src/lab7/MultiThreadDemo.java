package lab7;

import static common.LabForm.*;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Lab 7: Three threads: generator, square (even numbers), and cube (odd numbers).
 */
public class MultiThreadDemo {
    public static void run() throws InterruptedException {
        Scanner sc = form("Lab 7 - Multithreading",
                "How many random numbers:=6",
                "Maximum random value:=100",
                "Delay between numbers (ms):=1000");
        final int count = readInt(sc);
        final int max = readInt(sc);
        final int delay = readInt(sc);
        if (count <= 0 || max <= 0 || max > 100000 || delay < 0) {
            System.out.println("Invalid values: count and maximum must be positive (maximum <= 100000), delay >= 0.");
            return;
        }

        final int STOP = -1;
        BlockingQueue<Integer> evenQ = new LinkedBlockingQueue<>();
        BlockingQueue<Integer> oddQ = new LinkedBlockingQueue<>();

        Thread generator = new Thread(() -> {
            Random rnd = new Random();
            try {
                for (int i = 1; i <= count; i++) {
                    int n = rnd.nextInt(max) + 1;
                    System.out.println("[Thread-1 Generator] Generated #" + i + ": " + n);
                    if (n % 2 == 0) evenQ.put(n); else oddQ.put(n);
                    Thread.sleep(delay);
                }
                evenQ.put(STOP);
                oddQ.put(STOP);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Generator");

        Thread square = new Thread(() -> {
            try {
                while (true) {
                    int n = evenQ.take();
                    if (n == STOP) break;
                    System.out.println("  -> [Thread-2 Square] " + n + " is EVEN -> Square = " + ((long) n * n));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Square");

        Thread cube = new Thread(() -> {
            try {
                while (true) {
                    int n = oddQ.take();
                    if (n == STOP) break;
                    System.out.println("  -> [Thread-3 Cube]   " + n + " is ODD  -> Cube   = " + ((long) n * n * n));
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Cube");

        generator.start();
        square.start();
        cube.start();
        joinAll(generator, square, cube);
        System.out.println("Multi-thread execution finished.");
    }
}

