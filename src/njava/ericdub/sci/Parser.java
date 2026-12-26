package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.List;
import njava.ericdub.sci.Lexer.T;
import njava.ericdub.sci.Lexer.Tok;

/** Reads a program text into its parsed form. */
final class Parser {
    private final List<Tok> k;
    private final String src;
    private int p = 0;
    /** What is around the current position: '[' inside a matrix, '(' inside parentheses. */
    private boolean mat = false;

    Parser(String src) { Lexer l = new Lexer(src); this.src = l.src; k = l.out; }

    static List<Ast.St> program(String src) {
        Parser q = new Parser(src);
        List<Ast.St> b = q.block();
        if (q.cur().t() != T.EOF) q.fail("unexpected '" + q.cur().s() + "'");
        return b;
    }

    /** One expression, or null when the text holds something else. */
    static Ast.Ex expression(String src) {
        List<Ast.St> b = program(src); if (b.size() == 1 && b.get(0) instanceof Ast.Do d) return d.e(); return null;
    }

    private Tok cur() { return k.get(p); }
    private Tok ahead(int n) { return k.get(Math.min(k.size() - 1, p + n)); }
    private boolean is(String s) { return cur().is(s); }
    private boolean eat(String s) { if (is(s)) { p++; return true; } return false; }
    private void need(String s) { if (!eat(s)) fail("expected '" + s + "' but found '" + cur().s().replace("\n", "end of line") + "'"); }
    private void fail(String m) { throw new SciError("syntax error at line " + cur().line() + ": " + m); }
    private void skipSep() { while (cur().t() == T.NL || is(";") || is(",")) p++; }

    /** Reads statements up to a closing keyword, which is left in place. */
    private List<Ast.St> block() {
        List<Ast.St> b = new ArrayList<>();
        while (true) {
            skipSep();
            Tok t = cur();
            if (t.t() == T.EOF) return b;
            if (t.t() == T.KEY && (t.s().equals("end") || t.s().equals("else") || t.s().equals("elseif") || t.s().equals("case") || t.s().equals("otherwise") || t.s().equals("endfunction") || t.s().equals("catch"))) return b;
            b.add(statement());
        }
    }

    private boolean endShow() {
        // ; hides the value of a statement
        if (eat(";")) return false;
        if (cur().t() == T.NL || is(",")) { p++; return true; }
        return true;
    }

    private Ast.St statement() {
        Tok t = cur(); int ln = t.line();
        if (t.t() == T.KEY) switch (t.s()) {
            case "if": {
                p++; List<Ast.Ex> c = new ArrayList<>(); List<List<Ast.St>> b = new ArrayList<>(); List<Ast.St> o = null;
                c.add(cond()); eatThen(); b.add(block());
                while (true) {
                    if (eat("elseif")) { c.add(cond()); eatThen(); b.add(block()); }
                    else if (is("else")) {
                        p++;
                        if (is("if") && false) p++;
                        o = block();
                    } else { need("end"); break; }
                }
                return new Ast.If(c, b, o, ln);
            }
            case "for": {
                p++; boolean par = eat("("); 
                String v = cur().s(); p++; need("=");
                Ast.Ex e = expr();
                if (par) eat(")");
                if (is(",") || is(";")) p++;
                eat("do"); eat("then");
                List<Ast.St> b = block(); need("end");
                return new Ast.For(v, e, b, ln);
            }
            case "while": {
                p++; Ast.Ex c = cond(); eatThen();
                List<Ast.St> b = block(), o = null; if (eat("else")) o = block(); need("end");
                return new Ast.While(c, b, o, ln);
            }
            case "select": case "switch": {
                p++; Ast.Ex on = expr(); skipSep();
                List<Ast.Ex> c = new ArrayList<>(); List<List<Ast.St>> b = new ArrayList<>(); List<Ast.St> o = null;
                while (eat("case")) { c.add(expr()); eatThen(); b.add(block()); }
                if (eat("else") || eat("otherwise")) o = block();
                need("end");
                return new Ast.Select(on, c, b, o, ln);
            }
            case "try": {
                p++; List<Ast.St> b = block(), h = List.of(); if (eat("catch")) h = block(); need("end");
                return new Ast.Try(b, h, ln);
            }
            case "function": return new Ast.DefSt(def(), ln);
            case "break": case "continue": p++; return new Ast.Jump(t.s(), ln);
            case "return": case "resume":
                p++;
                if (is("(")) { Ast.Ex e = new Ast.Index(new Ast.Var("resume"), args()); return new Ast.Do(e, endShow(), ln); }
                return new Ast.Jump("return", ln);
            default: fail("unexpected '" + t.s() + "'");
        }
        // [a, b] = ...
        if (is("[")) {
            int close = matching(p, "[", "]");
            if (close > 0 && k.get(close + 1).is("=")) {
                p++; List<Ast.Ex> to = new ArrayList<>(); boolean m0 = mat; mat = true;
                while (!is("]")) { if (eat(",")) continue; if (cur().t() == T.NL) { p++; continue; } to.add(postfix()); }
                mat = m0; need("]"); need("=");
                Ast.Ex e = rhs();
                return new Ast.Assign(to, e, endShow(), ln);
            }
        }
        if (is("(")) {
            int close = matching(p, "(", ")");
            if (close > 0 && k.get(close + 1).is("=")) {
                p++; List<Ast.Ex> to = new ArrayList<>();
                while (!is(")")) { if (eat(",")) continue; to.add(postfix()); }
                need(")"); need("=");
                return new Ast.Assign(to, rhs(), endShow(), ln);
            }
        }
        // command form: name word word
        if (t.t() == T.ID && ahead(1).sp() && ahead(1).line() == t.line() && (ahead(1).t() == T.ID || ahead(1).t() == T.NUM && !ahead(1).s().startsWith(".")) ) {
            p++; List<Ast.Ex> a = new ArrayList<>();
            while (cur().t() != T.NL && cur().t() != T.EOF && !is(";") && !is(",")) {
                StringBuilder w = new StringBuilder(cur().s()); p++;
                while (!cur().sp() && cur().t() != T.NL && cur().t() != T.EOF && !is(";") && !is(",")) { w.append(cur().s()); p++; }
                a.add(new Ast.Const(new Str(w.toString()).share()));
            }
            return new Ast.Do(new Ast.Index(new Ast.Var(t.s()), a), endShow(), ln);
        }
        Ast.Ex e = expr();
        if (eat("=")) {
            List<Ast.Ex> to = new ArrayList<>(); to.add(e);
            Ast.Ex v = rhs();
            // a = b = value
            if (is("=")) { p++; Ast.Ex w = rhs(); return new Ast.Assign(to, new Ast.Bin("==", v, w), endShow(), ln); }
            return new Ast.Assign(to, v, endShow(), ln);
        }
        if (is("+=") || is("-=")) {
            String o = cur().s().substring(0, 1); p++;
            List<Ast.Ex> to = new ArrayList<>(); to.add(e);
            return new Ast.Assign(to, new Ast.Bin(o, e, expr()), endShow(), ln);
        }
        if (cur().t() != T.NL && cur().t() != T.EOF && !is(";") && !is(",") && cur().t() != T.KEY) fail("unexpected '" + cur().s() + "'");
        return new Ast.Do(e, endShow(), ln);
    }

    private Ast.Ex rhs() {
        if (cur().t() == T.KEY && (is("return") || is("resume"))) { p++; return new Ast.Index(new Ast.Var("resume"), args()); }
        return expr();
    }
    private void eatThen() { while (true) { if (cur().t() == T.NL || is(",") || is(";")) { p++; continue; } if (is("then") || is("do")) { p++; } return; } }
    private Ast.Ex cond() {
        Ast.Ex e = expr();
        while (is("=")) { p++; e = new Ast.Bin("==", e, expr()); }
        return e;
    }

    private int matching(int q, String o, String c) {
        int d = 0;
        for (int i = q; i < k.size(); i++) {
            Tok t = k.get(i);
            if (t.t() == T.EOF) return -1;
            if (t.is("(") || t.is("[") || t.is("{")) d++;
            else if (t.is(")") || t.is("]") || t.is("}")) { d--; if (d == 0) return t.is(c) ? i : -1; }
            else if (o.equals("(") && t.t() == T.NL) return -1;
        }
        return -1;
    }

    private Ast.Def def() {
        Ast.Def d = new Ast.Def(); d.line = cur().line(); need("function");
        d.out = new ArrayList<>(); d.in = new ArrayList<>();
        if (is("[")) {
            p++; while (!is("]")) { if (is(",") || cur().t() == T.NL) { p++; continue; } d.out.add(cur().s()); p++; }
            p++; need("="); d.name = cur().s(); p++;
        } else {
            String a = cur().s(); p++;
            if (eat("=")) { d.out.add(a); d.name = cur().s(); p++; } else d.name = a;
        }
        if (eat("(")) {
            while (!is(")")) {
                if (is(",")) { p++; continue; }
                String a = cur().s(); p++; d.in.add(a);
                if (eat("=")) expr();
            }
            p++;
        }
        d.body = block();
        if (!eat("endfunction") && !eat("end") && cur().t() != T.EOF) fail("expected endfunction");
        return d;
    }

    // ---- expressions, lowest priority first
    private Ast.Ex expr() { return or(); }
    private Ast.Ex or() {
        Ast.Ex a = and();
        while (is("|") || is("||")) { if (sepHere()) break; String o = cur().s(); p++; a = new Ast.Bin(o, a, and()); }
        return a;
    }
    private Ast.Ex and() {
        Ast.Ex a = compare();
        while (is("&") || is("&&")) { String o = cur().s(); p++; a = new Ast.Bin(o, a, compare()); }
        return a;
    }
    private Ast.Ex compare() {
        Ast.Ex a = range();
        while (is("==") || is("~=") || is("<>") || is("<") || is(">") || is("<=") || is(">=")
                || (is("@") && (ahead(1).is("=")))) {
            if (is("@")) { p += 2; a = new Ast.Bin("<>", a, range()); continue; }
            String o = cur().s(); p++; if (o.equals("~=")) o = "<>";
            a = new Ast.Bin(o, a, range());
        }
        return a;
    }
    private Ast.Ex range() {
        if (is(":")) { Tok n = ahead(1); if (n.is(",") || n.is(")") || n.t() == T.NL || n.is(";")) { p++; return new Ast.All(); } }
        Ast.Ex a = sum();
        if (is(":") ) {
            p++; Ast.Ex b = sum();
            if (is(":")) { p++; Ast.Ex c = sum(); return new Ast.Range(a, b, c); }
            return new Ast.Range(a, null, b);
        }
        return a;
    }
    /** Inside a matrix, "a -b" is two elements but "a - b" is one. */
    private boolean sepHere() {
        return mat && cur().sp() && (is("+") || is("-")) && !ahead(1).sp();
    }
    private Ast.Ex sum() {
        Ast.Ex a = product();
        while ((is("+") || is("-")) && !sepHere()) { String o = cur().s(); p++; a = new Ast.Bin(o, a, product()); }
        return a;
    }
    private static final java.util.Set<String> MUL = java.util.Set.of("*", "/", "\\", ".*", "./", ".\\", ".*.", "./.", ".\\.");
    private Ast.Ex product() {
        Ast.Ex a = unary();
        while (cur().t() == T.OP && MUL.contains(cur().s())) { String o = cur().s(); p++; a = new Ast.Bin(o, a, unary()); }
        return a;
    }
    private Ast.Ex unary() {
        if (is("-")) { p++; return new Ast.Un("-", unary()); }
        if (is("+")) { p++; return new Ast.Un("+", unary()); }
        if (is("~") || is("@")) { p++; return new Ast.Un("~", unary()); }
        return power();
    }
    private Ast.Ex power() {
        Ast.Ex a = postfix();
        while (is("^") || is(".^") || is("**")) {
            String o = cur().s(); if (o.equals("**")) o = "^"; p++;
            a = new Ast.Bin(o, a, powerRight());
        }
        return a;
    }
    private Ast.Ex powerRight() {
        if (is("-") || is("+") || is("~")) { String o = cur().s(); p++; return new Ast.Un(o, powerRight()); }
        Ast.Ex b = postfix();
        // powers group from the right
        if (is("^") || is(".^") || is("**")) { String o = cur().s(); if (o.equals("**")) o = "^"; p++; return new Ast.Bin(o, b, powerRight()); }
        return b;
    }
    private Ast.Ex postfix() {
        Ast.Ex a = primary();
        while (true) {
            Tok t = cur();
            if (t.is("(") && !(mat && t.sp())) a = new Ast.Index(a, args());
            else if (t.is("{") && !(mat && t.sp())) fail("cells are not supported");
            else if ((t.is("'") || t.is(".'")) && !(mat && t.sp())) { p++; a = new Ast.Un(t.s(), a); }
            else if (t.is(".") && ahead(1).t() == T.ID && !ahead(1).sp() && !(mat && t.sp())) { p++; a = new Ast.Field(a, cur().s()); p++; }
            else return a;
        }
    }
    private List<Ast.Ex> args() {
        need("("); boolean m0 = mat; mat = false;
        List<Ast.Ex> a = new ArrayList<>();
        while (!is(")")) {
            if (is(",")) { p++; if (is(",") || is(")")) { if (is(")")) break; a.add(null); } continue; }
            if (cur().t() == T.NL) { p++; continue; }
            if (cur().t() == T.EOF) fail("a closing parenthesis is missing");
            if (cur().t() == T.ID && ahead(1).is("=")) { String n = cur().s(); p += 2; a.add(new Ast.Named(n, expr())); }
            else a.add(expr());
            if (!is(",") && !is(")") && cur().t() != T.NL) fail("unexpected '" + cur().s() + "', expecting ',' or ')'");
        }
        need(")"); mat = m0;
        return a;
    }
    private Ast.Ex primary() {
        Tok t = cur();
        switch (t.t()) {
            case NUM: p++; return new Ast.Const(new Num(t.v()).share());
            case STR: p++; return new Ast.Const(new Str(t.s()).share());
            case ID: p++; return new Ast.Var(t.s());
            case KEY:
                if (t.s().equals("resume") || t.s().equals("return")) { p++; return new Ast.Var("resume"); }
                break;
            case OP:
                if (t.s().equals("$")) { p++; return new Ast.Dollar(); }
                if (t.s().equals("(")) {
                    p++; boolean m0 = mat; mat = false; while (cur().t() == T.NL) p++;
                    Ast.Ex e = expr(); while (cur().t() == T.NL) p++;
                    if (is("=")) { p++; e = new Ast.Bin("==", e, expr()); }
                    mat = m0; need(")"); return e instanceof Ast.Var || e instanceof Ast.Index ? new Ast.Un("(", e) : e;
                }
                if (t.s().equals("[") || t.s().equals("{")) return matrix(t.s().equals("[") ? "]" : "}");
                if (t.s().equals(":")) { p++; return new Ast.All(); }
                break;
            default:
        }
        fail("unexpected '" + t.s().replace("\n", "end of line") + "'");
        return null;
    }
    private Ast.Ex matrix(String close) {
        p++; boolean m0 = mat; mat = true;
        List<List<Ast.Ex>> rows = new ArrayList<>(); List<Ast.Ex> row = new ArrayList<>();
        while (true) {
            if (is(close)) { p++; break; }
            if (cur().t() == T.EOF) fail("a closing bracket is missing");
            if (is(";") || cur().t() == T.NL) { p++; if (!row.isEmpty()) { rows.add(row); row = new ArrayList<>(); } continue; }
            if (is(",")) { p++; continue; }
            row.add(expr());
        }
        if (!row.isEmpty()) rows.add(row);
        mat = m0;
        return new Ast.Mat(rows);
    }
}
