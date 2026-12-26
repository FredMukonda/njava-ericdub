package njava.ericdub.sci;

/** The bare colon, meaning "everything" in an index. */
final class Colon extends Val {
    static final Colon ALL = new Colon();
    static { ALL.shared = true; }
    public int rows() { return -1; }
    public int cols() { return -1; }
    public int size() { return -1; }
    public int type() { return 129; }
    public String typeName() { return "implicitlist"; }
}
