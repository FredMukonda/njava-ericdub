package njava.ericdub.sci;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/** Paints a drawing made of handles. */
final class Scene {
    private Scene() {}
    /** Figures as charts of the platform, so that they can be shown, copied and saved like any other chart. */
    static final class Chart extends org.knowm.xchart.XYChart {
        final H fig;
        Chart(H fig, int w, int h) { super(w, h); this.fig = fig; getStyler().setLegendVisible(false); String t = title(fig); setTitle(t); }
        @Override public void paint(Graphics2D g, int w, int h) { Scene.paint(fig, g, w, h); }
        @Override public String toString() { return "Chart \"" + getTitle() + "\""; }
    }
    static String title(H f) { if (!f.text("figure_name").isEmpty()) return f.text("figure_name"); for (H a : f.kids) if (a.p.get("title") instanceof H t && !t.text("text").isEmpty()) return t.text("text"); return "Figure " + (int) f.num("figure_id", 0); }

    private static final int[] PALETTE = {0x222222, 0x0066CC, 0x2E9E4F, 0x17A2B8, 0xD62728, 0xB0479B, 0xD4A500, 0xFFFFFF, 0x003D7A, 0x1F5FA8, 0x3B7DD8, 0x87CEEB, 0x1B6E35, 0x3C8D40, 0x5FAF5F, 0x0B6E75, 0x1C8C95, 0x3FA9B5, 0x8B1A1A, 0xA83232, 0xC44E4E, 0x6A2C70, 0x86408B, 0xA35DA8, 0x7A4A1E, 0x9C6530, 0xBC8347, 0xF4A6B8, 0xF7BCCB, 0xFAD1DC, 0xFCE4EA, 0xE6B422};
    static Num colours() { Num z = new Num(PALETTE.length, 3); for (int i = 0; i < PALETTE.length; i++) { Color c = new Color(PALETTE[i]); z.set(i, 0, c.getRed() / 255.0); z.set(i, 1, c.getGreen() / 255.0); z.set(i, 2, c.getBlue() / 255.0); } return z; }
    static Color colour(H any, double k) {
        H f = any; while (f.up != null) f = f.up; int i = (int) Math.abs(k); if (k == -1) return Color.BLACK; if (k == -2) return Color.WHITE;
        if (f.p.get("color_map") instanceof Num m && m.c == 3) { if (i < 1) i = 1; if (i > m.r) i = m.r; return new Color(c01(m.get(i - 1, 0)), c01(m.get(i - 1, 1)), c01(m.get(i - 1, 2))); }
        return new Color(PALETTE[(Math.max(1, i) - 1) % PALETTE.length]);
    }
    private static float c01(double v) { return (float) Math.max(0, Math.min(1, v)); }

    /** Round positions between two values. */
    static double[] nice(double a, double b, int n) {
        if (!(b > a)) return new double[]{a}; double s = (b - a) / Math.max(1, n), p = Math.pow(10, Math.floor(Math.log10(s))); double q = s / p; s = (q <= 1 ? 1 : q <= 2 ? 2 : q <= 2.5 ? 2.5 : q <= 5 ? 5 : 10) * p; ArrayList<Double> t = new ArrayList<>(); for (double v = Math.ceil(a / s - 1e-9); v * s <= b + s * 1e-9; v++) t.add(v * s == 0 ? 0 : new java.math.BigDecimal(v * s).round(new java.math.MathContext(12)).doubleValue()); return t.stream().mapToDouble(x -> x).toArray();
    }
    /** xmin, ymin, xmax, ymax of a set of axes. */
    static double[] bounds(H a) {
        if (a.p.get("data_bounds") instanceof Num d && d.re.length >= 4) return d.r == 2 ? new double[]{d.get(0, 0), d.get(0, 1), d.get(1, 0), d.get(1, 1)} : new double[]{d.re[0], d.re[2], d.re[1], d.re[3]};
        double[] b = {Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY}; walk(a, b);
        if (b[0] > b[2]) return new double[]{0, 0, 1, 1}; if (b[0] == b[2]) { b[0] -= 0.5; b[2] += 0.5; } if (b[1] == b[3]) { double e = b[1] == 0 ? 1 : Math.abs(b[1]) * 0.1; b[1] -= e; b[3] += e; }
        if (!a.on("tight", false)) { double[] t = nice(b[1], b[3], 6); if (t.length > 1) { double s = t[1] - t[0]; b[1] = Math.floor(b[1] / s + 1e-9) * s; b[3] = Math.ceil(b[3] / s - 1e-9) * s; } }
        return b;
    }
    private static void walk(H h, double[] b) {
        double[] x = h.nums("x"), y = h.nums("y"); if (x != null && y != null && !h.kind.equals("Text") && !h.kind.equals("Legend")) { for (double v : x) if (Double.isFinite(v)) { b[0] = Math.min(b[0], v); b[2] = Math.max(b[2], v); } for (double v : y) if (Double.isFinite(v)) { b[1] = Math.min(b[1], v); b[3] = Math.max(b[3], v); } if (h.kind.equals("Bars")) b[1] = Math.min(b[1], 0); }
        for (H k : h.kids) if (!k.kind.equals("Axes")) walk(k, b);
    }

    /** False for a figure without anything to see. */
    static boolean drawn(H f) { for (H a : f.kids) if (!a.kids.isEmpty() || a.p.get("title") instanceof H t && !t.text("text").isEmpty()) return true; return false; }
    static void paint(H f, Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON); g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setColor(Color.WHITE); g.fillRect(0, 0, w, h); for (H a : f.kids) if (a.kind.equals("Axes") && (!a.kids.isEmpty() || !a.p.isEmpty())) axes(a, g, w, h, f.kids.size());
    }
    private static Font font(double size, boolean bold) { return new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, (int) Math.round(size)); }
    /** Font sizes run from 1 to 6 and are turned into points that suit the width of the axes. */
    private static double points(double s, double scale) { return Math.max(9, Math.min(20, 8 + 2 * Math.min(s, 6)) * scale); }

    private static final class Box { double x0, y0, x1, y1, low; double[] b, keep; final List<H> grid = new ArrayList<>(); double x(double v) { return x0 + (v - b[0]) / (b[2] - b[0]) * (x1 - x0); } double y(double v) { return y1 - (v - b[1]) / (b[3] - b[1]) * (y1 - y0); } }

    private static void all(H h, String kind, List<H> o) { for (H k : h.kids) { if (k.kind.equals(kind)) o.add(k); if (!k.kind.equals("Axes") && !k.kind.equals("Legend")) all(k, kind, o); } }

    private static void axes(H a, Graphics2D g0, int W, int H, int many) {
        double[] r = a.nums("axes_bounds"); if (r == null) r = new double[]{0, 0, 1, 1}; double w = r[2] * W, h = r[3] * H; if (w < 20 || h < 20) return; Graphics2D g = (Graphics2D) g0.create(); g.translate(r[0] * W, r[1] * H); if (banner(a, g, w, h)) { g.dispose(); return; } double sc = Math.max(0.7, Math.min(1, Math.min(w / 520, h / 260 + 0.25)));
        ArrayList<H> own = new ArrayList<>(), leg = new ArrayList<>(), surf = new ArrayList<>(); all(a, "Axis", own); all(a, "Legend", leg); all(a, "Surface", surf); double vis = a.kids.isEmpty() ? 0 : a.num("axesflag", 1); boolean frame = vis == 1 || vis == 5 || vis == 3;
        H tt = a.p.get("title") instanceof H t ? t : null, xl = a.p.get("x_label") instanceof H t ? t : null, yl = a.p.get("y_label") instanceof H t ? t : null; if (!surf.isEmpty()) xl = yl = null; Box b = new Box(); b.b = bounds(a); { double[] q = {0, Double.POSITIVE_INFINITY, 0, 0}; for (H k : a.kids) if (k.kind.equals("Compound") || k.kind.equals("Fill")) walk(k, q); b.low = q[1] + 1e-9 * Math.abs(q[1]); if (Double.isFinite(q[1])) for (H k : own) if (k.text("dir").equals("d")) { double[] c = k.nums("y"); if (c != null && c.length > 0 && c[0] > b.b[1] && c[0] <= b.low && c[0] < b.b[3]) b.b[1] = c[0]; } }
        g.setFont(font(points(a.num("font_size", 2), sc), false)); FontMetrics fm = g.getFontMetrics(); double left = 14, right = 16, top = 12, bottom = 12;
        double[] xt = nice(b.b[0], b.b[2], (int) Math.max(4, w / 70)), yt = nice(b.b[1], b.b[3], (int) Math.max(4, h / 42)); String[] xs = names(xt), ys = names(yt);
        if (a.p.get("x_ticks") instanceof Lst l && l.v.size() > 2) { xt = Ops.num(l.v.get(1)).re; xs = ((Str) l.v.get(2)).s; } if (a.p.get("y_ticks") instanceof Lst l && l.v.size() > 2) { yt = Ops.num(l.v.get(1)).re; ys = ((Str) l.v.get(2)).s; }
        if (frame && surf.isEmpty()) { for (String s : ys) left = Math.max(left, fm.stringWidth(s) + 16); bottom = fm.getHeight() + 12; right = Math.max(right, xs.length > 0 ? fm.stringWidth(xs[xs.length - 1]) / 2.0 + 6 : 0); }
        for (H q : own) { Font old = g.getFont(); g.setFont(font(points(q.num("fontsize", 2), sc), false)); FontMetrics m = g.getFontMetrics(); String d = q.text("dir"); String[] v = labelsOf(q); double mw = 0; for (String s : v) mw = Math.max(mw, m.stringWidth(s.trim())); if (d.equals("l")) left = Math.max(left, mw + 18); else if (d.equals("r")) right = Math.max(right, mw + 18); else { bottom = Math.max(bottom, m.getHeight() + 10); if (v.length > 0) right = Math.max(right, m.stringWidth(v[v.length - 1].trim()) / 2.0 + 6); if (v.length > 0) left = Math.max(left, m.stringWidth(v[0].trim()) / 2.0 + 4); } g.setFont(old); }
        String title = tt == null || tt.on("off", false) ? "" : tt.text("text"); Font tf = null; List<String> lines = List.of(); if (!title.isEmpty()) { tf = titleFont(title, points(tt.num("font_size", 3) + 0.5, sc), g, w - 16); lines = split(title, g.getFontMetrics(tf), w - 16, w < 300 ? 3 : 2); top = lines.size() * g.getFontMetrics(tf).getHeight() + 14; }
        if (xl != null && !xl.text("text").isEmpty()) bottom += fm.getHeight() + 2; if (yl != null && !yl.text("text").isEmpty()) left += fm.getHeight() + 2;
        boolean alone = !frame && own.isEmpty(); ArrayList<H> under = new ArrayList<>(); if (!alone) for (H q : leg) if (labels(q).length > 0) under.add(q); double lh = 0; for (H q : under) lh += wrap(q, g, sc, w - 20).size() * (fm(g, q, sc).getHeight() + 2) + 6; bottom += lh;
        b.x0 = left; b.x1 = w - right; b.y0 = top; b.y1 = h - bottom; for (H q : own) if (q.text("dir").equals("l")) b.keep = kept(q, g, b, sc); grids(a, b); if (b.x1 - b.x0 < 10 || b.y1 - b.y0 < 10) { g.dispose(); return; }
        if (!surf.isEmpty()) { surface(surf.get(0), a, g, b, sc); }
        else {
            if (frame) { g.setColor(new Color(0xE3E3E3)); g.setStroke(new BasicStroke(0.8f)); for (double v : yt) if (v >= b.b[1] && v <= b.b[3]) line(g, b.x0, b.y(v), b.x1, b.y(v)); }
            grid(g, b); java.awt.Shape clip = g.getClip(); g.clip(new Rectangle2D.Double(b.x0 - 1, b.y0 - 2, b.x1 - b.x0 + 2, b.y1 - b.y0 + 4)); bands(a, g, b); draw(a, g, b, sc, false); g.setClip(clip);
            if (frame) {
                g.setColor(new Color(0x333333)); g.setStroke(new BasicStroke(1f)); line(g, b.x0, b.y0, b.x0, b.y1); line(g, b.x0, b.y1, b.x1, b.y1); g.setFont(font(points(a.num("font_size", 2), sc), false)); double lastEnd = -1e9;
                for (int i = 0; i < xt.length; i++) if (xt[i] >= b.b[0] - 1e-9 && xt[i] <= b.b[2] + 1e-9) { double x = b.x(xt[i]); line(g, x, b.y1, x, b.y1 + 4); String s = i < xs.length ? xs[i].trim() : ""; double tw = fm.stringWidth(s); if (x - tw / 2 > lastEnd + 4) { text(g, s, x - tw / 2, b.y1 + 6 + fm.getAscent()); lastEnd = x + tw / 2; } }
                for (int i = 0; i < yt.length; i++) if (yt[i] >= b.b[1] - 1e-9 && yt[i] <= b.b[3] + 1e-9) { double y = b.y(yt[i]); line(g, b.x0 - 4, y, b.x0, y); String s = i < ys.length ? ys[i].trim() : ""; text(g, s, b.x0 - 8 - fm.stringWidth(s), y + fm.getAscent() / 2.0 - 1); }
            }
            draw(a, g, b, sc, true);
        }
        g.setColor(new Color(0x222222));
        if (!title.isEmpty()) { g.setFont(tf); FontMetrics m = g.getFontMetrics(); double y = (tt.on("middle", false) ? Math.max(4, (h - lines.size() * m.getHeight()) / 2) : 8) + m.getAscent(); for (String t : lines) { double tw = m.stringWidth(t), c = tt.on("middle", false) ? w / 2 : (b.x0 + b.x1) / 2; text(g, t, Math.max(6, Math.min(w - 8 - tw, c - tw / 2)), y); y += m.getHeight(); } }
        g.setFont(font(points(2, sc), false)); if (xl != null && !xl.text("text").isEmpty()) { String s = xl.text("text"); text(g, s, (b.x0 + b.x1 - g.getFontMetrics().stringWidth(s)) / 2, h - lh - 8); }
        if (yl != null && !yl.text("text").isEmpty()) { String s = yl.text("text"); AffineTransform t = g.getTransform(); g.rotate(-Math.PI / 2); text(g, s, -(b.y0 + b.y1 + g.getFontMetrics().stringWidth(s)) / 2, 6 + g.getFontMetrics().getAscent()); g.setTransform(t); }
        double ly = h - lh + 2; for (H q : under) { FontMetrics m = fm(g, q, sc); for (int[] o : wrap(q, g, sc, w - 20)) { double tw = -16; for (int i : o) tw += item(q, i, m); double x = Math.max(6, Math.min(w - 6 - tw, (b.x0 + b.x1 - tw) / 2)); for (int i : o) { entry(q, i, g, x, ly, sc, a); x += item(q, i, m); } ly += m.getHeight() + 2; } ly += 6; }
        if (alone) for (H q : leg) { double lw = legendWidth(q, g, sc); FontMetrics m = fm(g, q, sc); double lhh = labels(q).length * (m.getHeight() + 2) + 6, x = (w - lw) / 2, y = Math.max(top, (h - lhh) / 2); for (int i = 0; i < labels(q).length; i++) entry(q, i, g, x + 4, y + 3 + i * (m.getHeight() + 2), sc, a); }
        g.dispose();
    }
    private static String[] names(double[] t) { String[] s = new String[t.length]; for (int i = 0; i < s.length; i++) s[i] = Math.abs(t[i]) >= 1e6 || t[i] != 0 && Math.abs(t[i]) < 1e-4 ? Fmt.general(t[i], 4, false) : new java.math.BigDecimal(t[i]).round(new java.math.MathContext(8)).stripTrailingZeros().toPlainString(); return s; }
    private static void line(Graphics2D g, double a, double b, double c, double d) { g.draw(new java.awt.geom.Line2D.Double(a, b, c, d)); }
    private static void text(Graphics2D g, String s, double x, double y) { g.drawString(s, (float) x, (float) y); }

    // ---- titles, grids and bands
    /** A title in axes of its own, such as the heading of a page of charts. */
    private static boolean banner(H a, Graphics2D g, double w, double h) {
        if (!a.kids.isEmpty() || !(a.p.get("title") instanceof H t) || !t.on("middle", false) || t.text("text").isEmpty()) return false;
        String s = t.text("text"); Font f = titleFont(s, Math.min(17, Math.max(11, h * 0.5)), g, w - 16); g.setFont(f); g.setColor(new Color(0x222222)); FontMetrics m = g.getFontMetrics(); List<String> l = split(s, m, w - 16, Math.max(1, (int) (h / m.getHeight()))); double y = Math.max(0, (h - l.size() * m.getHeight()) / 2) + m.getAscent();
        for (String q : l) { text(g, q, (w - m.stringWidth(q)) / 2, y); y += m.getHeight(); } return true;
    }
    /** A title that is a little too long gets smaller letters; a longer one goes on two or three lines. */
    private static Font titleFont(String s, double size, Graphics2D g, double w) { double p = size, low = Math.max(9.5, size * 0.8); while (p > low && g.getFontMetrics(font(p, true)).stringWidth(s) > w) p -= 0.5; return font(p, true); }
    private static List<String> split(String s, FontMetrics m, double w, int most) {
        ArrayList<String> o = new ArrayList<>(); String t = s.strip();
        while (!t.isEmpty()) {
            if (m.stringWidth(t) <= w) { o.add(t); break; } boolean last = o.size() == most - 1; double room = last ? w - m.stringWidth("...") : w; int k = 1, cut = -1; while (k < t.length() && m.stringWidth(t.substring(0, k + 1)) <= room) { if (t.charAt(k) == ' ') cut = k; else if ("+*/=,".indexOf(t.charAt(k)) >= 0) cut = Math.max(cut, cut > k * 0.6 ? cut : k + 1); k++; }
            if (last) { o.add(t.substring(0, k).strip() + "..."); break; } if (k < t.length() && t.charAt(k) == ' ') cut = k; if (cut <= 0 || cut > k) cut = k; o.add(t.substring(0, cut).strip()); t = t.substring(cut).strip();
        }
        return o;
    }
    /** The labels of an axis drawn by a command. */
    private static String[] labelsOf(H q) { if (q.p.get("val") instanceof Str s) return s.s; double[] at = q.nums(q.text("dir").equals("l") || q.text("dir").equals("r") ? "y" : "x"); return at == null ? new String[0] : names(places(q, at)); }
    private static double[] places(H q, double[] at) { if (!q.text("tics").equals("r") || at.length < 3) return at; int n = Math.max(1, (int) at[2]); double[] z = new double[n + 1]; for (int i = 0; i <= n; i++) z[i] = at[0] + (at[1] - at[0]) * i / n; return z; }
    /** The marks of a vertical axis that have room for their labels: all, or every second, third ... with zero among them. */
    private static double[] kept(H q, Graphics2D g, Box b, double sc) {
        double[] at = q.nums("y"); if (at == null || at.length < 2) return at; at = places(q, at); double need = g.getFontMetrics(font(points(q.num("fontsize", 2), sc), false)).getHeight() * 1.25, gap = Math.abs(b.y(at[1]) - b.y(at[0])); if (!(gap > 0)) return at; int st = (int) Math.ceil(need / gap - 1e-9), from = 0; if (st <= 1) return at;
        for (int i = 0; i < at.length; i++) if (Math.abs(at[i]) < 1e-12) from = i % st; double[] z = new double[(at.length - 1 - from) / st + 1]; for (int i = 0; i < z.length; i++) z[i] = at[from + i * st]; return z;
    }
    private static boolean has(double[] t, double v, double span) { for (double q : t) if (Math.abs(q - v) <= 1e-7 * span) return true; return false; }
    private static void grids(H a, Box b) { ArrayList<H> l = new ArrayList<>(); all(a, "Polyline", l); for (H k : l) { double[] y = k.nums("y"); if (y == null || y.length < 2 || k.num("line_style", 1) != 2 || k.num("thickness", 1) != 1) continue; boolean flat = true; for (double v : y) flat &= v == y[0]; Color c = colour(k, k.num("foreground", 1)); if (flat && c.getRed() == c.getGreen() && c.getGreen() == c.getBlue() && c.getRed() > 120 && c.getRed() < 230) b.grid.add(k); } }
    private static void grid(Graphics2D g, Box b) { g.setColor(new Color(0xE3E3E3)); g.setStroke(new BasicStroke(0.8f)); for (H k : b.grid) { double v = k.nums("y")[0]; if (v >= b.b[1] && v <= b.b[3] && (b.keep == null || has(b.keep, v, b.b[3] - b.b[1]))) line(g, b.x0, b.y(v), b.x1, b.y(v)); } }
    private static Color tint(Color c) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), 28); }
    /** Two dashed curves of one colour, one above the other, are the limits of a band, which is shaded. */
    private static void bands(H a, Graphics2D g, Box b) {
        ArrayList<H> l = new ArrayList<>(); all(a, "Polyline", l); java.util.TreeMap<Double, List<H>> by = new java.util.TreeMap<>(); for (H k : l) if (!b.grid.contains(k) && k.num("line_style", 1) > 1 && !k.on("mark_mode", false)) by.computeIfAbsent(k.num("foreground", 1), q -> new ArrayList<>()).add(k);
        for (List<H> q : by.values()) { if (q.size() != 2) continue; double[] x = q.get(0).nums("x"), u = q.get(0).nums("y"), v = q.get(1).nums("y"); if (x == null || x.length < 3 || !java.util.Arrays.equals(x, q.get(1).nums("x"))) continue; int up = 0, dn = 0; for (int i = 0; i < x.length; i++) { if (u[i] > v[i]) up++; if (u[i] < v[i]) dn++; } if (up > 0 && dn > 0) continue;
            int n = 0; for (int i = 0; i < x.length; i++) if (Double.isFinite(u[i]) && Double.isFinite(v[i])) n++; double[] px = new double[2 * n], py = new double[2 * n]; int j = 0; for (int i = 0; i < x.length; i++) if (Double.isFinite(u[i]) && Double.isFinite(v[i])) { px[j] = x[i]; py[j] = u[i]; px[2 * n - 1 - j] = x[i]; py[2 * n - 1 - j] = v[i]; j++; }
            g.setColor(tint(colour(q.get(0), q.get(0).num("foreground", 1)))); g.fill(path(b, px, py, true)); }
    }
    private static boolean barred(H a, double c) { ArrayList<H> l = new ArrayList<>(), z = new ArrayList<>(); all(a, "Bars", l); all(a, "Polyline", z); for (H k : z) if (k.up != null && !k.up.kind.equals("Legend") && k.num("foreground", 1) == c) return false; for (H k : l) if (k.num("foreground", 1) == c) return true; return false; }

    // ---- legends
    static String[] labels(H q) { return ((Str) q.p.get("text")).s; }
    private static FontMetrics fm(Graphics2D g, H q, double sc) { return g.getFontMetrics(font(points(Math.min(3, q.num("font_size", 2)), sc), false)); }
    private static double item(H q, int i, FontMetrics m) { return 34 + 6 + m.stringWidth(labels(q)[i]) + 16; }
    private static double legendWidth(H q, Graphics2D g, double sc) { double w = 0; FontMetrics m = fm(g, q, sc); for (int i = 0; i < labels(q).length; i++) w = Math.max(w, item(q, i, m) - 8); return w; }
    private static ArrayList<int[]> wrap(H q, Graphics2D g, double sc, double w) { ArrayList<int[]> o = new ArrayList<>(); FontMetrics m = fm(g, q, sc); ArrayList<Integer> r = new ArrayList<>(); double x = 0; for (int i = 0; i < labels(q).length; i++) { double t = item(q, i, m); if (x + t > w && !r.isEmpty()) { o.add(r.stream().mapToInt(v -> v).toArray()); r.clear(); x = 0; } r.add(i); x += t; } if (!r.isEmpty()) o.add(r.stream().mapToInt(v -> v).toArray()); return o; }
    private static void entry(H q, int i, Graphics2D g, double x, double y, double sc, H a) {
        FontMetrics m = fm(g, q, sc); int n = labels(q).length; H k = 2 * i < q.kids.size() ? q.kids.get(2 * i) : null; double c = k == null ? 1 : k.num("foreground", 1), my = y + m.getHeight() / 2.0; g.setColor(colour(q, Math.abs(c)));
        if (c < 1 || k != null && k.on("mark_mode", false)) mark(g, (int) (k == null ? 0 : k.num("mark_style", -c)), x + 17, my, 4); else if (barred(a, c)) g.fill(new Rectangle2D.Double(x + 12, my - 5, 12, 10)); else { if (labels(q)[i].toLowerCase().contains("band")) { Color z = g.getColor(); g.setColor(tint(z)); g.fill(new Rectangle2D.Double(x, my - 5, 34, 10)); g.setColor(z); } g.setStroke(stroke(k)); line(g, x, my, x + 34, my); } g.setColor(new Color(0x222222)); g.setFont(m.getFont()); text(g, labels(q)[i], x + 40, y + m.getAscent());
    }
    static BasicStroke stroke(H k) {
        float w = (float) Math.max(1, k == null ? 1.4 : 0.6 + 0.8 * k.num("thickness", 1)); int s = k == null ? 1 : (int) k.num("line_style", 1); float[] d = switch (s) { case 2 -> new float[]{8, 5}; case 3 -> new float[]{5, 4}; case 4 -> new float[]{9, 4, 2, 4}; case 5 -> new float[]{6, 3, 2, 3, 2, 3}; case 6 -> new float[]{4, 3, 1.5f, 3}; case 7 -> new float[]{1.5f, 3}; case 8 -> new float[]{1.5f, 5}; case 9 -> new float[]{2, 2}; default -> null; };
        return d == null ? new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND) : new BasicStroke(w, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10, d, 0);
    }
    private static void mark(Graphics2D g, int s, double x, double y, double r) {
        g.setStroke(new BasicStroke(1.5f)); Path2D p = new Path2D.Double();
        switch (s) { case 1: line(g, x - r, y, x + r, y); line(g, x, y - r, x, y + r); return; case 2: line(g, x - r, y - r, x + r, y + r); line(g, x - r, y + r, x + r, y - r); return; case 4: case 5: p.moveTo(x, y - r); p.lineTo(x + r, y); p.lineTo(x, y + r); p.lineTo(x - r, y); p.closePath(); if (s == 4) g.fill(p); else g.draw(p); return; case 6: p.moveTo(x, y - r - 1); p.lineTo(x + r + 1, y + r); p.lineTo(x - r - 1, y + r); p.closePath(); g.fill(p); return; case 7: p.moveTo(x, y + r + 1); p.lineTo(x + r + 1, y - r); p.lineTo(x - r - 1, y - r); p.closePath(); g.fill(p); return; case 9: g.draw(new java.awt.geom.Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r)); return; case 10: line(g, x - r, y, x + r, y); line(g, x, y - r, x, y + r); line(g, x - r, y - r, x + r, y + r); line(g, x - r, y + r, x + r, y - r); return; case 11: g.draw(new Rectangle2D.Double(x - r, y - r, 2 * r, 2 * r)); return; default: double q = s == 0 ? 1.5 : r; g.fill(new java.awt.geom.Ellipse2D.Double(x - q, y - q, 2 * q, 2 * q)); }
    }

    // ---- what the axes hold
    private static void draw(H h, Graphics2D g, Box b, double sc, boolean axis) {
        for (H k : h.kids) {
            if (!k.on("visible", true)) continue; double[] x = k.nums("x"), y = k.nums("y"); if (!axis) g.setColor(colour(k, k.num("foreground", 1)));
            switch (k.kind) {
                case "Compound": draw(k, g, b, sc, axis); break;
                case "Polyline": if (!axis && x != null && !b.grid.contains(k)) line(k, g, b, x, y); break;
                case "Bars": if (!axis && x != null) { double u = (b.x1 - b.x0) / Math.max(1, x.length) * 0.6; float w = (float) Math.max(1.2, Math.min(24, Math.min(u, k.num("thickness", 1) * 5))); g.setStroke(new BasicStroke(w, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER)); double base = b.y(Math.max(b.b[1], Math.min(b.b[3], 0))); for (int i = 0; i < x.length; i++) if (!Double.isNaN(y[i]) && y[i] != 0) line(g, b.x(x[i]), base, b.x(x[i]), b.y(y[i])); } break;
                case "Fill": if (!axis) { Path2D p = path(b, x, y, true); g.setColor(colour(k, k.num("background", 1))); g.fill(p); } break;
                case "Rect": if (!axis) { double p = b.x(x[0]), q = b.y(y[0]), w = b.x(x[1]) - p, v = b.y(y[1]) - q; Rectangle2D s = new Rectangle2D.Double(Math.min(p, p + w), Math.min(q, q + v), Math.abs(w), Math.abs(v)); double c = k.num("background", 1); g.setColor(colour(k, c)); g.fill(s); } break;
                case "Segs": if (!axis) { g.setStroke(stroke(k)); for (int i = 0; i + 1 < x.length; i += 2) line(g, b.x(x[i]), b.y(y[i]), b.x(x[i + 1]), b.y(y[i + 1])); } break;
                case "ErrorBars": if (!axis) { g.setStroke(new BasicStroke(1f)); double[] lo = k.nums("lo"), hi = k.nums("hi"); for (int i = 0; i < x.length; i++) { double p = b.x(x[i]), u = b.y(y[i] - lo[i]), v = b.y(y[i] + hi[i]); line(g, p, u, p, v); line(g, p - 3, u, p + 3, u); line(g, p - 3, v, p + 3, v); } } break;
                case "Text": if (axis) { g.setColor(colour(k, k.num("font_color", 1))); g.setFont(font(points(k.num("font_size", 1), sc), false)); String[] s = ((Str) k.p.get("text")).s; for (int i = 0; i < s.length; i++) text(g, s[i], b.x(x[0]), b.y(y[0]) - 2 - (s.length - 1 - i) * g.getFontMetrics().getHeight()); } break;
                case "Axis": if (axis) axis(k, g, b, sc); break;
                default:
            }
        }
    }
    private static Path2D path(Box b, double[] x, double[] y, boolean close) { Path2D p = new Path2D.Double(); boolean in = false; for (int i = 0; i < Math.min(x.length, y.length); i++) { if (!Double.isFinite(x[i]) || !Double.isFinite(y[i])) { in = false; continue; } if (in) p.lineTo(b.x(x[i]), b.y(y[i])); else p.moveTo(b.x(x[i]), b.y(y[i])); in = true; } if (close && x.length > 0) p.closePath(); return p; }
    private static void line(H k, Graphics2D g, Box b, double[] x, double[] y) {
        if (k.on("mark_mode", false)) { double r = 2.5 + k.num("mark_size", 1) * 0.7; for (int i = 0; i < Math.min(x.length, y.length); i++) if (Double.isFinite(y[i]) && Double.isFinite(x[i])) mark(g, (int) k.num("mark_style", 0), b.x(x[i]), b.y(y[i]), r); if (!k.on("line_mode", false)) return; }
        g.setStroke(stroke(k)); g.draw(path(b, x, y, k.on("closed", false)));
    }
    private static void axis(H k, Graphics2D g, Box b, double sc) {
        String d = k.text("dir"), t = k.text("tics"); boolean hor = d.equals("d") || d.equals("u"); double[] at = k.nums(hor ? "x" : "y"), on = k.nums(hor ? "y" : "x"); if (at == null || at.length == 0) return; double c = on == null || on.length == 0 ? (hor ? b.b[1] : b.b[0]) : on[0]; int sub = (int) k.num("sub_tics", 0);
        at = places(k, at);
        String[] v = k.p.get("val") instanceof Str s ? s.s : names(at); g.setColor(colour(k, Math.max(1, k.num("ticscolor", 1)))); g.setStroke(new BasicStroke(1f)); g.setFont(font(points(k.num("fontsize", 2), sc), false)); FontMetrics m = g.getFontMetrics(); Color tc = k.num("labels_font_color", k.num("textcolor", 1)) == -1 ? Color.BLACK : colour(k, Math.max(1, k.num("labels_font_color", k.num("textcolor", 1))));
        double p = hor ? b.y(Math.max(b.b[1], Math.min(b.b[3], c))) : b.x(c); Color line = colour(k, Math.max(1, k.num("ticscolor", 1))); if (hor) line(g, b.x(at[0]), p, b.x(at[at.length - 1]), p); else line(g, p, b.y(at[0]), p, b.y(at[at.length - 1]));
        if (!hor) { line(g, p, b.y0, p, b.y1); double[] keep = kept(k, g, b, sc); for (int i = 0; i < at.length; i++) { if (at[i] < b.b[1] - 1e-9 * Math.abs(at[i]) - 1e-9 || at[i] > b.b[3] + 1e-9 * Math.abs(b.b[3]) + 1e-9 || !has(keep, at[i], b.b[3] - b.b[1])) continue; String s = i < v.length ? v[i].trim() : ""; double y = b.y(at[i]); boolean lf = d.equals("l"); g.setColor(line); line(g, p, y, lf ? p - 4 : p + 4, y); g.setColor(tc); text(g, s, lf ? p - 8 - m.stringWidth(s) : p + 8, y + m.getAscent() / 2.0 - 1); } return; }
        boolean up = d.equals("u"), low = up || c <= b.low; double q0 = low ? p : b.y1; if (!low) { g.setColor(line); line(g, b.x0, b.y1, b.x1, b.y1); } // the labels of an axis at zero stand below the chart
        ArrayList<Integer> t1 = new ArrayList<>(); double wide = 0; for (int i = 0; i < at.length; i++) if (at[i] >= b.b[0] - 1e-9 * Math.abs(at[i]) - 1e-9 && i < v.length && !v[i].isBlank()) { t1.add(i); wide = Math.max(wide, m.stringWidth(v[i].trim())); }
        int st = 1; if (t1.size() > 1) { double gap = (b.x(at[t1.get(t1.size() - 1)]) - b.x(at[t1.get(0)])) / (t1.size() - 1); st = Math.max(1, (int) Math.ceil((wide + 8) / gap - 1e-9)); if (t1.size() > 12 && st == 1 && gap < wide + 14) st = 2; }
        for (int n = 0; n < t1.size(); n++) { int i = t1.get(n); double x = b.x(at[i]); g.setColor(line); boolean big = n % st == 0; line(g, x, q0, x, up ? q0 - (big ? 5 : 3) : q0 + (big ? 5 : 3)); if (big) { String s = v[i].trim(); double w = m.stringWidth(s); g.setColor(tc); text(g, s, x - w / 2, up ? q0 - 8 : q0 + 8 + m.getAscent()); } }
    }

    private static double step(double a, double b, int k) { return (b - a) / Math.max(1, k - 1); }
    private static void side(Graphics2D g, Color c, java.util.function.Function<double[], double[]> pr, double[][] at) { Path2D p = new Path2D.Double(); for (int i = 0; i < at.length; i++) { double[] q = pr.apply(at[i]); if (i == 0) p.moveTo(q[0], q[1]); else p.lineTo(q[0], q[1]); } p.closePath(); g.setColor(c); g.fill(p); g.setColor(new Color(40, 40, 40, 120)); g.draw(p); }

    /** A surface or a set of columns seen from above at an angle. */
    private static void surface(H s, H a, Graphics2D g, Box b, double sc) {
        double[] x = s.nums("x"), y = s.nums("y"); Num z = (Num) s.p.get("z"); int n = z.r, m = z.c; double lo = Double.POSITIVE_INFINITY, hi = Double.NEGATIVE_INFINITY; for (double v : z.re) if (Double.isFinite(v)) { lo = Math.min(lo, v); hi = Math.max(hi, v); } boolean cols = s.on("columns", false); if (cols) lo = Math.min(0, lo); if (hi == lo) hi = lo + 1; double zl = lo, zh = hi, W = b.x1 - b.x0, H = b.y1 - b.y0;
        double ca = Math.cos(Math.toRadians(-30)), sa = Math.sin(Math.toRadians(-30)), el = 0.5; double x0 = x[0], x1 = x[x.length - 1], y0 = y[0], y1 = y[y.length - 1]; if (x1 == x0) x1++; if (y1 == y0) y1++; double X0 = x0, X1 = x1, Y0 = y0, Y1 = y1;
        java.util.function.Function<double[], double[]> pr = q -> { double u = (q[0] - X0) / (X1 - X0) - 0.5, v = (q[1] - Y0) / (Y1 - Y0) - 0.5, t = (q[2] - zl) / (zh - zl) - 0.5; double p = u * ca - v * sa, d = u * sa + v * ca; return new double[]{b.x0 + W * (0.5 + p * 0.62), b.y0 + H * (0.47 - d * el * 0.68 - t * 0.44), d}; };
        g.setColor(new Color(0x999999)); g.setStroke(new BasicStroke(0.8f)); double[][] c = {{x0, y0, lo}, {x1, y0, lo}, {x1, y1, lo}, {x0, y1, lo}, {x0, y1, hi}, {x0, y0, hi}, {x1, y1, hi}}; int[][] e = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {3, 4}, {0, 5}, {5, 4}, {4, 6}, {6, 2}}; for (int[] q : e) { double[] p = pr.apply(c[q[0]]), r = pr.apply(c[q[1]]); line(g, p[0], p[1], r[0], r[1]); }
        if (cols) { double dx = (x1 - x0) / Math.max(1, m), dy = (y1 - y0) / Math.max(1, n); g.setStroke(new BasicStroke(0.7f)); double fl = Math.max(lo, Math.min(hi, 0));
            for (int i = n - 1; i >= 0; i--) for (int j = 0; j < m; j++) { double v = z.get(i, j); if (Double.isNaN(v)) continue; double xa = x0 + dx * (j + 0.25), xb = x0 + dx * (j + 0.75), ya = y0 + dy * (i + 0.25), yb = y0 + dy * (i + 0.75), u = Math.max(fl, v), d = Math.min(fl, v); Color k = shade((v - lo) / (hi - lo));
                side(g, k.darker(), pr, new double[][]{{xb, ya, d}, {xb, yb, d}, {xb, yb, u}, {xb, ya, u}}); side(g, k, pr, new double[][]{{xa, ya, d}, {xb, ya, d}, {xb, ya, u}, {xa, ya, u}}); side(g, k.brighter(), pr, new double[][]{{xa, ya, u}, {xb, ya, u}, {xb, yb, u}, {xa, yb, u}}); } }
        else { ArrayList<double[]> f = new ArrayList<>(); for (int i = 0; i + 1 < n; i++) for (int j = 0; j + 1 < m; j++) f.add(new double[]{i, j, pr.apply(new double[]{x[j], y[i], 0})[2] + pr.apply(new double[]{x[j + 1], y[i + 1], 0})[2]}); f.sort((p, q) -> Double.compare(q[2], p[2]));
            for (double[] q : f) { int i = (int) q[0], j = (int) q[1]; Path2D p = new Path2D.Double(); int[][] k = {{i, j}, {i, j + 1}, {i + 1, j + 1}, {i + 1, j}}; double v = 0; for (int t = 0; t < 4; t++) { double w = z.get(k[t][0], k[t][1]); v += w / 4; double[] r = pr.apply(new double[]{x[k[t][1]], y[k[t][0]], w}); if (t == 0) p.moveTo(r[0], r[1]); else p.lineTo(r[0], r[1]); } p.closePath(); if (Double.isNaN(v)) continue; g.setColor(shade((v - lo) / (hi - lo))); g.fill(p); g.setColor(new Color(40, 40, 40, 90)); g.setStroke(new BasicStroke(0.5f)); g.draw(p); } }
        g.setColor(new Color(0x333333)); g.setFont(font(points(1, sc), false)); FontMetrics fm = g.getFontMetrics(); for (double v : nice(lo, hi, 5)) { double[] p = pr.apply(new double[]{x0, y0, v}); String t = names(new double[]{v})[0]; text(g, t, p[0] - fm.stringWidth(t) - 6, p[1] + 4); }
        ticks(a, "x_ticks", x, g, fm, v -> pr.apply(new double[]{cols ? X0 + (v - X0 + 0.5 * step(X0, X1, m)) * (m - 1.0) / Math.max(1, m) : v, Y0, zl}), true); ticks(a, "y_ticks", y, g, fm, v -> pr.apply(new double[]{X1, cols ? Y0 + (v - Y0 + 0.5 * step(Y0, Y1, n)) * (n - 1.0) / Math.max(1, n) : v, zl}), false);
        if (a.p.get("z_label") instanceof H q && !q.text("text").isEmpty()) text(g, q.text("text"), b.x0 + 4, b.y0 + fm.getAscent());
        double[] p = pr.apply(new double[]{(x0 + x1) / 2, y0, lo}), q = pr.apply(new double[]{x1, (y0 + y1) / 2, lo}); if (a.p.get("x_label") instanceof H k) text(g, k.text("text"), p[0] - fm.stringWidth(k.text("text")) - 4, p[1] + 40); if (a.p.get("y_label") instanceof H k) text(g, k.text("text"), Math.min(q[0] + 20, b.x1 - fm.stringWidth(k.text("text"))), q[1] + 44);
    }
    private static void ticks(H a, String n, double[] v, Graphics2D g, FontMetrics fm, java.util.function.DoubleFunction<double[]> at, boolean left) { double[] t = v; String[] s = names(v); if (a.p.get(n) instanceof Lst l && l.v.size() > 2) { t = Ops.num(l.v.get(1)).re; s = ((Str) l.v.get(2)).s; } int st = Math.max(1, (int) Math.ceil(t.length / 8.0)); for (int i = 0; i < t.length && i < s.length; i += st) { double[] p = at.apply(t[i]); text(g, s[i], left ? p[0] - fm.stringWidth(s[i]) : p[0] + 5, p[1] + fm.getAscent() + 3); } }
    private static Color shade(double t) { t = Double.isNaN(t) ? 0 : Math.max(0, Math.min(1, t)); int[] a = {0x0B3C6F, 0x2F7FBF, 0x9CD3E8, 0xF6E3A1, 0xD9713C}; double p = t * (a.length - 1); int i = (int) Math.min(a.length - 2, Math.floor(p)); double f = p - i; Color x = new Color(a[i]), y = new Color(a[i + 1]); return new Color((int) (x.getRed() + f * (y.getRed() - x.getRed())), (int) (x.getGreen() + f * (y.getGreen() - x.getGreen())), (int) (x.getBlue() + f * (y.getBlue() - x.getBlue()))); }
}
