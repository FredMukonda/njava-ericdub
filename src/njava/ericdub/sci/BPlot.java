package njava.ericdub.sci;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/** Drawing: the commands build a tree of handles, which Scene paints. */
final class BPlot extends B {
    private BPlot() {}

    /** The figures of one engine. */
    static final class Pen {
        final TreeMap<Integer, H> figs = new TreeMap<>(); H fig, ax, last; final java.util.LinkedHashSet<H> touched = new java.util.LinkedHashSet<>();
        H fig() { if (fig == null) open(figs.isEmpty() ? 0 : figs.lastKey() + 1); return fig; }
        H ax() { H f = fig(); if (ax == null || ax.up != f) { ax = null; for (H k : f.kids) ax = k; if (ax == null) ax = new H("Axes", f); } return ax; }
        void open(int id) { fig = figs.get(id); if (fig == null) { H was = figs.isEmpty() ? null : figs.lastEntry().getValue(); fig = new H("Figure", null).set("figure_id", id); if (was != null && was.p.get("color_map") instanceof Num m) fig.set("color_map", m); /* colours made with addcolor stay valid */ figs.put(id, fig); } ax = null; touched.add(fig); }
        H area(double[] w) { H f = fig(); if (w == null) { ax = new H("Axes", f); return ax; } for (H k : f.kids) { double[] b = k.nums("axes_bounds"); if (b != null && java.util.Arrays.equals(b, w)) return ax = k; } f.kids.removeIf(k -> k.kids.isEmpty() && k.p.get("title") == null); ax = new H("Axes", f); ax.set("axes_bounds", Num.row(w)); return ax; }
        H add(String kind, H up) { touched.add(fig()); return last = new H(kind, up); }
    }
    /** Commands that read arguments by their names. */
    static final java.util.Set<String> NAMED = new java.util.HashSet<>();
    private static void g(String n, Fn.Body b) { NAMED.add(n); f(n, b); }
    private static Map<String, Val> opt(Engine e, Val[] a, int from, String... names) { Map<String, Val> o = new HashMap<>(); for (int i = from; i < a.length && i - from < names.length; i++) o.put(names[i - from], a[i]); if (e.given != null) o.putAll(e.given); e.given = null; return o; }

    private static double[] v(Val x) { return Ops.num(x).re; }
    private static void rect(H ax, double[] r, boolean fix) { Num d = Num.of(new double[][]{{r[0], r[1]}, {r[2], r[3]}}); if (fix || !ax.p.containsKey("data_bounds")) { ax.set("data_bounds", d); return; } Num o = (Num) ax.p.get("data_bounds"); ax.set("data_bounds", Num.of(new double[][]{{Math.min(o.get(0, 0), r[0]), Math.min(o.get(0, 1), r[1])}, {Math.max(o.get(1, 0), r[2]), Math.max(o.get(1, 1), r[3])}})); }
    private static H poly(H up, double[] x, double[] y, double style) { H p = new H("Polyline", up).set("x", Num.col(x)).set("y", Num.col(y)).set("thickness", 1).set("line_style", 1); style(p, style); return p; }
    private static void style(H p, double s) { if (s <= 0) { p.set("mark_mode", new Str("on")).set("mark_style", -s).set("line_mode", new Str("off")).set("foreground", 1); } else p.set("foreground", s); }

    /** plot2d and plot2d3: curves, one for each column of y. */
    private static Val[] curves(Engine e, Val[] a, boolean bars) {
        Pen q = e.pen; int k = a.length; if (k > 0 && a[0] instanceof Str) { Val[] b = new Val[k - 1]; System.arraycopy(a, 1, b, 0, k - 1); a = b; k--; } boolean one = k == 1; Num x = Ops.num(a[0]), y = one ? x : Ops.num(a[1]); Map<String, Val> o = one ? opt(e, a, 1) : opt(e, a, 2, "style", "strf", "leg", "rect", "nax");
        if (y.r == 1) { y = Num.col(y.re); } if (one) x = Num.col(java.util.stream.IntStream.rangeClosed(1, y.r).asDoubleStream().toArray()); else if (x.r == 1) x = Num.col(x.re); H ax = q.ax(); boolean first = ax.kids.isEmpty(); double af = o.get("axesflag") instanceof Val w && w.size() > 0 ? v(w)[0] : -1; double ff = o.get("frameflag") instanceof Val w && w.size() > 0 ? v(w)[0] : -1;
        if (o.get("strf") instanceof Str s && s.s[0].length() == 3) { af = s.s[0].charAt(2) - '0'; if (af > 1 && af < 5) af = 2; ff = s.s[0].charAt(1) - '0'; } if (af >= 0) ax.set("axesflag", af); else if (first) ax.set("axesflag", 1);
        if (first && ff != 0) ax.p.remove("data_bounds"); // a frame given before anything is drawn yields to the first curves, as in Scilab
        H c = q.add("Compound", ax); double[] st = o.get("style") instanceof Val w && w.size() > 0 ? v(w) : null; double[] r = o.get("rect") instanceof Val w && w.size() >= 4 ? v(w) : null;
        for (int j = 0; j < y.c; j++) { double[] xj = java.util.Arrays.copyOfRange(x.re, x.c > 1 ? j * x.r : 0, (x.c > 1 ? j * x.r : 0) + x.r), yj = java.util.Arrays.copyOfRange(y.re, j * y.r, (j + 1) * y.r); H p; if (bars) { p = new H("Bars", c).set("x", Num.col(xj)).set("y", Num.col(yj)); p.set("foreground", Math.max(1, st == null ? j + 1 : st[Math.min(j, st.length - 1)])); } else p = poly(c, xj, yj, st == null ? j + 1 : st[Math.min(j, st.length - 1)]); }
        boolean[] twin = new boolean[y.c]; if (st != null && o.get("leg") instanceof Str) for (int j = 0; j < y.c; j++) for (int i = 0; i < y.c; i++) if (i != j && st[Math.min(i, st.length - 1)] > 0 && st[Math.min(i, st.length - 1)] == st[Math.min(j, st.length - 1)]) twin[j] = true;
        for (int j = 0; j < y.c; j++) if (twin[j]) c.kids.get(j).set("line_style", 2); // two curves of one colour are the limits of a band
        if (r != null) rect(ax, r, first || ff == 1 || ff == 3 || ff == 5 || ff == 7); else if (ax.p.containsKey("data_bounds") && ff != 0 && y.re.length > 0) { H t = new H("Axes", null); t.kids.addAll(c.kids); t.set("tight", new Str("on")); rect(ax, Scene.bounds(t), false); }
        if (o.get("leg") instanceof Str s && !s.s[0].isEmpty()) { String[] t = s.s[0].split("@"); double[] z = new double[t.length]; for (int i = 0; i < t.length; i++) z[i] = st == null ? i + 1 : st[Math.min(i, st.length - 1)]; H l = legend(q, t, Num.row(z), 6, 1, ax); for (int i = 0; i < t.length && i < twin.length; i++) if (twin[i]) l.kids.get(2 * i).set("line_style", 2); q.last = c; }
        return r();
    }
    private static H legend(Pen q, String[] t, Num st, double opt, double size, H ax) {
        H l = q.add("Legend", ax).set("text", Str.col(t)).set("opt", opt).set("font_size", size + 1); int n = t.length; if (st.r != 2 || st.c == 1 && n == 2) st = Num.row(st.re);
        for (int i = 0; i < n; i++) { int j = Math.min(i, st.c - 1); H p = poly(l, new double[]{0}, new double[]{0}, st.get(0, j)); p.p.remove("x"); if (st.r == 2 && st.get(1, j) > 0) p.set("line_style", st.get(1, j)); new H("Label", l); } return l;
    }
    private static double place(Val v) { if (v instanceof Str s) return switch (s.s[0]) { case "ur", "in_upper_right" -> 1; case "ul", "in_upper_left" -> 2; case "ll", "in_lower_left" -> 3; case "lr", "in_lower_right" -> 4; case "below", "lower_caption" -> 6; default -> s.s[0].startsWith("out") ? 7 : 1; }; double[] d = v(v); return d.length == 0 || d.length > 1 ? 1 : d[0] == 5 ? 1 : d[0]; }
    private static H label(H ax, String n) { return (H) ax.prop(n); }
    private static final String SPEC = "kbgcrmyw";
    /** plot(x, y, "r--", ...): several curves with colours and marks given as letters. */
    private static void plot(Engine e, Val[] a) {
        Pen q = e.pen; H ax = q.ax(); if (ax.kids.isEmpty()) ax.set("axesflag", 1); H c = null; int i = 0, auto = 0; int[] cyc = {2, 3, 5, 4, 6, 7, 1}; for (H k : ax.kids) auto += k.kids.size();
        while (i < a.length && !(a[i] instanceof Str)) {
            Num x, y; if (i + 1 < a.length && !(a[i + 1] instanceof Str)) { x = Ops.num(a[i]); y = Ops.num(a[i + 1]); i += 2; } else { y = Ops.num(a[i++]); if (y.r == 1) y = Num.col(y.re); x = Num.col(java.util.stream.IntStream.rangeClosed(1, y.r).asDoubleStream().toArray()); } if (x.r == 1) x = Num.col(x.re); if (y.r == 1 || y.r != x.r && y.c == x.r) y = turn(y); String s = i < a.length && a[i] instanceof Str t && t.s[0].length() <= 4 && t.s[0].matches("[kbgcrmyw+o*.xsd^v><p:-]*") ? t.s[0] : null; if (s != null) i++; if (c == null) c = q.add("Compound", ax);
            for (int j = 0; j < y.c; j++) { double[] yj = java.util.Arrays.copyOfRange(y.re, j * y.r, (j + 1) * y.r), xj = x.c > 1 ? java.util.Arrays.copyOfRange(x.re, j * x.r, (j + 1) * x.r) : x.re; int col = cyc[auto++ % 7]; H p = poly(c, xj, yj, col); if (s != null) { String m = s; for (int z = 0; z < SPEC.length(); z++) if (s.indexOf(SPEC.charAt(z)) >= 0) { p.set("foreground", z + 1); m = m.replace("" + SPEC.charAt(z), ""); } boolean ln = true; if (m.contains("--")) { p.set("line_style", 2); m = m.replace("--", ""); } else if (m.contains("-.")) { p.set("line_style", 4); m = m.replace("-.", ""); } else if (m.contains(":")) { p.set("line_style", 7); m = m.replace(":", ""); } else if (m.contains("-")) m = m.replace("-", ""); else ln = m.isEmpty(); if (!m.isEmpty()) { int k = "+x*.o^vds".indexOf(m.charAt(0)); p.set("mark_mode", new Str("on")).set("mark_style", new int[]{1, 2, 10, 0, 9, 6, 7, 5, 11}[Math.max(0, k)]).set("line_mode", new Str(ln ? "on" : "off")); } } }
        }
        for (; i + 1 < a.length; i += 2) if (c != null) for (H p : c.kids) if (a[i] instanceof Str s) { if (s.s[0].equalsIgnoreCase("linewidth") || s.s[0].equalsIgnoreCase("thickness")) p.set("thickness", a[i + 1]); }
    }
    private static H fig(Engine e, Val[] a) { Pen q = e.pen; if (a.length == 0 || a[0].size() == 0) q.open(q.figs.isEmpty() ? 0 : q.figs.lastKey() + 1); else if (a[0] instanceof H h) { q.fig = h; q.ax = null; q.touched.add(h); } else q.open(i(a, 0)); return q.fig; }
    static double[] fields(Engine e, Val v) { return v(v); }

    /** The figure as a file. */
    static void save(H f, String path) {
        double[] s = f.nums("figure_size"); int w = 1200, h = 750; if (s != null && s.length > 1 && s[0] > 100) { h = (int) Math.round(w * s[1] / s[0]); h = Math.max(300, Math.min(1600, h)); }
        java.awt.image.BufferedImage m = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB); java.awt.Graphics2D g = m.createGraphics(); Scene.paint(f, g, w, h); g.dispose();
        try { java.io.File o = new java.io.File(path); if (o.getParentFile() != null) o.getParentFile().mkdirs(); javax.imageio.ImageIO.write(m, "png", o); } catch (java.io.IOException x) { throw new SciError("the picture could not be saved: " + x.getMessage()); }
    }

    static void load() {
        f("scf", (e, a, n) -> r(fig(e, a))); also("scf", "figure");
        f("gcf", (e, a, n) -> r(e.pen.fig())); f("gca", (e, a, n) -> { e.pen.touched.add(e.pen.fig()); return r(e.pen.ax()); }); f("gce", (e, a, n) -> r(e.pen.last == null ? e.pen.ax() : e.pen.last));
        f("sca", (e, a, n) -> { H h = (H) a[0]; e.pen.fig = h.up; e.pen.ax = h; return r(h); });
        f("newaxes", (e, a, n) -> r(e.pen.area(null)));
        f("clf", (e, a, n) -> { Pen q = e.pen; if (a.length > 0 && !(a[0] instanceof Str)) fig(e, a); H h = q.fig(); h.kids.clear(); q.ax = null; q.last = null; q.touched.add(h); return n > 0 ? r(h) : r(); }); also("clf", "xbasc");
        f("winsid", (e, a, n) -> r(Num.row(e.pen.figs.keySet().stream().mapToDouble(i -> i).toArray())));
        f("xdel", (e, a, n) -> { Pen q = e.pen; if (a.length == 0) { if (q.fig != null) q.figs.values().remove(q.fig); } else if (a[0] instanceof H h) q.figs.values().remove(h); else for (double d : v(a[0])) q.figs.remove((int) d); q.fig = null; q.ax = null; return r(); }); also("xdel", "close", "delete");
        for (String s : "drawlater drawnow xinit xend driver xpause xclear showpixmap replot xclick show_window".split(" ")) f(s, (e, a, n) -> r());
        g("plot2d", (e, a, n) -> curves(e, a, false)); g("plot2d1", (e, a, n) -> curves(e, a, false)); g("plot2d2", (e, a, n) -> curves(e, a, false)); g("plot2d3", (e, a, n) -> curves(e, a, true));
        f("plot", (e, a, n) -> { plot(e, a); return r(); }); f("mtlb_plot", (e, a, n) -> { H x = e.pen.ax(); x.kids.clear(); x.p.remove("data_bounds"); x.p.remove("title"); /* as in Matlab, a new plot replaces the last */ plot(e, a); return r(); });
        f("subplot", (e, a, n) -> { int m, k, p; if (a.length == 1) { int d = i(a, 0); m = d / 100; k = d / 10 % 10; p = d % 10; } else { m = i(a, 0); k = i(a, 1); p = i(a, 2); } int r = (p - 1) / k, c = (p - 1) % k; e.pen.area(new double[]{(double) c / k, (double) r / m, 1.0 / k, 1.0 / m}); e.pen.touched.add(e.pen.fig()); return r(); });
        g("xsetech", (e, a, n) -> { Map<String, Val> o = opt(e, a, 0, "wrect", "frect", "logflag", "arect"); if (o.get("wrect") instanceof Val w && w.size() >= 4) e.pen.area(v(w).clone()); H x = e.pen.ax(); if (o.get("frect") instanceof Val w && w.size() >= 4) rect(x, v(w), true); return r(); });
        g("xset", (e, a, n) -> { if (is(a, 0, "window") || is(a, 0, "wdim") && false) e.pen.open(i(a, 1)); e.given = null; return r(); });
        g("drawaxis", (e, a, n) -> { Map<String, Val> o = opt(e, a, 0); H h = e.pen.add("Axis", e.pen.ax()); for (String s : new String[]{"x", "y"}) if (o.containsKey(s)) h.set(s, Num.row(v(o.get(s)))); h.set("dir", o.getOrDefault("dir", new Str("d"))).set("tics", o.getOrDefault("tics", new Str("v"))); if (o.get("val") instanceof Str s) h.set("val", s); if (o.containsKey("sub_int")) h.set("sub_tics", o.get("sub_int")); if (o.containsKey("fontsize")) h.set("fontsize", o.get("fontsize")); if (o.containsKey("textcolor")) h.set("labels_font_color", o.get("textcolor")); return r(); });
        g("xfpoly", (e, a, n) -> { e.given = null; H h = e.pen.add("Fill", e.pen.ax()).set("x", Num.col(v(a[0]))).set("y", Num.col(v(a[1]))); double c = a.length > 2 ? Math.abs(d(a, 2)) : 1; h.set("background", c).set("foreground", c); return r(); });
        g("xpoly", (e, a, n) -> { e.given = null; H h = poly(e.pen.ax(), v(a[0]), v(a[1]), 1); if (is(a, 2, "marks")) h.set("mark_mode", new Str("on")).set("line_mode", new Str("off")); if (a.length > 3 && truth(a, 3)) h.set("closed", new Str("on")); e.pen.last = h; e.pen.touched.add(e.pen.fig()); return r(); });
        g("xrects", (e, a, n) -> { e.given = null; Num b = Ops.num(a[0]); if (b.r != 4) b = Num.col(b.re); H c = e.pen.add("Compound", e.pen.ax()); double[] f = a.length > 1 ? v(a[1]) : new double[]{1}; for (int j = 0; j < b.c; j++) { double x = b.get(0, j), y = b.get(1, j), w = b.get(2, j), h = b.get(3, j); double k = Math.abs(f[Math.min(j, f.length - 1)]); new H("Rect", c).set("x", Num.row(x, x + w)).set("y", Num.row(y, y - h)).set("background", k).set("foreground", k); } return r(); });
        f("xrect", (e, a, n) -> { double[] b = a.length == 1 ? v(a[0]) : new double[]{d(a, 0), d(a, 1), d(a, 2), d(a, 3)}; e.pen.last = poly(e.pen.ax(), new double[]{b[0], b[0] + b[2], b[0] + b[2], b[0], b[0]}, new double[]{b[1], b[1], b[1] - b[3], b[1] - b[3], b[1]}, 1); return r(); });
        g("xsegs", (e, a, n) -> { e.given = null; Num x = Ops.num(a[0]), y = Ops.num(a[1]); double c = a.length > 2 ? v(a[2])[0] : 1; e.pen.add("Segs", e.pen.ax()).set("x", Num.col(x.re)).set("y", Num.col(y.re)).set("foreground", Math.max(1, c)); return r(); });
        g("xstring", (e, a, n) -> { e.given = null; e.pen.add("Text", e.pen.ax()).set("x", Num.row(v(a[0]))).set("y", Num.row(v(a[1]))).set("text", a[2]); return r(); });
        f("xstringl", (e, a, n) -> r(Num.row(d(a, 0), d(a, 1), 0, 0)));
        f("xstringb", (e, a, n) -> { e.pen.add("Text", e.pen.ax()).set("x", Num.row(v(a[0]))).set("y", Num.row(v(a[1]))).set("text", a[2]); return r(); });
        g("title", (e, a, n) -> { e.given = null; int k = a.length > 0 && a[0] instanceof H ? 1 : 0; H l = label(k == 1 ? (H) a[0] : e.pen.ax(), "title"); l.set("text", a[k]); for (int i = k + 1; i + 1 < a.length; i += 2) if (a[i] instanceof Str s) l.set(s.s[0].equals("fontsize") ? "font_size" : s.s[0], a[i + 1]); e.pen.touched.add(e.pen.fig()); return r(); });
        for (String t : new String[]{"x", "y", "z"}) g(t + "label", (e, a, n) -> { e.given = null; int k = a.length > 0 && a[0] instanceof H ? 1 : 0; label(k == 1 ? (H) a[0] : e.pen.ax(), t + "_label").set("text", a[k]); return r(); });
        g("xtitle", (e, a, n) -> { e.given = null; H x = e.pen.ax(); String[] k = {"title", "x_label", "y_label", "z_label"}; for (int i = 0; i < Math.min(4, a.length); i++) if (a[i] instanceof Str s) label(x, k[i]).set("text", i == 0 && s.s.length > 1 ? new Str(String.join("  ", s.s)) : s); e.pen.touched.add(e.pen.fig()); return r(); });
        g("legends", (e, a, n) -> { Map<String, Val> o = opt(e, a, 2, "opt", "with_box", "font_size"); legend(e.pen, ((Str) a[0]).s, Ops.num(a[1]), o.containsKey("opt") ? place(o.get("opt")) : 1, o.containsKey("font_size") ? v(o.get("font_size"))[0] : 1, e.pen.ax()); return r(); });
        g("legends_groc", (e, a, n) -> { Map<String, Val> o = opt(e, a, 2, "opt", "font_size"); legend(e.pen, ((Str) a[0]).s, Ops.num(a[1]), o.containsKey("opt") ? place(o.get("opt")) : 1, o.containsKey("font_size") ? v(o.get("font_size"))[0] : 1, e.pen.ax()); return r(); }); Engine.NATIVE.add("legends_groc");
        g("legend", (e, a, n) -> { e.given = null; int k = a.length > 0 && a[0] instanceof H ? 1 : 0; H x = e.pen.ax(); java.util.ArrayList<String> t = new java.util.ArrayList<>(); double p = 1; for (int i = k; i < a.length; i++) if (a[i] instanceof Str s) { if (i > k && s.s.length == 1 && s.s[0].matches("in_.*|out_.*|below|lower_caption|u[rl]|l[rl]")) p = place(s); else t.addAll(java.util.List.of(s.s)); } else if (a[i] instanceof Num m && m.size() == 1) p = Math.max(1, place(m)); java.util.ArrayList<H> c = new java.util.ArrayList<>(); for (H h : x.kids) if (h.kind.equals("Compound")) c.addAll(h.kids); else if (h.kind.equals("Polyline")) c.add(h); H l = legend(e.pen, t.toArray(new String[0]), Num.row(1), p, 1, x); for (int i = 0; i < t.size() && i < c.size(); i++) { H h = l.kids.get(2 * i); h.p.clear(); h.p.putAll(c.get(i).p); h.p.remove("x"); h.p.remove("y"); } return r(l); });
        f("dragrect", (e, a, n) -> r(a[0])); f("stringbox", (e, a, n) -> r(Num.of(new double[][]{{0, 0, 0.1, 0.1}, {0, 0.05, 0.05, 0}})));
        f("color", (e, a, n) -> { if (a.length == 1) { String s = s(a[0]).toLowerCase(); int i = java.util.List.of("black", "blue", "green", "cyan", "red", "magenta", "yellow", "white").indexOf(s); if (i >= 0) return r(n(i + 1)); java.awt.Color c = switch (s) { case "grey", "gray" -> new java.awt.Color(190, 190, 190); case "lightgrey", "lightgray" -> new java.awt.Color(211, 211, 211); case "orange" -> java.awt.Color.ORANGE; case "purple" -> new java.awt.Color(0x86408B); case "brown" -> new java.awt.Color(0x7A4A1E); case "pink" -> new java.awt.Color(0xF4A6B8); default -> new java.awt.Color(0x444444); }; return r(add(e, Num.row(c.getRed() / 255.0, c.getGreen() / 255.0, c.getBlue() / 255.0))); } return r(add(e, Num.row(d(a, 0) / 255, d(a, 1) / 255, d(a, 2) / 255))); });
        f("addcolor", (e, a, n) -> r(add(e, Ops.num(a[0]))));
        f("errbar", (e, a, n) -> { e.pen.add("ErrorBars", e.pen.ax()).set("x", Num.col(v(a[0]))).set("y", Num.col(v(a[1]))).set("lo", Num.col(v(a[2]))).set("hi", Num.col(v(a[3]))); return r(); });
        f("bar", (e, a, n) -> { int k = a.length > 0 && a[0] instanceof H ? 1 : 0; double[] y = v(a[a.length > k + 1 && !(a[k + 1] instanceof Str) ? k + 1 : k]), x = a.length > k + 1 && !(a[k + 1] instanceof Str) ? v(a[k]) : java.util.stream.IntStream.rangeClosed(1, y.length).asDoubleStream().toArray(); H ax = e.pen.ax(); ax.set("axesflag", 1); H c = e.pen.add("Compound", ax); double w = x.length > 1 ? 0.8 * (x[1] - x[0]) : 0.8; for (int i = 0; i < y.length; i++) new H("Rect", c).set("x", Num.row(x[i] - w / 2, x[i] + w / 2)).set("y", Num.row(0, y[i])).set("background", 2); return r(); });
        g("histplot", (e, a, n) -> { Map<String, Val> o = opt(e, a, 2); double[] d = v(a[1]), b = v(a[0]); if (b.length == 1) { double lo = java.util.Arrays.stream(d).min().orElse(0), hi = java.util.Arrays.stream(d).max().orElse(1); int k = (int) b[0]; b = new double[k + 1]; for (int i = 0; i <= k; i++) b[i] = lo + (hi - lo) * i / k; } boolean nm = !o.containsKey("normalization") || Ops.truth(o.get("normalization")); double[] c = new double[b.length - 1]; for (double x : d) for (int i = 0; i < c.length; i++) if (x <= b[i + 1] && (x > b[i] || i == 0 && x == b[0])) { c[i]++; break; } H ax = e.pen.ax(); ax.set("axesflag", 1); H h = e.pen.add("Compound", ax); for (int i = 0; i < c.length; i++) { double z = nm ? c[i] / d.length / (b[i + 1] - b[i]) : c[i]; new H("Rect", h).set("x", Num.row(b[i], b[i + 1])).set("y", Num.row(0, z)).set("background", 12); poly(h, new double[]{b[i], b[i], b[i + 1], b[i + 1]}, new double[]{0, z, z, 0}, 1).set("thickness", 0.5); } return r(); });
        g("hist3d", (e, a, n) -> { e.given = null; Num z = Ops.num(a[0]); surf(e, seq(z.c), seq(z.r), z).set("columns", new Str("on")); return r(); });
        g("surf", (e, a, n) -> { e.given = null; if (a.length < 3 || a[1] instanceof Str) { Num z = Ops.num(a[0]); surf(e, seq(z.c), seq(z.r), z); } else surf(e, v(a[0]), v(a[1]), Ops.num(a[2])); return r(); }); also("surf", "mesh"); NAMED.add("mesh");
        g("plot3d", (e, a, n) -> { e.given = null; surf(e, v(a[1]), v(a[0]), Ops.num(a[2])); return r(); }); also("plot3d", "plot3d1"); NAMED.add("plot3d1");
        f("get", (e, a, n) -> { if (a[0] instanceof Str s) return r(switch (s.s[0]) { case "current_axes" -> e.pen.ax(); case "current_figure" -> e.pen.fig(); case "current_entity", "hdl" -> e.pen.last == null ? e.pen.ax() : e.pen.last; default -> new Str("new"); }); return r(((H) a[0]).prop(s(a[1]))); });
        f("set", (e, a, n) -> { if (a[0] instanceof Str s) { if (a[1] instanceof H h) { if (s.s[0].equals("current_axes")) { e.pen.ax = h; e.pen.fig = h.up; } else if (s.s[0].equals("current_figure")) { e.pen.fig = h; e.pen.ax = null; } } else if (s.s[0].equals("current_figure")) e.pen.open(i(a, 1)); return r(); } for (int i = 1; i + 1 < a.length; i += 2) put(a[0], s(a[i]), a[i + 1]); return r(); });
        f("titlepage", (e, a, n) -> { label(e.pen.ax(), "title").set("text", new Str(String.join("  ", ((Str) a[0]).s))).set("font_size", 4).set("middle", new Str("on")); e.pen.touched.add(e.pen.fig()); return r(); });
        for (String m : "jet hot cool ocean gray autumn spring summer winter bone copper pink hsv rainbow white".split(" ")) { f(m + "colormap", (e, a, n) -> r(map(m, i(a, 0)))); if (m.equals("ocean")) also("oceancolormap", "ocean"); }
        for (String s : "xs2png xs2pdf xs2svg xs2eps xs2ps xs2jpg xs2gif xs2emf".split(" ")) f(s, (e, a, n) -> { H h = a[0] instanceof H q ? q : e.pen.figs.get(i(a, 0)); if (h == null) throw new SciError("there is no figure with this number"); save(h, BIo.path(e, s(a[1]).replaceAll("\\.[a-zA-Z]{2,4}$", "") + ".png", true).toString()); return r(); });
    }
    private static Num turn(Num x) { Num z = new Num(x.c, x.r); for (int i = 0; i < x.r; i++) for (int j = 0; j < x.c; j++) z.set(j, i, x.get(i, j)); return z; }
    private static double[] seq(int n) { double[] v = new double[n]; for (int i = 0; i < n; i++) v[i] = i + 1; return v; }
    private static H surf(Engine e, double[] x, double[] y, Num z) { if (x.length != z.c && x.length == z.r) z = turn(z); return e.pen.add("Surface", e.pen.ax()).set("x", Num.row(x)).set("y", Num.row(y)).set("z", z); }
    private static Num add(Engine e, Num c) { H f = e.pen.fig(); Num m = (Num) f.prop("color_map"); Num z = new Num(m.r + c.r, 3); for (int j = 0; j < 3; j++) { for (int i = 0; i < m.r; i++) z.set(i, j, m.get(i, j)); for (int i = 0; i < c.r; i++) z.set(m.r + i, j, c.get(i, j)); } f.set("color_map", z); double[] o = new double[c.r]; for (int i = 0; i < c.r; i++) o[i] = m.r + i + 1; return Num.row(o); }
    /** Colour scales, from their first to their last colour. */
    private static Num map(String m, int n) {
        int[] k = switch (m) { case "gray", "bone" -> new int[]{0x000000, 0xFFFFFF}; case "hot" -> new int[]{0x2A0000, 0xE02000, 0xFFC000, 0xFFFFFF}; case "cool" -> new int[]{0x00FFFF, 0xFF00FF}; case "ocean" -> new int[]{0x001830, 0x0B4F8A, 0x4FA3D8, 0xD8F0FA}; case "autumn" -> new int[]{0xE03000, 0xFFE680}; case "spring" -> new int[]{0xC050A0, 0xF5F080}; case "summer" -> new int[]{0x008060, 0xF0F0A0}; case "winter" -> new int[]{0x0000C0, 0x60FFB0}; case "copper" -> new int[]{0x000000, 0xFFC080}; case "pink" -> new int[]{0x401020, 0xF8D0D8}; case "white" -> new int[]{0xFFFFFF, 0xFFFFFF}; default -> new int[]{0x0B3C6F, 0x2F7FBF, 0x66C2A4, 0xF6E3A1, 0xD9713C, 0x8B1A1A}; };
        Num z = new Num(n, 3); for (int i = 0; i < n; i++) { double p = n == 1 ? 0 : (double) i / (n - 1) * (k.length - 1); int q = (int) Math.min(k.length - 2, Math.floor(p)); double t = p - q; for (int j = 0; j < 3; j++) { int sh = 16 - 8 * j; z.set(i, j, (((k[q] >> sh) & 255) * (1 - t) + ((k[q + 1] >> sh) & 255) * t) / 255); } } return z;
    }
    static void put(Val h, String n, Val v) {
        if (h instanceof H.Many m) { for (H k : m.h) put(k, n, v); return; } H k = (H) h;
        if (n.equals("children") || n.equals("parent")) return; Val old = k.p.get(n);
        if ((n.equals("title") || n.endsWith("_label")) && !(v instanceof H)) { ((H) k.prop(n)).set("text", v); return; }
        k.set(n, v); H f = k; while (f.up != null) f = f.up;
    }

    /** For comparisons only: the chart commands print their name instead of drawing. */
    static void quiet() {
        for (String s : "fan_chart histo_ts plt_dfb pltbrybos pltdensbma_g pltfac_resampling pltirf1 pltirf2 pltms_prob pltms_resid pltms_yyhat pltseries0 pltvarma drawy histg mpltseries plt_crossvalid plt_garch plt_msvarirf_cb plt_rol_vargranger pltacf pltdma_expnbvar pltdma_probvar pltfac_kalm pltirf_ecm pltms_quali pltmsirf1 pltrolirf_3d pltspectral font_title legends_groc plot2d plot xtitle xset histplot bar plot3d clf subplot legends legend xpoly xstring".split(" ")) { Engine.NATIVE.add(s); NAMED.remove(s); f(s, (e, a, n) -> { e.out.println("PLOT " + s); return r(); }); }
    }
}
