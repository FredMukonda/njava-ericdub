package njava.ericdub.sci;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Runs programs of the matrix language in which the econometric functions are written. One engine holds one workspace:
 * its variables, its random number generators and its options.
 */
public final class Engine {
    /** Built-in functions by name. */
    static final Map<String, Fn> BUILT = new HashMap<>();
    /** Functions kept in Java although a version in the matrix language exists. */
    static final java.util.Set<String> NATIVE = new java.util.HashSet<>(List.of("xlinfo", "xlread", "xlwrite", "readxlsx"));
    static { BMath.load(); BText.load(); BLin.load(); BStat.load(); BOpt.load(); BIo.load(); BPlot.load(); }

    /** Functions written in the matrix language, by name; filled when first needed. */
    private final Map<String, Fn> lib = new HashMap<>();
    private static final Fn NONE = new Fn("", null);
    /** Finds the source text of a function, or gives null. */
    public interface Source { String find(String name); }
    private final List<Source> sources = new ArrayList<>();
    final Map<String, Val> globals = new HashMap<>();
    final Frame base = new Frame(null, null);
    Frame frame = base;
    public PrintStream out = System.out;
    /** The folder that holds data and param. */
    public String home = "";
    final Random rnd = new Random();
    String lastError = ""; int lastErrorNumber = 0;
    /** The variables a function hands to its caller with resume. */
    private Map<String, Val> resumed;
    int depth = 0;
    /** Set from another thread to end the run. */
    public volatile boolean stop;
    boolean normalRand = false, warn = true;
    final Map<Integer, BIo.Open> files = new HashMap<>();
    final java.util.Set<String> changed = new java.util.HashSet<>();
    java.nio.file.Path folder;
    private java.nio.file.Path temp;
    /** A folder for the files that functions write while they work. */
    java.nio.file.Path temp() { if (temp == null) try { temp = java.nio.file.Files.createTempDirectory("ericdub"); temp.toFile().deleteOnExit(); } catch (IOException x) { throw new SciError("no folder for temporary files"); } return temp; }
    BOpt.Out lastOptim;

    private static final class Break extends RuntimeException { Break() { super(null, null, false, false); } }
    private static final class Continue extends RuntimeException { Continue() { super(null, null, false, false); } }
    static final class Return extends RuntimeException { Return() { super(null, null, false, false); } }
    private static final Break BREAK = new Break();
    private static final Continue CONTINUE = new Continue();
    private static final Return RETURN = new Return();

    public Engine() {
        base.vars.put("%pi", new Num(Math.PI).share()); base.vars.put("%e", new Num(Math.E).share());
        base.vars.put("%eps", new Num(Math.ulp(1.0)).share()); base.vars.put("%inf", new Num(Double.POSITIVE_INFINITY).share()); base.vars.put("%nan", new Num(Double.NaN).share());
        base.vars.put("%t", new Bool(true).share()); base.vars.put("%f", new Bool(false).share()); base.vars.put("%T", new Bool(true).share()); base.vars.put("%F", new Bool(false).share());
        base.vars.put("%i", new Num(1, 1, new double[]{0}, new double[]{1}).share());
        base.vars.put("%s", Poly.of("s", 0, 1).share()); base.vars.put("%z", Poly.of("z", 0, 1).share());
        base.vars.put("%io", Num.row(5, 6).share()); base.vars.put("%nargin", new Num(0).share());
        base.vars.put("TMPDIR", new Str(System.getProperty("java.io.tmpdir")).share()); base.vars.put("home", new Str(System.getProperty("user.home")).share());
        base.vars.put("SCI", new Str("SCI").share());
    }
    public void addSource(Source s) { sources.add(s); }

    // ---- variables
    public Val get(String name) { return look(name); }
    public void set(String name, Val v) { if (v == null) unset(name); else store(name, v.share()); }
    /** The names of the variables of the workspace. */
    public List<String> names() { ArrayList<String> a = new ArrayList<>(); for (String s : base.vars.keySet()) if (!BASE.contains(s)) a.add(s); java.util.Collections.sort(a); return a; }
    static final java.util.Set<String> BASE = java.util.Set.of("%pi", "%e", "%eps", "%inf", "%nan", "%t", "%f", "%T", "%F", "%i", "%s", "%z", "%io", "%nargin", "TMPDIR", "home", "SCI", "GROCERDIR");
    void unset(String name) { frame.vars.remove(name); }

    Val look(String name) {
        if (frame.globals == null) { Val v = frame.vars.get(name); if (v != null) return v; }
        if (!base.ever.contains(name)) return null;
        for (Frame f = frame; f != null; f = f.up) {
            if (f.globals != null && f.globals.contains(name)) { Val g = globals.get(name); if (g != null) return g; }
            Val v = f.vars.get(name); if (v != null) return v;
        }
        return null;
    }
    Val local(String name) {
        if (frame.globals != null && frame.globals.contains(name)) return globals.get(name);
        return frame.vars.get(name);
    }
    void store(String name, Val v) {
        if (frame.globals != null && frame.globals.contains(name)) globals.put(name, v); else frame.vars.put(name, v);
    }

    // ---- functions
    Fn function(String name) {
        Fn f = lib.get(name);
        if (f != null) return f == NONE ? null : f;
        Fn b = BUILT.get(name);
        String src = null;
        if (b == null || !NATIVE.contains(name)) for (Source s : sources) { src = s.find(name); if (src != null) break; }
        if (src != null) {
            for (Ast.St s : Parser.program(src)) if (s instanceof Ast.DefSt d) { d.d().file = name; Fn g = new Fn(d.d()); if (d.d().name.equals(name) || !lib.containsKey(d.d().name) && !known(d.d().name)) lib.put(d.d().name, g); }
            f = lib.get(name);
        }
        if (f == null) f = b;
        lib.put(name, f == null ? NONE : f);
        return f;
    }
    private boolean known(String n) { if (BUILT.containsKey(n)) return true; for (Source s : sources) if (s.find(n) != null) return true; return false; }

    /** Calls a function by its name. */
    public Val[] call(String name, int nout, Val... args) {
        Fn f = look(name) instanceof Fn g ? g : function(name);
        if (f == null) throw new SciError("Undefined variable: " + name, 4);
        return call(f, args, nout);
    }
    /** The arguments given by name to a drawing command, and the figures drawn so far. */
    Map<String, Val> given; final BPlot.Pen pen = new BPlot.Pen();
    Val call1(Fn f, Val... a) { Val[] r = call(f, a, 1); if (r.length == 0 || r[0] == null) throw new SciError(f.name + " gave no result"); return r[0]; }

    Val[] call(Fn f, Val[] args, int nout) { return call(f, args, null, nout); }
    private Val[] call(Fn f, Val[] args, Map<String, Val> named, int nout) {
        if (f.def == null) {
            if (named != null) if (BPlot.NAMED.contains(f.name)) given = named; else { ArrayList<Val> a = new ArrayList<>(Arrays.asList(args)); a.addAll(named.values()); args = a.toArray(new Val[0]); }
            if (BIo.OVERLOADED.contains(f.name) || args.length > 0 && args[0] instanceof Lst l && l.kind != 15 && !BIo.LISTY.contains(f.name)) {
                for (Val v : args) if (v instanceof Lst l && l.kind != 15) { Fn o = function("%" + l.typeName() + "_" + f.name); if (o != null) return call(o, args, nout); break; }
            }
            try { return f.body.call(this, args, nout); }
            catch (IndexOutOfBoundsException x) { SciError s = new SciError(f.name + ": Wrong number of input arguments (or an argument is too short).", 77); s.initCause(x); throw s; }
            catch (ClassCastException x) { SciError s = new SciError(f.name + ": Wrong type for an input argument (" + x.getMessage() + ")", 246); s.initCause(x); throw s; }
        }
        Ast.Def d = f.def;
        if (depth > 400) throw new SciError("the functions call each other too deeply", 26);
        Frame fr = new Frame(frame, d); fr.nin = args.length; fr.nout = nout;
        boolean va = d.varIn(); int np = d.in.size() - (va ? 1 : 0);
        if (args.length > np && !va) throw new SciError("Wrong number of input arguments.", 58);
        for (int i = 0; i < Math.min(np, args.length); i++) if (args[i] != null) { args[i].shared = true; fr.vars.put(d.in.get(i), args[i]); }
        if (va) { ArrayList<Val> rest = new ArrayList<>(); for (int i = np; i < args.length; i++) rest.add(args[i]); if (named != null) for (Map.Entry<String, Val> e : named.entrySet()) if (!d.in.contains(e.getKey())) rest.add(e.getValue()); fr.vars.put("varargin", new Lst(15, rest)); }
        if (named != null) for (Map.Entry<String, Val> e : named.entrySet()) if (d.in.contains(e.getKey())) { fr.vars.put(e.getKey(), e.getValue().share()); fr.nin = Math.max(fr.nin, 1 + d.in.indexOf(e.getKey())); }
        if (d.varOut()) fr.vars.put("varargout", new Lst(15, List.of()));
        Frame old = frame; frame = fr; depth++; boolean ic = inCondition; inCondition = false;
        Map<String, Val> give = null;
        try {
            try { run(d.body); } catch (Return r) { give = resumed; resumed = null; }
            catch (SciError e) { note(e, d); throw e; }
            catch (StackOverflowError e) { throw new SciError("the functions call each other too deeply", 26); }
            boolean vo = d.varOut(); int no = d.out.size() - (vo ? 1 : 0);
            int want = Math.max(1, nout); ArrayList<Val> r = new ArrayList<>();
            for (int i = 0; i < Math.min(no, want); i++) {
                Val v = local(d.out.get(i));
                if (v == null && i < nout) { SciError e = new SciError("Undefined variable '" + d.out.get(i) + "' in function '" + d.name + "'.", 4); note(e, d); throw e; }
                r.add(v);
            }
            if (vo) { Lst v = (Lst) local("varargout"); for (int i = 0; i < v.v.size() && r.size() < want; i++) r.add(v.v.get(i)); }
            while (!r.isEmpty() && r.get(r.size() - 1) == null) r.remove(r.size() - 1);
            return r.toArray(new Val[0]);
        } finally {
            frame = old; depth--; inCondition = ic;
            if (give != null) for (Map.Entry<String, Val> e : give.entrySet()) store(e.getKey(), e.getValue());
        }
    }
    /** Where an error went through, from the inside out. */
    static final java.util.WeakHashMap<SciError, StringBuilder> TRACE = new java.util.WeakHashMap<>();
    private void note(SciError e, Ast.Def d) { TRACE.computeIfAbsent(e, k -> new StringBuilder()).append("at line ").append(frame.line - d.line).append(" of function ").append(d.name).append('\n'); }
    public static String trace(SciError e) { StringBuilder b = TRACE.get(e); return b == null ? "" : b.toString(); }

    void resume(List<String> names, Val[] v) {
        resumed = new HashMap<>(); for (int i = 0; i < names.size() && i < v.length; i++) resumed.put(names.get(i), v[i].share());
        throw RETURN;
    }

    // ---- statements
    /** Runs a program text in the workspace; values of statements without a semicolon are shown. */
    public void eval(String text) { exec(Parser.program(text), true); }
    boolean showing = false;
    private void exec(List<Ast.St> p, boolean show) {
        boolean s = showing; showing = show;
        try { run(p); } catch (Return r) { resumed = null; } finally { showing = s; }
    }
    /** Runs a text inside the current function, as execstr does. */
    void execHere(String text) {
        boolean s = showing; showing = false;
        try { run(Parser.program(text)); } finally { showing = s; }
    }

    void run(List<Ast.St> body) { for (Ast.St s : body) run(s); }
    private void run(Ast.St s) {
        frame.line = s.line(); if (stop) throw new Error("stopped");
        if (s instanceof Ast.Assign a) { assign(a); return; }
        if (s instanceof Ast.Do d) {
            Val[] r; String nm = "ans";
            if (d.e() instanceof Ast.Var v) {
                Val x = look(v.name());
                if (x != null) { if (show(d.show())) display(v.name(), x); return; }
                Fn f = function(v.name());
                if (f == null) throw new SciError("Undefined variable: " + v.name(), 4);
                r = call(f, new Val[0], 0);
            } else if (d.e() instanceof Ast.Index ix) { ArrayList<Val> o = new ArrayList<>(); index(ix, o, 0); r = o.toArray(new Val[0]); }
            else r = new Val[]{value(d.e())};
            if (r.length > 0 && r[0] != null) { store("ans", r[0].share()); if (show(d.show())) display(nm, r[0]); }
            return;
        }
        if (s instanceof Ast.If f) {
            for (int i = 0; i < f.cond().size(); i++) if (cond(f.cond().get(i))) { run(f.then().get(i)); return; }
            if (f.other() != null) run(f.other());
            return;
        }
        if (s instanceof Ast.For f) {
            Val r = f.range() instanceof Ast.Range g ? value(g) : value(f.range());
            try {
                if (r instanceof Lst l) { for (int i = 0; i < l.v.size(); i++) { store(f.var(), l.v.get(i)); if (step(f.body())) break; } return; }
                Arr a = (Arr) r; if (a.size() == 0) return;
                if (a.r == 1 && a instanceof Num n && n.im == null) { for (int i = 0; i < n.re.length; i++) { store(f.var(), new Num(n.re[i])); if (step(f.body())) break; } return; }
                for (int j = 0; j < a.c; j++) { int[] p = new int[a.r]; for (int i = 0; i < a.r; i++) p[i] = i + j * a.r; store(f.var(), a.take(p, a.r, 1)); if (step(f.body())) break; }
            } finally { }
            return;
        }
        if (s instanceof Ast.While w) {
            while (cond(w.cond())) if (step(w.body())) return;
            if (w.other() != null) run(w.other());
            return;
        }
        if (s instanceof Ast.Select c) {
            Val on = value(c.on());
            for (int i = 0; i < c.cases().size(); i++) {
                Val k = value(c.cases().get(i)); boolean hit;
                if (on instanceof Lst || k instanceof Lst) hit = Ops.same(on, k); else { Val q = Ops.binary(this, "==", on, k); hit = Ops.truth(q); }
                if (hit) { run(c.then().get(i)); return; }
            }
            if (c.other() != null) run(c.other());
            return;
        }
        if (s instanceof Ast.Try t) {
            Frame f = frame; int d = depth;
            try { run(t.body()); }
            catch (SciError e) { frame = f; depth = d; lastError = e.getMessage(); lastErrorNumber = e.number; run(t.handler()); }
            return;
        }
        if (s instanceof Ast.DefSt d) { store(d.d().name, new Fn(d.d())); return; }
        if (s instanceof Ast.Jump j) { switch (j.kind()) { case "break": throw BREAK; case "continue": throw CONTINUE; default: resumed = null; throw RETURN; } }
    }
    /** In a condition the second part of a | b and a & b is looked at only when it matters. */
    private boolean cond(Ast.Ex c) { boolean o = inCondition; inCondition = true; try { return Ops.truth(value(c)); } finally { inCondition = o; } }
    private boolean step(List<Ast.St> b) { try { run(b); } catch (Break x) { return true; } catch (Continue x) { } return false; }
    private boolean show(boolean s) { return s && showing && frame == base; }
    void display(String name, Val v) {
        if (v instanceof Lst l && l.kind != 15) { Fn p = function("%" + l.typeName() + "_p"); if (p != null) { out.println(" " + name + "  = "); call(p, new Val[]{v}, 0); return; } }
        out.println(" " + name + "  = \n\n" + Fmt.show(v));
    }

    private void assign(Ast.Assign a) {
        if (a.to().size() == 1) {
            if (a.e() instanceof Ast.Index ix && ix.base() instanceof Ast.Var v && v.name().equals("resume")) { ArrayList<Val> o = args(ix.args(), null); resume(List.of(((Ast.Var) a.to().get(0)).name()), o.toArray(new Val[0])); }
            Val v = value(a.e());
            if (a.to().get(0) instanceof Ast.Var x) { v.shared |= a.e() instanceof Ast.Var; store(x.name(), v); if (show(a.show())) display(x.name(), v); return; }
            put(a.to().get(0), v);
            if (show(a.show())) { Ast.Ex b = a.to().get(0); while (!(b instanceof Ast.Var)) b = b instanceof Ast.Index i ? i.base() : ((Ast.Field) b).base(); display(((Ast.Var) b).name(), look(((Ast.Var) b).name())); }
            return;
        }
        int n = a.to().size(); ArrayList<Val> o = new ArrayList<>();
        if (a.e() instanceof Ast.Index ix) {
            if (ix.base() instanceof Ast.Var v && v.name().equals("resume")) { List<String> nm = new ArrayList<>(); for (Ast.Ex e : a.to()) nm.add(((Ast.Var) e).name()); resume(nm, args(ix.args(), null).toArray(new Val[0])); }
            index(ix, o, n);
        } else if (a.e() instanceof Ast.Var v && look(v.name()) == null) {
            Fn f = function(v.name()); if (f == null) throw new SciError("Undefined variable: " + v.name(), 4);
            o.addAll(Arrays.asList(call(f, new Val[0], n)));
        } else o.add(value(a.e()));
        if (o.size() < n) throw new SciError("Wrong number of output arguments.", 59);
        for (int i = n - 1; i >= 0; i--) { if (a.to().get(i) instanceof Ast.Var x) { Val v = o.get(i); if (v == null) throw new SciError("output number " + (i + 1) + " of the function was not given a value", 4); v.shared = true; store(x.name(), v); } else put(a.to().get(i), o.get(i)); }
        if (show(a.show())) for (int i = 0; i < n; i++) if (a.to().get(i) instanceof Ast.Var x) display(x.name(), o.get(i));
    }

    /** Stores v in a part of a variable: x(i), x(i,j), x('field'), x.field and any chain of these. */
    private void put(Ast.Ex to, Val v) {
        if (to instanceof Ast.Var x) { store(x.name(), v); return; }
        // the chain from the variable outwards
        ArrayList<Ast.Ex> chain = new ArrayList<>(); Ast.Ex b = to;
        while (!(b instanceof Ast.Var)) { chain.add(0, b); b = b instanceof Ast.Index i ? i.base() : b instanceof Ast.Field f ? f.base() : bad(); }
        String nm = ((Ast.Var) b).name(); Val cur = local(nm);
        store(nm, insert(cur, chain, 0, v));
    }
    private static Ast.Ex bad() { throw new SciError("this cannot stand at the left of an equal sign"); }

    private Val insert(Val cur, List<Ast.Ex> chain, int k, Val v) {
        if (k == chain.size()) return v;
        boolean last = k == chain.size() - 1;
        if (cur instanceof H || cur instanceof H.Many) {
            if (chain.get(k) instanceof Ast.Field f) { BPlot.put(cur, f.name(), last ? v : insert(prop(cur, f.name()), chain, k + 1, v)); return cur; }
            ArrayList<Val> w = args(((Ast.Index) chain.get(k)).args(), cur); if (!last) insert(part(cur, w), chain, k + 1, v); return cur;
        }
        if (chain.get(k) instanceof Ast.Field f) return setField(cur, f.name(), last ? v : insert(cur instanceof Lst l ? field(l, f.name()) : null, chain, k + 1, v), last && isNull(v));
        Ast.Index ix = (Ast.Index) chain.get(k);
        ArrayList<Val> a = args(ix.args(), cur == null ? Num.EMPTY() : cur);
        if (a.size() == 1 && a.get(0) instanceof Str s && s.s.length == 1 && (cur instanceof Lst || cur == null)) return setField(cur, s.s[0], last ? v : insert(cur instanceof Lst l ? field(l, s.s[0]) : null, chain, k + 1, v), false);
        if (cur instanceof Lst l) {
            if (a.size() == 1 && (a.get(0) instanceof Num || a.get(0) instanceof Bool || a.get(0) instanceof Lst) && (l.kind != 17)) {
                if (a.get(0) instanceof Lst path) return deep(l, path, 0, last ? v : insert(null, chain, k + 1, v));
                int q = (int) Ops.num(a.get(0)).re[0];
                if (q == 0) { Lst z = l.copy(); z.v.add(0, v.share()); return z; }
                Lst z = l.shared ? l.copy() : l;
                if (last && isNull(v)) { if (q <= z.v.size()) z.v.remove(q - 1); return z; }
                Val w = last ? v : insert(q <= l.v.size() ? own(l, q - 1) : null, chain, k + 1, v);
                while (z.v.size() < q) z.v.add(null);
                w.shared = last; z.v.set(q - 1, w); return z;
            }
            if (!last) v = insert(null, chain, k + 1, v);
            Fn o = function("%" + Ops.tcode(v) + "_i_" + l.typeName()); if (o == null) o = function("%l_i_" + l.typeName());
            if (o == null) throw new SciError("cannot store into this part of a value of type " + l.typeName(), 144);
            ArrayList<Val> b = new ArrayList<>(a); b.add(v); b.add(l); return call1(o, b.toArray(new Val[0]));
        }
        if (cur != null && !(cur instanceof Arr)) throw new SciError("cannot store into a part of a function");
        Arr x = cur == null ? Num.EMPTY() : (Arr) cur;
        if (!last) { // x(i)(j) = v
            Val part = Ops.get(x, a.toArray(new Val[0])); v = insert(part, chain, k + 1, v);
        }
        if (v instanceof Lst || v instanceof Fn) {
            if (x.size() == 0 && a.size() == 1 && v instanceof Lst && a.get(0) instanceof Num) { Lst z = new Lst(15, List.of()); int q = (int) Ops.num(a.get(0)).re[0]; while (z.v.size() < q) z.v.add(null); z.v.set(q - 1, v.share()); return z; }
            Fn o = function("%" + Ops.tcode(v) + "_i_" + Ops.tcode(x));
            if (o != null) { ArrayList<Val> b = new ArrayList<>(a); b.add(v); b.add(x); return call1(o, b.toArray(new Val[0])); }
            throw new SciError("a value of type " + v.typeName() + " cannot be stored in an array", 144);
        }
        Arr z = Ops.set(this, x, a.toArray(new Val[0]), (Arr) v);
        if (z == v) z = z.copy();
        return z;
    }
    /** Item i of a list; when the list is not shared the item may be changed in place unless the item itself is. */
    private static Val own(Lst l, int i) { Val v = l.v.get(i); if (v != null && l.shared) v.shared = true; return v; }
    private Val deep(Lst l, Lst path, int k, Val v) {
        Lst z = l.copy(); Val p = path.v.get(k); int q = p instanceof Str s ? l.field(s.s[0]) : (int) Ops.num(p).re[0] - 1;
        while (z.v.size() <= q) z.v.add(null);
        z.v.set(q, k == path.v.size() - 1 ? v.share() : z.v.get(q) instanceof Lst m ? deep(m, path, k + 1, v) : Ops.set(this, (Arr) z.v.get(q).share(), new Val[]{path.v.get(k + 1)}, (Arr) v)); return z;
    }
    static boolean isNull(Val v) { return v == NULL; }
    /** What null() gives: storing it removes an item. */
    static final Num NULL = new Num(0, 0); static { NULL.shared = true; }

    private Val field(Lst l, String n) { int i = l.field(n); return i < 0 || i >= l.v.size() ? null : own(l, i); }
    private Val setField(Val cur, String n, Val v, boolean drop) {
        if (cur == null || cur instanceof Arr a && a.size() == 0) { return Lst.typed(17, new String[]{"st", "dims", n}, Int.from(4, Num.row(1, 1)), v); }
        if (!(cur instanceof Lst l)) throw new SciError("a field can only be set in a typed list, not in a value of type " + cur.typeName());
        int i = l.field(n); Lst z = l.shared ? l.copy() : l;
        if (i < 0) {
            if (l.typeName().equals("st")) { Str h = l.names(); String[] s = Arrays.copyOf(h.s, h.s.length + 1); s[s.length - 1] = n; z.v.set(0, Str.row(s)); z.v.add(v.share()); return z; }
            Fn o = function("%" + Ops.tcode(v) + "_i_" + l.typeName());
            if (o != null) return call1(o, new Str(n), v, l);
            throw new SciError("Submatrix incorrectly defined.", 15);
        }
        while (z.v.size() <= i) z.v.add(null);
        v.shared = true; z.v.set(i, v); return z;
    }

    // ---- expressions
    Val value(Ast.Ex e) {
        if (e instanceof Ast.Const c) return c.v();
        if (e instanceof Ast.Var v) {
            Val x = look(v.name()); if (x != null) { x.shared = true; return x; }
            Fn f = function(v.name()); if (f == null) throw new SciError("Undefined variable: " + v.name(), 4);
            return f;
        }
        if (e instanceof Ast.Index ix) {
            // the common case x(i), x(i,j) on plain numbers
            ArrayList<Val> o = new ArrayList<>(2); index(ix, o, 1);
            if (o.isEmpty() || o.get(0) == null) throw new SciError("a value is needed here but nothing was given back");
            return o.get(0);
        }
        if (e instanceof Ast.Bin b) return binary(b);
        if (e instanceof Ast.Un u) { if (u.op().equals("(")) return value(u.a()); return Ops.unary(this, u.op(), fnCall(raw(u.a()))); }
        if (e instanceof Ast.Mat m) {
            ArrayList<List<Val>> rows = new ArrayList<>(m.rows().size());
            for (List<Ast.Ex> r : m.rows()) { ArrayList<Val> q = new ArrayList<>(r.size()); for (Ast.Ex x : r) multi(x, q); if (!q.isEmpty()) rows.add(q); }
            for (List<Val> r : rows) for (int i = 0; i < r.size(); i++) if (r.get(i) instanceof Fn f && r.size() + rows.size() > 2) r.set(i, fnCall(f));
            return Ops.matrix(this, rows);
        }
        if (e instanceof Ast.Range r) {
            Val a = raw(r.a()), s = r.step() == null ? null : raw(r.step()), b = raw(r.b());
            if (a instanceof Lst || b instanceof Lst) {
                String n = s == null ? "%" + Ops.tcode(a) + "_b_" + Ops.tcode(b) : "%" + Ops.tcode(a) + "_b_" + Ops.tcode(s); Fn f = function(n); if (f == null) throw new SciError("':' is not defined for these values (" + n + ")", 144);
                return s == null ? call1(f, a, b) : call1(f, a, s, b);
            }
            Num x = Ops.num(a), y = Ops.num(b), t = s == null ? null : Ops.num(s);
            if (x.re.length == 0 || y.re.length == 0 || t != null && t.re.length == 0) { throw new SciError("':': Wrong type for argument: Real scalar expected.", 246); }
            Num z = Ops.range(x.re[0], t == null ? 1 : t.re[0], y.re[0]);
            if (a instanceof Int i) return Int.from(i.kind, z);
            return z;
        }
        if (e instanceof Ast.Field f) {
            Val b = value(f.base());
            ArrayList<Val> o = new ArrayList<>(1); fieldOf(b, f.name(), o); return o.get(0);
        }
        if (e instanceof Ast.All) return Colon.ALL;
        if (e instanceof Ast.Dollar) { if (dollar == null) return Poly.of("$", 0, 1); return new Num(dollarValue()); }
        if (e instanceof Ast.Named n) return value(n.v());
        throw new SciError("unknown expression");
    }
    /** A value that is only read at once: a variable read this way is not marked as shared. */
    private Val raw(Ast.Ex e) {
        if (e instanceof Ast.Var v) { Val x = look(v.name()); if (x != null) return x; }
        return value(e);
    }
    /** A function named without parentheses inside a calculation is called. */
    private Val fnCall(Val v) { return v; }

    private Val binary(Ast.Bin b) {
        String op = b.op();
        if (op.equals("&&") || op.equals("||")) {
            boolean x = Ops.truth(raw(b.a()));
            if (op.equals("&&") ? !x : x) return new Bool(x);
            return new Bool(Ops.truth(raw(b.b())));
        }
        Val x = raw(b.a());
        if (op.equals("|") || op.equals("&")) {
            // in conditions the second part is only looked at when it matters
            if (inCondition && x instanceof Arr q && q.size() == 1 && (q instanceof Bool || q instanceof Num)) { boolean u = Ops.truth(q); if (op.equals("|") ? u : !u) return new Bool(u); }
        }
        Val y = raw(b.b());
        if (x instanceof Num p && y instanceof Num q && p.re.length == 1 && q.re.length == 1 && p.im == null && q.im == null) {
            double u = p.re[0], v = q.re[0];
            switch (op) {
                case "+": return new Num(u + v); case "-": return new Num(u - v); case "*": case ".*": return new Num(u * v); case "/": case "./": return new Num(u / v);
                case "==": return new Bool(u == v); case "<>": return new Bool(u != v); case "<": return new Bool(u < v); case ">": return new Bool(u > v); case "<=": return new Bool(u <= v); case ">=": return new Bool(u >= v);
                default:
            }
        }
        return Ops.binary(this, op, x, y);
    }
    boolean inCondition = false;

    // the array the current index is about, for $
    private Val dollar; private int dollarAt, dollarOf;
    private double dollarValue() {
        if (dollar instanceof Lst l && l.kind != 17) return l.v.size();
        if (dollar instanceof Lst l) { Val[] r = call("size", 1, l); Num n = Ops.num(r[0]); return dollarOf == 1 ? n.re[0] * (n.re.length > 1 ? n.re[1] : 1) : n.re[dollarAt]; }
        if (dollar instanceof H || dollar instanceof H.Many) return dollar.size();
        Arr a = (Arr) dollar; if (dollarOf == 1) return a.size();
        return Ops.fold(a.dims(), dollarOf)[dollarAt];
    }

    /** Evaluates arguments; "of" is the array they index, or null for a call. */
    private ArrayList<Val> args(List<Ast.Ex> a, Val of) { return args(a, of, null); }
    private ArrayList<Val> args(List<Ast.Ex> a, Val of, Map<String, Val> named) {
        ArrayList<Val> o = new ArrayList<>(a.size());
        Val d = dollar; int p = dollarAt, q = dollarOf;
        try {
            for (int i = 0; i < a.size(); i++) {
                Ast.Ex e = a.get(i);
                if (of != null || d == null) dollar = of;
                if (of != null) { dollarAt = i; dollarOf = a.size(); }
                if (e == null) { o.add(null); continue; }
                if (e instanceof Ast.Named n && named != null) { named.put(n.name(), value(n.v())); continue; }
                if (e instanceof Ast.Const c) { o.add(c.v()); continue; }
                if (of != null && e instanceof Ast.Var v) { Val x = look(v.name()); if (x != null) { o.add(x); continue; } }
                multi(e, o);
            }
        } finally { dollar = d; dollarAt = p; dollarOf = q; }
        return o;
    }
    /** Evaluates an expression that may stand for several values, as varargin(:) does. */
    private void multi(Ast.Ex e, List<Val> o) {
        if (e instanceof Ast.Index ix) {
            int n = o.size(); ArrayList<Val> r = new ArrayList<>(2); boolean list = index(ix, r, 1);
            if (list) o.addAll(r); else if (!r.isEmpty()) o.add(r.get(0));
            return;
        }
        if (e instanceof Ast.Field f) { ArrayList<Val> r = new ArrayList<>(1); fieldOf(value(f.base()), f.name(), r); o.addAll(r); return; }
        o.add(value(e));
    }

    private static Val prop(Val h, String n) { if (h instanceof H k) return k.prop(n); H.Many m = (H.Many) h; if (m.h.isEmpty()) throw new SciError("there is no such part in the drawing"); return m.h.get(0).prop(n); }
    private static Val part(Val h, List<Val> a) { if (a.isEmpty()) return h; int[] q = Ops.at(a.get(0), h.size(), false); ArrayList<H> o = new ArrayList<>(); for (int i : q) { if (i >= h.size()) throw new SciError("Invalid index.", 21); o.add(h instanceof H k ? k : ((H.Many) h).h.get(i)); } return o.size() == 1 ? o.get(0) : new H.Many(o); }
    private void fieldOf(Val b, String n, List<Val> o) {
        if (b instanceof H || b instanceof H.Many) { Val v = prop(b, n); v.shared = true; o.add(v); return; }
        if (b instanceof Lst l) {
            int i = l.field(n);
            if (i >= 0) { Val v = i < l.v.size() ? l.v.get(i) : null; if (v == null) throw new SciError("Undefined variable: the field '" + n + "' has no value", 117); v.shared = true; o.add(v); return; }
            Fn f = function("%" + l.typeName() + "_e"); if (f != null) { o.add(call1(f, new Str(n), l)); return; }
            throw new SciError("Unknown field : " + n + ".", 999);
        }
        throw new SciError("a value of type " + b.typeName() + " has no field '" + n + "'", 999);
    }

    /** x(...) or f(...). Returns true when the results are the several items of a list. */
    private boolean index(Ast.Index ix, List<Val> o, int nout) {
        Val b;
        if (ix.base() instanceof Ast.Var v) {
            b = look(v.name());
            if (b == null) {
                b = function(v.name());
                if (b == null) throw new SciError("Undefined variable: " + v.name(), 4);
            }
        } else if (ix.base() instanceof Ast.Index in) { ArrayList<Val> t = new ArrayList<>(1); index(in, t, 1); if (t.isEmpty()) throw new SciError("nothing to index"); b = t.get(0); }
        else b = value(ix.base());
        if (b instanceof Fn f) {
            HashMap<String, Val> named = null; for (Ast.Ex e : ix.args()) if (e instanceof Ast.Named) { named = new java.util.LinkedHashMap<>(); break; }
            ArrayList<Val> a = args(ix.args(), null, named);
            o.addAll(Arrays.asList(call(f, a.toArray(new Val[0]), named, nout))); return false;
        }
        ArrayList<Val> a = args(ix.args(), b);
        if (b instanceof H || b instanceof H.Many) { if (a.size() == 1 && a.get(0) instanceof Str s) o.add(prop(b, s.s[0])); else o.add(part(b, a)); return false; }
        if (b instanceof Arr x) {
            if (a.isEmpty()) { b.shared = true; o.add(b); return false; }
            for (Val q : a) if (q instanceof Lst || q instanceof Str) {
                Fn f = q instanceof Str ? null : function("%" + Ops.tcode(q) + "_e_" + Ops.tcode(b)); if (f == null) f = function("%" + Ops.tcode(b) + "_e");
                if (f == null) throw new SciError("Invalid index.", 21); a.add(b); o.add(call1(f, a.toArray(new Val[0]))); return false;
            }
            for (int i = 0; i < a.size(); i++) if (a.get(i) instanceof Poly p) { Num n = new Num(p.r, p.c); double d = a.size() == 1 ? x.size() : Ops.fold(x.dims(), a.size())[i]; for (int k = 0; k < p.p.length; k++) n.re[k] = Poly.at(p.p[k], d); a.set(i, n); }
            o.add(Ops.get(x, a.toArray(new Val[0]))); return false;
        }
        Lst l = (Lst) b;
        if (a.isEmpty()) { l.shared = true; o.add(l); return false; }
        if (a.size() == 1) {
            Val i = a.get(0);
            if (i instanceof Str s && l.kind != 15) {
                boolean all = true; for (String n : s.s) if (l.field(n) < 0) all = false;
                if (all || function("%" + l.typeName() + "_e") == null) { for (String n : s.s) fieldOf(l, n, o); return s.s.length != 1; }
            } else if (i instanceof Lst path) { Val c = l; for (Val p : path.v) { if (c instanceof Lst m) { if (p instanceof Str s) { ArrayList<Val> t = new ArrayList<>(); fieldOf(m, s.s[0], t); c = t.get(0); } else c = m.v.get((int) Ops.num(p).re[0] - 1); } else c = Ops.get((Arr) c, new Val[]{p}); } o.add(c); return false; }
            else if (l.kind != 17 && !(i instanceof Str)) {
                if (i instanceof Num n && n.re.length == 1) {
                    int q = (int) n.re[0]; if (q < 1 || q > l.v.size()) throw new SciError("Invalid index.", 21);
                    Val v = l.v.get(q - 1); if (v == null) throw new SciError("List element number " + q + " is Undefined.", 117); v.shared = true; o.add(v); return false;
                }
                for (int q : Ops.at(i, l.v.size(), false)) { Val v = l.v.get(q); if (v == null) throw new SciError("List element number " + (q + 1) + " is Undefined.", 117); v.shared = true; o.add(v); }
                return true;
            }
        }
        Fn f = function("%" + l.typeName() + "_e");
        if (f == null && l.kind == 16 && a.size() > 1 || f == null && l.kind == 15) { // l(i)(j) written l(i, j)
            throw new SciError("Invalid index.", 21);
        }
        if (f == null) throw new SciError("function %" + l.typeName() + "_e is not defined", 144);
        l.shared = true; a.add(l); o.add(call1(f, a.toArray(new Val[0]))); return false;
    }

    static String read(InputStream in) throws IOException { byte[] b = in.readAllBytes(); String s = new String(b, StandardCharsets.UTF_8); return s.indexOf('\ufffd') >= 0 ? new String(b, StandardCharsets.ISO_8859_1) : s; }
}
