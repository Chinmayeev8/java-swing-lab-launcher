package common;

/**
 * Callback interface so each lab program can stream its output
 * directly into the Swing GUI output area (or System.out in CLI mode).
 */
public interface LabOutput {
    void print(String text);
    void println(String text);
}

