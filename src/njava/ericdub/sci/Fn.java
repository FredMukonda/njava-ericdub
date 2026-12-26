package njava.ericdub.sci;

/** A function used as a value: written in the matrix language or built in. */
public final class Fn extends Val {
    @FunctionalInterface public interface Body { Val[] call(Engine e, Val[] args, int nout); }
    public final String name;
    final Ast.Def def;
    final Body body;
    public Fn(String name, Body body) { this.name = name; this.body = body; def = null; shared = true; }
    Fn(Ast.Def d) { name = d.name; def = d; body = null; shared = true; }
    public int rows() { return 1; }
    public int cols() { return 1; }
    public int type() { return def == null ? 130 : 13; }
    public String typeName() { return def == null ? "fptr" : "function"; }
    @Override public String toString() { return name + "()"; }
}
