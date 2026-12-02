package lab4.pkg1;

import common.LabOutput;

/**
 * Lab 4 (Package 1): Demonstrates private, default, protected, and public methods.
 */
public class AccessBase {
    private void privateMethod(LabOutput out) {
        out.println("  [private]   AccessBase.privateMethod() invoked");
    }

    void defaultMethod(LabOutput out) {
        out.println("  [default]   AccessBase.defaultMethod() invoked");
    }

    protected void protectedMethod(LabOutput out) {
        out.println("  [protected] AccessBase.protectedMethod() invoked");
    }

    public void publicMethod(LabOutput out) {
        out.println("  [public]    AccessBase.publicMethod() invoked");
    }

    public void testSameClass(LabOutput out) {
        out.println("1. Inside Same Class (lab4.pkg1.AccessBase):");
        privateMethod(out);
        defaultMethod(out);
        protectedMethod(out);
        publicMethod(out);
    }
}

