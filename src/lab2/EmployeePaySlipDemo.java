package lab2;

import static common.LabForm.*;
import java.util.Scanner;

/**
 * Lab 2: Employee inheritance hierarchy and pay slip generation.
 */
class Employee {
    String empName, empId, address, mailId, mobileNo;
    double basicPay;

    Employee(String empName, String empId, String address,
             String mailId, String mobileNo, double basicPay) {
        this.empName = empName;
        this.empId = empId;
        this.address = address;
        this.mailId = mailId;
        this.mobileNo = mobileNo;
        this.basicPay = basicPay;
    }

    void generatePaySlip() { }

    private void row(String label, double value) {
        System.out.printf("%-26s: %12.2f%n", label, value);
    }

    /** Shared slip printing; each subclass supplies its own DA %. */
    protected void printSlip(String designation, double daPercent) {
        double da = basicPay * daPercent / 100.0;
        double hra = basicPay * 0.10;
        double pf = basicPay * 0.12;
        double club = basicPay * 0.001;
        double gross = basicPay + da + hra;
        double net = gross - (pf + club);

        System.out.println("==================== PAY SLIP ====================");
        System.out.println("Designation : " + designation);
        System.out.println("Name        : " + empName + "     ID: " + empId);
        System.out.println("Address     : " + address);
        System.out.println("Mail        : " + mailId + "     Mobile: " + mobileNo);
        System.out.println("--------------------------------------------------");
        row("Basic Pay (BP)", basicPay);
        row(String.format("DA (%.0f%% of BP)", daPercent), da);
        row("HRA (10% of BP)", hra);
        row("GROSS SALARY", gross);
        row("PF (12% of BP)", pf);
        row("Staff Club Fund (0.1%)", club);
        row("NET SALARY", net);
        System.out.println("==================================================\n");
    }
}

class AssistantProfessor extends Employee {
    AssistantProfessor(String n, String i, String a, String m, String p, double bp) {
        super(n, i, a, m, p, bp);
    }
    @Override void generatePaySlip() { printSlip("Assistant Professor", 60); }
}

class AssociateProfessor extends Employee {
    AssociateProfessor(String n, String i, String a, String m, String p, double bp) {
        super(n, i, a, m, p, bp);
    }
    @Override void generatePaySlip() { printSlip("Associate Professor", 70); }
}

class Professor extends Employee {
    Professor(String n, String i, String a, String m, String p, double bp) {
        super(n, i, a, m, p, bp);
    }
    @Override void generatePaySlip() { printSlip("Professor", 97); }
}

public class EmployeePaySlipDemo {
    public static void run() {
        int n = readInt(form("Lab 2 - Pay Slips", "Number of employees:=1"));
        if (n <= 0) {
            System.out.println("Number of employees must be greater than zero.");
            return;
        }
        Employee[] staff = new Employee[n];

        for (int i = 0; i < n; i++) {
            Scanner sc = form("Lab 2 - Employee " + (i + 1) + " of " + n,
                    "Designation:|Assistant Professor,Associate Professor,Professor",
                    "Name:", "Emp ID:", "Address:", "Mail ID:", "Mobile No:", "Basic Pay:");
            String designation = readText(sc);
            String name = readText(sc);
            String id = readText(sc);
            String address = readText(sc);
            String mail = readText(sc);
            String mobile = readText(sc);
            double bp = readDouble(sc);

            if (designation.startsWith("Assistant"))
                staff[i] = new AssistantProfessor(name, id, address, mail, mobile, bp);
            else if (designation.startsWith("Associate"))
                staff[i] = new AssociateProfessor(name, id, address, mail, mobile, bp);
            else
                staff[i] = new Professor(name, id, address, mail, mobile, bp);
        }

        System.out.println();
        for (Employee e : staff) e.generatePaySlip();     // polymorphic call
    }
}

