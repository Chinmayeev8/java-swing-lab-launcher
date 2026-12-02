package lab4.pkg2;

import common.LabOutput;
import lab4.pkg1.AccessBase;

/**
 * Lab 4 (Package 2): Different-package subclass access test.
 */
public class DiffPackageSubTester extends AccessBase {
    public void testDifferentPackageSubclass(LabOutput out) {
        out.println("3. Different Package, Subclass (lab4.pkg2.DiffPackageSubTester extends AccessBase):");
        out.println("  [private]   NOT accessible in subclass");
        out.println("  [default]   NOT accessible outside package lab4.pkg1");
        protectedMethod(out);
        publicMethod(out);
    }
}

