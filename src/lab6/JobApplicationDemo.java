package lab6;

import static common.LabForm.*;
import java.util.Scanner;

/**
 * Lab 6: User-defined exceptions demonstrating try, catch, throw, throws, and finally.
 */
class TooEarlyToApply extends Exception {
    TooEarlyToApply(String msg) { super(msg); }
}

class TooLateToApply extends Exception {
    TooLateToApply(String msg) { super(msg); }
}

public class JobApplicationDemo {
    static void validateAge(int age) throws TooEarlyToApply, TooLateToApply {   // throws
        if (age < 18) throw new TooEarlyToApply("Age " + age + " is below 18 - too early to apply.");  // throw
        if (age > 40) throw new TooLateToApply("Age " + age + " is above 40 - too late to apply.");
        System.out.println("Age " + age + " is within the eligible range (18-40).");
    }

    public static void run() {
        Scanner sc = form("Lab 6 - Job Application Details",
                "Applicant Name:", "Role Looking For:", "Age:");
        String name = readText(sc);
        String role = readText(sc);
        String ageText = readText(sc);

        System.out.println("Applicant : " + name);
        System.out.println("Role      : " + role);
        try {                                                                   // try
            int age = Integer.parseInt(ageText);
            System.out.println("Age       : " + age);
            validateAge(age);
            System.out.println("RESULT: Application ACCEPTED for " + name + ".");
        } catch (TooEarlyToApply e) {                                           // catch
            System.out.println("TooEarlyToApply: " + e.getMessage());
        } catch (TooLateToApply e) {
            System.out.println("TooLateToApply: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid age entered - please enter a whole number.");
        } finally {                                                             // finally
            System.out.println("[finally] Application processing completed.");
        }
    }
}

