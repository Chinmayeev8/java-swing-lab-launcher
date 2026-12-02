package lab4.pkg2;

import common.LabOutput;
import lab4.pkg1.AccessBase;
import lab4.pkg1.SamePackageTester;

/**
 * Lab 4 (Package 2): Different-package non-subclass access test and full demo runner.
 */
public class AccessSpecifierDemo {
    public static void run(LabOutput out) {
        out.println("=== Lab 4: Access Specifiers (Same & Different Packages) ===");

        AccessBase base = new AccessBase();
        base.testSameClass(out);

        SamePackageTester samePkg = new SamePackageTester();
        samePkg.testSamePackage(out);

        DiffPackageSubTester diffSub = new DiffPackageSubTester();
        diffSub.testDifferentPackageSubclass(out);

        out.println("4. Different Package, Non-Subclass (lab4.pkg2.AccessSpecifierDemo):");
        out.println("  [private]   NOT accessible");
        out.println("  [default]   NOT accessible");
        out.println("  [protected] NOT accessible via base reference in non-subclass");
        base.publicMethod(out);
        out.println("");
    }
}

