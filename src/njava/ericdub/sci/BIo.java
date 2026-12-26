package njava.ericdub.sci;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Built-in functions for variables, lists, files, messages and dates. */
final class BIo extends B {
    private BIo() {}
    /** Functions that look first for a version written for a typed list. */
    static final Set<String> OVERLOADED = Set.of();
    /** Functions that take typed lists as they are. */
    static final Set<String> LISTY = Set.of("typeof", "type", "list", "tlist", "mlist", "getfield", "setfield", "definedfields", "fieldnames", "isfield", "lstcat", "exists", "isdef", "save", "null", "isempty", "string", "disp", "isequal", "resume", "return", "optim", "error", "struct");

    static SciError err(String m) { return new SciError(m, 999); }
    static Path path(Engine e, String f) { return path(e, f, false); }
    /** Files that belong to the package are never changed: a new version is kept beside them for this session. */
    static Path path(Engine e, String f, boolean write) {
        f = f.replace('\\', '/'); String h = e.home.replace('\\', '/');
        if (!h.isEmpty() && f.startsWith(h)) { String q = f.substring(h.length()).replaceAll("^/+", ""); if (q.startsWith("tmp/") || q.equals("tmp") || q.startsWith("temp/")) return e.temp().resolve(q.substring(q.indexOf('/') + 1)); if (write || e.changed.contains(q)) { if (write) e.changed.add(q); return e.temp().resolve("kept").resolve(q); } return Path.of(h, q); }
        return Path.of(f);
    }
    static String read(Engine e, String f) {
        Path p = path(e, f); try { if (!Files.exists(p) && e.folder != null && !p.isAbsolute()) p = e.folder.resolve(p); byte[] b = Files.readAllBytes(p); String s = new String(b, StandardCharsets.UTF_8); return s.indexOf('\ufffd') >= 0 ? new String(b, StandardCharsets.ISO_8859_1) : s; }
        catch (IOException x) { throw new SciError("Cannot open file " + f + ".", 241); }
    }
    static void write(Engine e, String f, String text, boolean add) {
        Path p = path(e, f, true); try { if (p.getParent() != null) Files.createDirectories(p.getParent()); if (add) Files.writeString(p, text, StandardOpenOption.CREATE, StandardOpenOption.APPEND); else Files.writeString(p, text); } catch (IOException x) { throw new SciError("Cannot write file " + f + ".", 240); }
    }
    static final class Open { String name; int at; String[] lines; }
    static Open open(Engine e, Val v) { Open o = e.files.get((int) Ops.num(v).re[0]); if (o == null) throw err("the file is not open"); return o; }
    static String text(Val v) { return String.join("\n", BText.str(v).s) + (v.size() == 0 ? "" : "\n"); }
    static final LocalDate ZERO = LocalDate.of(0, 1, 1);
    static double datenum(double[] v) { // y m d h m s ; month and day may run over
        int y = (int) v[0], m = (int) v[1] - 1; y += Math.floorDiv(m, 12); m = Math.floorMod(m, 12); double d = java.time.temporal.ChronoUnit.DAYS.between(ZERO, LocalDate.of(y, m + 1, 1)) + 1 + v[2] - 1; return d + ((v.length > 3 ? v[3] : 0) * 3600 + (v.length > 4 ? v[4] : 0) * 60 + (v.length > 5 ? v[5] : 0)) / 86400;
    }
    static Num shape(Lst l) { return new Num(l.v.size()); }
    static final long START = System.nanoTime();

    static void load() {
        v("type", a -> n(a[0].type())); v("typeof", a -> new Str(a[0].typeName()));
        f("list", (e, a, n) -> r(new Lst(15, Arrays.asList(a))));
        f("tlist", (e, a, n) -> r(typed(16, a))); f("mlist", (e, a, n) -> r(typed(17, a)));
        f("struct", (e, a, n) -> { ArrayList<String> k = new ArrayList<>(List.of("st", "dims")); ArrayList<Val> v = new ArrayList<>(); v.add(Int.from(4, Num.row(1, 1))); for (int i = 0; i + 1 < a.length; i += 2) { k.add(s(a[i])); v.add(a[i + 1]); } return r(Lst.typed(17, k.toArray(new String[0]), v.toArray(new Val[0]))); });
        v("null", a -> Engine.NULL);
        v("getfield", a -> { Lst l = (Lst) a[1]; if (a[0] instanceof Str s) { Val x = l.get(s.s[0]); if (x == null) throw err("Unknown field : " + s.s[0]); return x; } int i = i(a, 0); if (i < 1 || i > l.v.size() || l.v.get(i - 1) == null) throw new SciError("Invalid index.", 21); return l.v.get(i - 1); });
        v("setfield", a -> { Lst l = ((Lst) a[2]).copy(); int i = i(a, 0); while (l.v.size() < i) l.v.add(null); l.v.set(i - 1, a[1].share()); return l; });
        v("macrovar", a -> { if (!(a[0] instanceof Fn f) || f.def == null) throw err("macrovar: a function is expected"); return Lst.list(f.def.in.isEmpty() ? Num.EMPTY() : Str.col(f.def.in.toArray(new String[0])), f.def.out.isEmpty() ? Num.EMPTY() : Str.col(f.def.out.toArray(new String[0])), Num.EMPTY(), Num.EMPTY(), Num.EMPTY()); });
        v("definedfields", a -> { Lst l = (Lst) a[0]; ArrayList<Double> o = new ArrayList<>(); for (int i = 0; i < l.v.size(); i++) if (l.v.get(i) != null) o.add(i + 1.0); return Num.row(o.stream().mapToDouble(x -> x).toArray()); });
        v("fieldnames", a -> { Str s = ((Lst) a[0]).names(); int k = s.s.length > 1 && s.s[0].equals("st") ? 2 : 1; return Str.col(Arrays.copyOfRange(s.s, k, s.s.length)); });
        v("isfield", a -> { Str q = (Str) a[1]; Bool z = new Bool(q.r, q.c); for (int i = 0; i < z.b.length; i++) z.b[i] = a[0] instanceof Lst l && l.field(q.s[i]) >= 0; return z; });
        f("exists", (e, a, n) -> { Str s = (Str) a[0]; String w = a.length > 1 ? s(a[1]) : "all"; Num z = new Num(s.r, s.c); for (int i = 0; i < z.re.length; i++) z.re[i] = exists(e, s.s[i], w) ? 1 : 0; return r(z); });
        f("isdef", (e, a, n) -> { Str s = (Str) a[0]; String w = a.length > 1 && s(a[1]).startsWith("l") ? "local" : "all"; Bool z = new Bool(s.r, s.c); for (int i = 0; i < z.b.length; i++) z.b[i] = exists(e, s.s[i], w); return r(z); });
        f("argn", (e, a, n) -> { int k = a.length == 0 ? 0 : i(a, 0); Num o = n(e.frame.nout), i = n(e.frame.nin); return k == 1 ? r(o) : k == 2 ? r(i) : r(o, i); });
        f("global", (e, a, n) -> { for (Val v : a) for (String s : ((Str) v).s) { if (e.frame.globals == null) e.frame.globals = new HashSet<>(); if (!e.globals.containsKey(s)) { Val old = e.frame.vars.get(s); e.globals.put(s, old == null ? Num.EMPTY() : old); } e.frame.globals.add(s); e.frame.vars.remove(s); e.frame.ever.add(s); } return r(); });
        f("isglobal", (e, a, n) -> r(b(e.globals.containsKey(s(a[0])))));
        f("clear", (e, a, n) -> { if (a.length == 0) { e.frame.vars.keySet().removeIf(k -> !Engine.BASE.contains(k)); e.frame.globals = null; } else for (Val v : a) for (String s : ((Str) v).s) { e.frame.vars.remove(s); if (e.frame.globals != null) e.frame.globals.remove(s); } return r(); });
        f("clearglobal", (e, a, n) -> { if (a.length == 0) e.globals.clear(); else for (Val v : a) e.globals.remove(s(v)); return r(); });
        f("who", (e, a, n) -> { ArrayList<String> o = new ArrayList<>(); if (is(a, 0, "global")) o.addAll(e.globals.keySet()); else for (Frame f = e.frame; f != null; f = f.up) for (String s : f.vars.keySet()) if (!o.contains(s)) o.add(s); java.util.Collections.sort(o); return r(Str.col(o.toArray(new String[0]))); });
        f("resume", (e, a, n) -> { e.resume(List.of(), a); return r(); }); f("return", (e, a, n) -> { e.resume(List.of(), a); return r(); });

        // ---- messages
        f("error", (e, a, n) -> {
            if (a.length == 0) throw err("error"); int k = 999, i = 0; if (a[0] instanceof Num) { k = i(a, 0); i = 1; if (a.length == 1) { String m = e.lastErrorNumber == k ? e.lastError : k == 4 ? "Undefined variable." : k == 0 ? null : "error " + k; if (m == null) return r(); throw new SciError(m, k); } }
            String m = String.join("\n", ((Str) a[i]).s); if (a.length > i + 1 && !(a.length == i + 2 && a[i + 1] instanceof Num && !m.contains("%"))) m = Fmt.printf("error", m, Arrays.copyOfRange(a, i + 1, a.length)); else if (a.length == i + 2 && a[i + 1] instanceof Num) k = i(a, i + 1); throw new SciError(m, k);
        });
        f("warning", (e, a, n) -> { if (is(a, 0, "off")) { e.warn = false; return r(); } if (is(a, 0, "on")) { e.warn = true; return r(); } if (is(a, 0, "query")) return r(new Str(e.warn ? "on" : "off")); if (e.warn && a[0] instanceof Str s) { String m = String.join("\n", s.s); if (a.length > 1) m = Fmt.printf("warning", m, Arrays.copyOfRange(a, 1, a.length)); e.out.println("WARNING: " + m); } return r(); });
        f("lasterror", (e, a, n) -> { Str s = Str.col(e.lastError.split("\n")); int k = e.lastErrorNumber; if (a.length == 0 || truth(a, 0)) { e.lastError = ""; e.lastErrorNumber = 0; } return r(s, n(k)); }); f("geterrmsg", (e, a, n) -> r(new Str(e.lastError)));
        f("abort", (e, a, n) -> { throw err("stopped"); });
        for (String q : new String[]{"halt", "pause", "xpause", "sleep", "lines", "stacksize", "funcprot", "ieee", "beep", "tic", "ilib_verbose", "mclearerr", "help"}) f(q, (e, a, n) -> r(n > 0 ? new Val[]{n(0)} : new Val[0]));
        f("format", (e, a, n) -> { if (a.length == 0) return r(Num.row(1, Fmt.WIDTH.get()[0])); for (Val v : a) if (v instanceof Num q) { Fmt.WIDTH.get()[0] = Math.max(2, Math.min(25, (int) q.re[0])); break; } return r(); });
        f("disp", (e, a, n) -> { for (int i = 0; i < a.length; i++) { if (a[i] instanceof Lst l && l.kind != 15) { Fn p = e.function("%" + l.typeName() + "_p"); if (p != null) { e.out.println(); e.call(p, new Val[]{l}, 0); continue; } } e.out.print("\n" + Fmt.show(a[i])); } return r(); });
        f("mprintf", (e, a, n) -> { e.out.print(Fmt.printf("mprintf", s(a[0]), Arrays.copyOfRange(a, 1, a.length))); return r(); }); also("mprintf", "printf");
        f("print", (e, a, n) -> { for (int i = 1; i < a.length; i++) e.out.print(Fmt.show(a[i])); return r(); });

        // ---- files
        f("write", (e, a, n) -> {
            Arr x = (Arr) a[1]; String t; if (a.length > 2 && a[2] instanceof Str f) t = String.join("\n", Fmt.fortran(x, f.s[0])); else if (x instanceof Str s) { StringBuilder b = new StringBuilder(); for (int i = 0; i < s.r; i++) { if (i > 0) b.append('\n'); for (int j = 0; j < s.c; j++) b.append(s.s[i + j * s.r]); } t = b.toString(); } else { t = Fmt.show(x); if (t.endsWith("\n")) t = t.substring(0, t.length() - 1); }
            if (x.size() == 0) return r(); if (a[0] instanceof Str f) write(e, f.s[0], t + "\n", false); else if (i(a, 0) == 6) e.out.println(t); else write(e, open(e, a[0]).name, t + "\n", true); return r();
        });
        f("read", (e, a, n) -> {
            String t = a[0] instanceof Str f ? read(e, f.s[0]) : read(e, open(e, a[0]).name); int m = i(a, 1), c = i(a, 2); String[] l = t.split("\r?\n"); if (a.length > 3) return r(Str.col(m > 0 ? Arrays.copyOf(l, Math.min(m, l.length)) : l));
            ArrayList<Double> v = new ArrayList<>(); for (String q : l) for (String w : q.trim().split("[\\s,]+")) if (!w.isEmpty()) v.add(BText.value(w)); int R = m > 0 ? m : v.size() / c; Num z = new Num(R, c); for (int i = 0; i < R; i++) for (int j = 0; j < c; j++) z.re[i + j * R] = v.get(i * c + j); return r(z);
        });
        f("mopen", (e, a, n) -> { String f = s(a[0]), m = a.length > 1 ? s(a[1]) : "r"; Open o = new Open(); o.name = f; if (m.startsWith("w")) write(e, f, "", false); else if (m.startsWith("r") && !Files.exists(path(e, f))) { if (n > 1) return r(n(-2), n(-2)); throw new SciError("mopen: Cannot open file " + f + ".", 999); } int k = 7; while (e.files.containsKey(k)) k++; e.files.put(k, o); return r(n(k), n(0)); });
        f("file", (e, a, n) -> { if (is(a, 0, "open")) { Open o = new Open(); o.name = s(a[1]); if (!is(a, 2, "old")) write(e, o.name, "", false); int k = 7; while (e.files.containsKey(k)) k++; e.files.put(k, o); return r(n(k), n(0)); } if (is(a, 0, "close")) for (double d : Ops.num(a[1]).re) e.files.remove((int) d); return r(); });
        f("mclose", (e, a, n) -> { if (a.length == 0 || a[0] instanceof Str) e.files.clear(); else for (double d : Ops.num(a[0]).re) e.files.remove((int) d); return r(n(0)); });
        f("mputl", (e, a, n) -> { if (a[1] instanceof Str f) write(e, f.s[0], text(a[0]), false); else write(e, open(e, a[1]).name, text(a[0]), true); return r(b(true)); });
        f("mfprintf", (e, a, n) -> { String t = Fmt.printf("mfprintf", s(a[1]), Arrays.copyOfRange(a, 2, a.length)); if (i(a, 0) == 6 || i(a, 0) == 0) e.out.print(t); else write(e, open(e, a[0]).name, t, true); return r(); });
        f("mgetl", (e, a, n) -> {
            int k = a.length > 1 ? i(a, 1) : -1; String[] l; int from = 0; Open o = null; if (a[0] instanceof Str f) l = lines(read(e, f.s[0])); else { o = open(e, a[0]); if (o.lines == null) o.lines = lines(read(e, o.name)); l = o.lines; from = o.at; } int to = k < 0 ? l.length : Math.min(l.length, from + k); if (o != null) o.at = to; return r(from >= to ? Num.EMPTY() : Str.col(Arrays.copyOfRange(l, from, to)));
        });
        f("meof", (e, a, n) -> { Open o = open(e, a[0]); return r(n(o.lines != null && o.at >= o.lines.length ? 1 : 0)); });
        f("load", (e, a, n) -> {
            String f = s(a[0]); java.util.Map<String, Val> m = Store.read(read(e, f), f); if (a.length > 1) { for (int i = 1; i < a.length; i++) for (String s : ((Str) a[i]).s) { if (!m.containsKey(s)) throw err("load: the file has no variable '" + s + "'"); e.store(s, m.get(s)); } } else for (var q : m.entrySet()) e.store(q.getKey(), q.getValue()); return r();
        });
        f("save", (e, a, n) -> { java.util.LinkedHashMap<String, Val> m = new java.util.LinkedHashMap<>(); if (a.length < 2) { for (var q : e.frame.vars.entrySet()) if (!Engine.BASE.contains(q.getKey()) && !(q.getValue() instanceof Fn)) m.put(q.getKey(), q.getValue()); } else for (int i = 1; i < a.length; i++) for (String s : ((Str) a[i]).s) if (!s.equals("-append")) { Val v = e.look(s); if (v == null) throw new SciError("save: Undefined variable: " + s, 4); m.put(s, v); } write(e, s(a[0]), Store.text(m), false); return r(); });
        f("exec", (e, a, n) -> {
            boolean c = false; for (int i = 1; i < a.length; i++) if (is(a, i, "errcatch")) c = true; String t = a[0] instanceof Str f ? read(e, f.s[0]) : null; if (t == null) throw err("exec: give the name of a file"); Frame f = e.frame; int d = e.depth;
            try { try { e.execHere(t); } catch (Engine.Return x) { } return r(n(0)); } catch (SciError x) { if (!c) throw x; e.frame = f; e.depth = d; e.lastError = x.getMessage(); e.lastErrorNumber = x.number; return r(n(x.number)); }
        });
        f("isfile", (e, a, n) -> r(b(Files.isRegularFile(path(e, s(a[0])))))); f("isdir", (e, a, n) -> r(b(Files.isDirectory(path(e, s(a[0])))))); also("isdir", "isfolder");
        f("mkdir", (e, a, n) -> { Path p = path(e, a.length > 1 ? s(a[0]) + "/" + s(a[1]) : s(a[0])); try { Files.createDirectories(p); } catch (IOException x) { return r(n(0), new Str("the folder cannot be made")); } return r(n(1), new Str("")); }); also("mkdir", "createdir");
        f("mdelete", (e, a, n) -> { for (String q : ((Str) a[0]).s) try { if (q.contains("*")) { Path p = path(e, q); try (var s = Files.newDirectoryStream(p.getParent(), p.getFileName().toString())) { for (Path x : s) Files.deleteIfExists(x); } } else Files.deleteIfExists(path(e, q)); } catch (IOException x) { } return r(); }); also("mdelete", "deletefile");
        f("rmdir", (e, a, n) -> { try { Path p = path(e, s(a[0])); if (p.startsWith(e.temp())) try (var s = Files.walk(p)) { for (Path x : s.sorted(java.util.Comparator.reverseOrder()).toList()) Files.deleteIfExists(x); } } catch (IOException x) { } return r(n(1), new Str("")); });
        f("pwd", (e, a, n) -> r(new Str(e.folder != null ? e.folder.toString() : System.getProperty("user.dir")))); f("chdir", (e, a, n) -> { e.folder = path(e, s(a[0])); return r(b(true)); }); also("chdir", "cd");
        v("getos", a -> new Str(System.getProperty("os.name").startsWith("Win") ? "Windows" : "Linux")); v("getscilabmode", a -> new Str("STD")); v("getversion", a -> new Str("scilab-6.1.1")); v("getenv", a -> { String x = System.getenv(s(a[0])); return new Str(x == null ? (a.length > 1 ? s(a[1]) : "") : x); });
        v("with_module", a -> b(false)); v("winsid", a -> Num.EMPTY());

        // ---- time and dates
        v("timer", a -> n((System.nanoTime() - START) / 1e9)); v("toc", a -> n((System.nanoTime() - START) / 1e9));
        v("getdate", a -> { if (a.length > 0 && a[0] instanceof Str) return n(System.currentTimeMillis() / 1000); LocalDateTime t = a.length > 0 ? LocalDateTime.ofEpochSecond((long) d(a, 0), 0, java.time.ZoneOffset.UTC) : LocalDateTime.now(); return Num.row(t.getYear(), t.getMonthValue(), t.get(java.time.temporal.IsoFields.WEEK_OF_WEEK_BASED_YEAR), t.getDayOfYear(), t.getDayOfWeek().getValue() % 7 + 1, t.getDayOfMonth(), t.getHour(), t.getMinute(), t.getSecond(), t.getNano() / 1000000); });
        v("clock", a -> { LocalDateTime t = LocalDateTime.now(); return Num.row(t.getYear(), t.getMonthValue(), t.getDayOfMonth(), t.getHour(), t.getMinute(), t.getSecond()); }); v("now", a -> { LocalDateTime t = LocalDateTime.now(); return n(datenum(new double[]{t.getYear(), t.getMonthValue(), t.getDayOfMonth(), t.getHour(), t.getMinute(), t.getSecond()})); });
        v("date", a -> new Str(java.time.format.DateTimeFormatter.ofPattern("dd-MMM-yyyy", java.util.Locale.ENGLISH).format(LocalDate.now())));
        v("datenum", a -> { if (a.length == 1) { Num x = Ops.num(a[0]); Num z = new Num(x.r, 1); for (int i = 0; i < x.r; i++) { double[] v = new double[x.c]; for (int j = 0; j < x.c; j++) v[j] = x.re[i + j * x.r]; z.re[i] = datenum(v); } return z; } return BStat.over(a, 0, a.length, 1, v -> new double[]{datenum(v)})[0]; });
        f("datevec", (e, a, n) -> { double[] x = Ops.num(a[0]).re; Num z = new Num(x.length, 6); for (int i = 0; i < x.length; i++) { double w = Math.floor(x[i]), s = (x[i] - w) * 86400; if (Math.abs(s - Math.rint(s)) < 1e-4) s = Math.rint(s); LocalDate t = ZERO.plusDays((long) w - 1); double[] v = {t.getYear(), t.getMonthValue(), t.getDayOfMonth(), Math.floor(s / 3600), Math.floor(s % 3600 / 60), s % 60}; for (int j = 0; j < 6; j++) z.re[i + j * x.length] = v[j]; } if (n < 2) return r(z); Val[] o = new Val[Math.min(n, 6)]; for (int j = 0; j < o.length; j++) o[j] = BLin.cols(z, j, j + 1); return o; });
        f("weekday", (e, a, n) -> { Num z = Fun.map(Ops.num(a[0]), d -> Math.floorMod((long) Math.floor(d) - 1, 7L) + 0.0); Num w = Fun.map(z, d -> (d + 6) % 7 + 1); Str s = new Str(z.r, z.c); String[] q = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"}; for (int i = 0; i < s.s.length; i++) s.s[i] = q[(int) w.re[i] - 1]; return r(w, s); });
        v("calendar", a -> { LocalDate t = a.length < 2 ? LocalDate.now().withDayOfMonth(1) : LocalDate.of(i(a, 0), i(a, 1), 1); Num m = new Num(6, 7); int p = t.getDayOfWeek().getValue() - 1; for (int d = 1; d <= t.lengthOfMonth(); d++) { int q = p + d - 1; m.re[q / 7 + (q % 7) * 6] = d; } return Lst.list(new Str(java.time.format.DateTimeFormatter.ofPattern("MMM yyyy", java.util.Locale.ENGLISH).format(t)), new Str("   M     Tu     W     Th    F     Sat     Sun"), m); });
        v("isleapyear", a -> { Num x = Ops.num(a[0]); Bool z = new Bool(x.r, x.c); for (int i = 0; i < z.b.length; i++) z.b[i] = java.time.Year.isLeap((long) x.re[i]); return z; }); also("isleapyear", "leapyear");
        v("eomday", a -> BStat.over(a, 0, 2, 1, v -> new double[]{LocalDate.of((int) v[0], (int) v[1], 1).lengthOfMonth()})[0]);

        f("getconfig", (e, a, n) -> { String o = System.getProperty("os.name").toLowerCase(); return r(new Str(o.contains("win") ? "windows" : o.contains("mac") ? "macosx" : "linux")); }); f("host", (e, a, n) -> { throw new SciError("commands of the operating system are not run from here"); }); f("fullfile", (e, a, n) -> { StringBuilder b = new StringBuilder(); for (int i = 0; i < a.length; i++) b.append(i > 0 ? "/" : "").append(s(a[i])); return r(new Str(b.toString())); });
        f("sci_unzip", (e, a, n) -> { unzip(path(e, s(a[0]), false), path(e, s(a[1]), true)); return r(new Str(""), n(0), new Str("")); }); f("sci_zip", (e, a, n) -> { Path p = path(e, s(a[0]), false); try (java.util.zip.ZipOutputStream z = new java.util.zip.ZipOutputStream(Files.newOutputStream(path(e, s(a[1]), true)))) { z.putNextEntry(new java.util.zip.ZipEntry(p.getFileName().toString())); Files.copy(p, z); z.closeEntry(); } catch (IOException x) { throw new SciError("could not make the zip file: " + x.getMessage()); } return r(); });
        f("internet2sci", (e, a, n) -> { String u = s(a[0]); Path to = path(e, s(a[1]), true); try { if (to.getParent() != null) Files.createDirectories(to.getParent()); if (u.startsWith("file:")) Files.copy(path(e, u.substring(5), false), to, java.nio.file.StandardCopyOption.REPLACE_EXISTING); else { java.net.http.HttpClient c = java.net.http.HttpClient.newBuilder().followRedirects(java.net.http.HttpClient.Redirect.NORMAL).build(); java.net.http.HttpResponse<Path> q = c.send(java.net.http.HttpRequest.newBuilder(java.net.URI.create(u)).build(), java.net.http.HttpResponse.BodyHandlers.ofFile(to)); if (q.statusCode() >= 400) throw new SciError("the address answered with code " + q.statusCode() + ": " + u); } } catch (IOException | InterruptedException x) { throw new SciError("could not download " + u + ": " + x.getMessage()); } return r(new Str(""), n(0), new Str("")); });
        for (String q : new String[]{"getconfig", "sci_unzip", "internet2sci"}) Engine.NATIVE.add(q);
        f("num2cell", (e, a, n) -> { if (a[0] instanceof Str) return r(a[0]); Num x = Ops.num(a[0]); Str z = new Str(x.r, x.c); for (int i = 0; i < x.re.length; i++) z.s[i] = "\u0001" + x.re[i]; return r(z); });
        f("xlread", (e, a, n) -> Sheets.read(e, a)); f("readxls", (e, a, n) -> r(Sheets.book(e, s(a[0])))); f("xlwrite", (e, a, n) -> Sheets.write(e, a)); f("xlinfo", (e, a, n) -> Sheets.info(e, a)); also("readxls", "readxlsx");
        v("%xls_e", a -> a[0] instanceof Str ? ((Lst) a[1]).get(s(a[0])) : ((Lst) ((Lst) a[a.length - 1]).get("sheets")).v.get(i(a, 0) - 1));
    }
    static String[] lines(String t) { if (t.isEmpty()) return new String[0]; if (t.endsWith("\n")) t = t.substring(0, t.length() - 1); String[] l = t.split("\n", -1); for (int i = 0; i < l.length; i++) if (l[i].endsWith("\r")) l[i] = l[i].substring(0, l[i].length() - 1); return l; }
    static Lst typed(int kind, Val[] a) { if (!(a[0] instanceof Str)) throw err("tlist: the first item must hold the name of the type and of the fields"); return new Lst(kind, Arrays.asList(a)); }
    static boolean exists(Engine e, String s, String w) { if (w.equals("local") || w.equals("l")) return e.local(s) != null; if (w.equals("nolocal")) { for (Frame f = e.frame.up; f != null; f = f.up) if (f.vars.containsKey(s)) return true; return e.function(s) != null; } return e.look(s) != null || e.function(s) != null; }
    private static void unzip(Path in, Path dir) {
        try {
            Files.createDirectories(dir); if (in.toString().endsWith(".gz")) { try (java.util.zip.GZIPInputStream g = new java.util.zip.GZIPInputStream(Files.newInputStream(in))) { Files.copy(g, dir.resolve(in.getFileName().toString().replaceAll("\\.gz$", "")), java.nio.file.StandardCopyOption.REPLACE_EXISTING); } return; }
            try (java.util.zip.ZipInputStream z = new java.util.zip.ZipInputStream(Files.newInputStream(in))) { for (java.util.zip.ZipEntry q; (q = z.getNextEntry()) != null; ) { Path to = dir.resolve(q.getName()).normalize(); if (!to.startsWith(dir.normalize())) throw new SciError("the zip file holds a name outside its folder: " + q.getName()); if (q.isDirectory()) Files.createDirectories(to); else { Files.createDirectories(to.getParent()); Files.copy(z, to, java.nio.file.StandardCopyOption.REPLACE_EXISTING); } } }
        } catch (IOException x) { throw new SciError("could not unzip " + in + ": " + x.getMessage()); }
    }
}
