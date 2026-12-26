package njava.ericdub.sci;

/** An error raised by the engine or by a function's own error message. */
public final class SciError extends RuntimeException {
    public final int number;
    public SciError(String m) { this(m, 999); }
    public SciError(String m, int number) { super(m); this.number = number; }
}
