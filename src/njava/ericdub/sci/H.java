package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A part of a drawing: a figure, a set of axes, a line, a text ... with named properties. It is changed in place. */
final class H extends Val {
    final String kind;
    H up;
    final Map<String, Val> p = new HashMap<>();
    /** The parts it holds, oldest first. */
    final List<H> kids = new ArrayList<>();
    H(String kind, H up) { this.kind = kind; this.up = up; shared = true; if (up != null) up.kids.add(this); }
    public int rows() { return 1; }
    public int cols() { return 1; }
    public int type() { return 9; }
    public String typeName() { return "handle"; }

    double num(String n, double d) { return p.get(n) instanceof Num v && v.re.length > 0 ? v.re[0] : d; }
    double[] nums(String n) { return p.get(n) instanceof Num v ? v.re : null; }
    String text(String n) { return p.get(n) instanceof Str s && s.s.length > 0 ? String.join(" ", s.s).trim() : ""; }
    boolean on(String n, boolean d) { Val v = p.get(n); return v instanceof Str s && s.s.length > 0 ? s.s[0].equalsIgnoreCase("on") : v instanceof Bool b && b.b.length > 0 ? b.b[0] : d; }
    H set(String n, Val v) { p.put(n, v.share()); return this; }
    H set(String n, double v) { return set(n, new Num(v)); }

    /** Several handles together, as a list would hold them; newest first. */
    static final class Many extends Val {
        final List<H> h; Many(List<H> h) { this.h = h; shared = true; }
        public int rows() { return h.size(); }
        public int cols() { return 1; }
        public int type() { return 9; }
        public String typeName() { return "handle"; }
    }
    Val prop(String n) {
        switch (n) {
            case "children": { ArrayList<H> l = new ArrayList<>(kids); java.util.Collections.reverse(l); return l.size() == 1 ? l.get(0) : new Many(l); }
            case "parent": return up == null ? Num.EMPTY() : up;
            case "type": return new Str(kind);
            case "x_label": case "y_label": case "z_label": case "title": { Val v = p.get(n); if (v instanceof H) return v; H h = new H("Label", null); h.up = this; p.put(n, h); return h; }
            case "x_ticks": case "y_ticks": case "z_ticks": { Val v = p.get(n); if (v != null) return v; double[] b = Scene.bounds(this); double[] t = n.startsWith("z") ? new double[]{0, 1} : Scene.nice(n.startsWith("x") ? b[0] : b[1], n.startsWith("x") ? b[2] : b[3], 8); String[] s = new String[t.length]; for (int i = 0; i < s.length; i++) s[i] = Fmt.num(t[i]); return Lst.typed(16, new String[]{"ticks", "locations", "labels"}, Num.col(t), Str.col(s)); }
            case "color_map": { Val v = p.get(n); return v == null ? Scene.colours() : v; }
            case "margins": { Val v = p.get(n); return v == null ? Num.row(0.125, 0.125, 0.125, 0.125) : v; }
            case "axes_bounds": { Val v = p.get(n); return v == null ? Num.row(0, 0, 1, 1) : v; }
            case "data_bounds": { Val v = p.get(n); if (v != null) return v; double[] b = Scene.bounds(this); return Num.of(new double[][]{{b[0], b[1]}, {b[2], b[3]}}); }
            case "figure_size": { Val v = p.get(n); return v == null ? Num.row(1000, 600) : v; }
            default: { Val v = p.get(n); return v == null ? new Num(1) : v; }
        }
    }
    @Override public String toString() { return "a " + kind.toLowerCase(); }
}
