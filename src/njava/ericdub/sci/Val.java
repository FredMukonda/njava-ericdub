package njava.ericdub.sci;

/** A value of the matrix language used by the ÉricDub engine: every variable holds one of its subclasses. */
public abstract class Val {
    /** True once a second variable, list or argument may point at this object: it must then be copied before a change. */
    boolean shared;

    /** Marks the value as shared and returns it. */
    public final Val share() { shared = true; return this; }

    /** Number of rows. */
    public abstract int rows();
    /** Number of columns (all dimensions after the first, multiplied, for arrays with more than two). */
    public abstract int cols();
    /** Number of elements. */
    public int size() { return rows() * cols(); }
    public boolean isEmpty() { return size() == 0; }
    /** The type code: 1 numbers, 2 polynomials, 4 booleans, 8 integers, 10 text, 13 functions, 15 lists, 16 and 17 typed lists. */
    public abstract int type();
    public abstract String typeName();
}
