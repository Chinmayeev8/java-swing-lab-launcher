package lab9;

import static common.LabForm.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Lab 9: Electricity bill calculation using File I/O (consumers.txt).
 */
public class ElectricityBillDemo {
    static final String FILE_NAME = "consumers.txt";

    /** Slab-wise tariff: first 100, next 100, next 300, above 500. */
    static double calculateBill(int units, boolean domestic) {
        double[] rate = domestic ? new double[]{1, 2.5, 4, 6}
                                 : new double[]{2, 4.5, 6, 7};
        int[] slab = {100, 100, 300};
        double total = 0;
        int remaining = units;
        for (int i = 0; i < slab.length; i++) {
            int u = Math.min(remaining, slab[i]);
            total += u * rate[i];
            remaining -= u;
        }
        total += remaining * rate[3];
        return total;
    }

    public static void run() throws IOException {
        int n = readInt(form("Lab 9 - Electricity Bill", "Number of consumers (N):=2"));
        if (n <= 0) {
            System.out.println("N must be greater than zero.");
            return;
        }

        // 1) Accept details and store them in the text file
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (int i = 1; i <= n; i++) {
                Scanner sc = form("Lab 9 - Consumer " + i + " of " + n,
                        "Consumer Number:", "Consumer Name:",
                        "Previous Month Reading:", "Current Month Reading:",
                        "Type of EB Connection:|Domestic,Commercial");
                String no = readText(sc).replace(',', ' ');
                String name = readText(sc).replace(',', ' ');
                int prev = readInt(sc);
                int curr = readInt(sc);
                String type = readText(sc);
                pw.println(no + "," + name + "," + prev + "," + curr + "," + type);
            }
        }
        System.out.println("Details of " + n + " consumer(s) saved to: " + new File(FILE_NAME).getAbsolutePath());

        // 2) Read from the file, compute the bill, display
        System.out.println();
        System.out.println("--------------------------------------------------------------------------------");
        System.out.printf("%-8s %-14s %6s %6s %6s %-11s %12s%n",
                "ConsNo", "Name", "Prev", "Curr", "Units", "Type", "Bill (Rs.)");
        System.out.println("--------------------------------------------------------------------------------");

        try (Scanner fs = new Scanner(new File(FILE_NAME))) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] f = line.split(",");
                try {
                    int prev = Integer.parseInt(f[2]);
                    int curr = Integer.parseInt(f[3]);
                    if (curr < prev) {
                        System.out.printf("%-8s %-14s  Invalid readings (current < previous)%n", f[0], f[1]);
                        continue;
                    }
                    int units = curr - prev;
                    boolean domestic = f[4].equalsIgnoreCase("Domestic");
                    double bill = calculateBill(units, domestic);
                    System.out.printf("%-8s %-14s %6d %6d %6d %-11s %12.2f%n",
                            f[0], f[1], prev, curr, units, f[4], bill);
                } catch (NumberFormatException e) {
                    System.out.printf("%-8s %-14s  Invalid reading values%n", f[0], f[1]);
                }
            }
        }
        System.out.println("--------------------------------------------------------------------------------");
    }
}

