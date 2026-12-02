package lab4.pkg1;

import common.LabOutput;

/**
 * Lab 4 (Package 1): Same-package non-subclass access test.
 */
public class SamePackageTester {
    public void testSamePackage(LabOutput out) {
        AccessBase base = new AccessBase();
        out.println("2. Same Package, Non-Subclass (lab4.pkg1.SamePackageTester):");
        out.println("  [private]   NOT accessible outside AccessBase");
        base.defaultMethod(out);
        base.protectedMethod(out);
        base.publicMethod(out);
    }
}

