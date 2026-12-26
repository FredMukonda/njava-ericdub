package njava.ericdub.sci;

import java.util.List;

/** The parsed form of a program. */
final class Ast {
    private Ast() {}
    interface Ex {}
    record Const(Val v) implements Ex {}
    record Var(String name) implements Ex {}
    record All() implements Ex {}
    record Dollar() implements Ex {}
    /** f(args), x(args): which one is known when it runs. */
    record Index(Ex base, List<Ex> args) implements Ex {}
    record Named(String name, Ex v) implements Ex {}
    record Field(Ex base, String name) implements Ex {}
    record Bin(String op, Ex a, Ex b) implements Ex {}
    record Un(String op, Ex a) implements Ex {}
    record Range(Ex a, Ex step, Ex b) implements Ex {}
    record Mat(List<List<Ex>> rows) implements Ex {}

    interface St { int line(); }
    record Do(Ex e, boolean show, int line) implements St {}
    record Assign(List<Ex> to, Ex e, boolean show, int line) implements St {}
    record If(List<Ex> cond, List<List<St>> then, List<St> other, int line) implements St {}
    record For(String var, Ex range, List<St> body, int line) implements St {}
    record While(Ex cond, List<St> body, List<St> other, int line) implements St {}
    record Select(Ex on, List<Ex> cases, List<List<St>> then, List<St> other, int line) implements St {}
    record Try(List<St> body, List<St> handler, int line) implements St {}
    record Jump(String kind, int line) implements St {}
    record DefSt(Def d, int line) implements St {}

    /** A function definition. */
    static final class Def {
        String name; List<String> in, out; List<St> body; int line; String file = "";
        boolean varIn() { return !in.isEmpty() && in.get(in.size() - 1).equals("varargin"); }
        boolean varOut() { return !out.isEmpty() && out.get(out.size() - 1).equals("varargout"); }
    }
}
