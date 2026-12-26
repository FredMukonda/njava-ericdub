package njava.ericdub.sci;

import java.util.ArrayList;
import java.util.List;

/** Arithmetic, comparison, joining, and reading or changing parts of arrays. */
final class Ops {
    private Ops() {}
    static final SciError DIMS() { return new SciError("Inconsistent row/column dimensions.", 60); }

    static Num num(Val v) {
        if (v instanceof Num n) return n;
        if (v instanceof Bool b) { Num n = new Num(b.r, b.c); n.nd = b.nd; for (int i = 0; i < b.b.length; i++) n.re[i] = b.b[i] ? 1 : 0; return n; }
        if (v instanceof Int i) return i.toNum();
        if (v instanceof Poly p && p.degree() == 0) { Num n = new Num(p.r, p.c); for (int i = 0; i < p.p.length; i++) n.re[i] = p.p[i][0]; return n; }
        throw new SciError("a number is expected, not a value of type " + (v == null ? "nothing" : v.typeName()));
    }

    // ---- element by element
    interface F2 { double f(double a, double b); }
    static Num map2(Num a, Num b, F2 f) {
        if (a.re.length == 1 && b.re.length != 1) { Num z = new Num(b.r, b.c); z.nd = b.nd; double x = a.re[0]; for (int i = 0; i < z.re.length; i++) z.re[i] = f.f(x, b.re[i]); return z; }
        if (b.re.length == 1) { Num z = new Num(a.r, a.c); z.nd = a.nd; double y = b.re[0]; for (int i = 0; i < z.re.length; i++) z.re[i] = f.f(a.re[i], y); return z; }
        if (a.r != b.r || a.c != b.c) throw DIMS();
        Num z = new Num(a.r, a.c); z.nd = a.nd; for (int i = 0; i < z.re.length; i++) z.re[i] = f.f(a.re[i], b.re[i]); return z;
    }
    interface C2 { void f(double a, double ai, double b, double bi, double[] out); }
    static Num cmap2(Num a, Num b, C2 f) {
        boolean sa = a.re.length == 1, sb = b.re.length == 1;
        if (!sa && !sb && (a.r != b.r || a.c != b.c)) throw DIMS();
        Num like = sa ? b : a;
        Num z = new Num(like.r, like.c); z.nd = like.nd; z.im = new double[z.re.length]; double[] o = new double[2];
        for (int i = 0; i < z.re.length; i++) { int p = sa ? 0 : i, q = sb ? 0 : i; f.f(a.re[p], a.imag(p), b.re[q], b.imag(q), o); z.re[i] = o[0]; z.im[i] = o[1]; }
        return z.clean();
    }
    static void cdiv(double a, double b, double c, double d, double[] o) {
        if (d == 0) { o[0] = a / c; o[1] = b / c; return; }
        if (Math.abs(c) >= Math.abs(d)) { double r = d / c, m = c + d * r; o[0] = (a + b * r) / m; o[1] = (b - a * r) / m; }
        else { double r = c / d, m = c * r + d; o[0] = (a * r + b) / m; o[1] = (b * r - a) / m; }
    }
    static void cpow(double a, double b, double c, double d, double[] o) {
        if (a == 0 && b == 0) { o[0] = c == 0 && d == 0 ? 1 : c < 0 ? Double.POSITIVE_INFINITY : 0; o[1] = 0; return; }
        double lr = Math.log(Math.hypot(a, b)), th = Math.atan2(b, a), m = Math.exp(c * lr - d * th), an = d * lr + c * th;
        o[0] = m * Math.cos(an); o[1] = m * Math.sin(an);
    }

    static Num add(Num a, Num b, double s) {
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        // eye() + matrix
        if (a.unit && b.re.length > 1) return addEye(b, a.re[0], s); if (b.unit && a.re.length > 1) return addEye(a, s * b.re[0], 1);
        if (a.im == null && b.im == null) return s > 0 ? map2(a, b, (x, y) -> x + y) : map2(a, b, (x, y) -> x - y);
        return cmap2(a, b, (x, xi, y, yi, o) -> { o[0] = x + s * y; o[1] = xi + s * yi; });
    }
    private static Num addEye(Num b, double e, double s) { Num z = (Num) b.copy(); if (s < 0) z = neg(z); for (int i = 0; i < Math.min(z.r, z.c); i++) z.re[i + i * z.r] += e; return z; }
    static Num times(Num a, Num b) {
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        if (a.im == null && b.im == null) return map2(a, b, (x, y) -> x * y);
        return cmap2(a, b, (x, xi, y, yi, o) -> { o[0] = x * y - xi * yi; o[1] = x * yi + xi * y; });
    }
    static Num over(Num a, Num b) {
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        if (a.im == null && b.im == null) return map2(a, b, (x, y) -> x / y);
        return cmap2(a, b, Ops::cdiv);
    }
    static Num pow(Num a, Num b) {
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        boolean cx = a.im != null || b.im != null;
        if (!cx) {
            boolean neg = false, frac = false;
            for (double v : a.re) if (v < 0) { neg = true; break; }
            if (neg) for (double v : b.re) if (v != Math.rint(v)) { frac = true; break; }
            if (!(neg && frac)) return map2(a, b, (x, y) -> y == 2 ? x * x : y == 1 ? x : y == 0.5 ? Math.sqrt(x) : Math.pow(x, y));
        }
        return cmap2(a, b, (x, xi, y, yi, o) -> { if (xi == 0 && yi == 0 && (x >= 0 || y == Math.rint(y))) { o[0] = Math.pow(x, y); o[1] = 0; } else cpow(x, xi, y, yi, o); });
    }
    static Num mul(Num a, Num b) {
        if (a.re.length == 1 || b.re.length == 1) return times(a, b);
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        if (a.c != b.r) throw DIMS();
        if (a.im == null && b.im == null) return new Num(a.r, b.c, mulRaw(a.re, a.r, a.c, b.re, b.c));
        double[] ai = a.im == null ? new double[a.re.length] : a.im, bi = b.im == null ? new double[b.re.length] : b.im;
        double[] rr = mulRaw(a.re, a.r, a.c, b.re, b.c), ii = mulRaw(ai, a.r, a.c, bi, b.c), ri = mulRaw(a.re, a.r, a.c, bi, b.c), ir = mulRaw(ai, a.r, a.c, b.re, b.c);
        for (int i = 0; i < rr.length; i++) { rr[i] -= ii[i]; ri[i] += ir[i]; }
        return new Num(a.r, b.c, rr, ri).clean();
    }
    static double[] mulRaw(double[] a, int m, int n, double[] b, int p) {
        double[] z = new double[Math.multiplyExact(m, p)];
        if (m == 1) {
            for (int j = 0; j < p; j++) { double s = 0; int q = j * n; for (int k = 0; k < n; k++) s += a[k] * b[q + k]; z[j] = s; }
            return z;
        }
        byte[] fin = new byte[n]; // 1: a column of finite numbers, 2: not
        int[][] at = null; if (m >= 8 && p >= 8) { int full = 0; for (double v : a) if (v != 0) full++; if (4L * full < a.length) at = new int[n][]; }
        for (int j = 0; j < p; j++) {
            int zj = j * m;
            for (int k = 0; k < n; k++) {
                double v = b[k + j * n]; int ak = k * m;
                if (v == 0) { if (fin[k] == 0) { fin[k] = 1; for (int i = 0; i < m; i++) if (!(Math.abs(a[ak + i]) <= Double.MAX_VALUE)) { fin[k] = 2; break; } } if (fin[k] == 1) continue; }
                if (at != null && Math.abs(v) <= Double.MAX_VALUE) { // few numbers other than zero
                    int[] w = at[k]; if (w == null) { int c = 0; for (int i = 0; i < m; i++) if (a[ak + i] != 0) c++; w = at[k] = new int[c]; c = 0; for (int i = 0; i < m; i++) if (a[ak + i] != 0) w[c++] = i; }
                    for (int i : w) z[zj + i] += a[ak + i] * v; continue;
                }
                for (int i = 0; i < m; i++) z[zj + i] += a[ak + i] * v;
            }
        }
        return z;
    }
    static Num kron(Num a, Num b) {
        Num z = new Num(a.r * b.r, a.c * b.c); boolean cx = a.im != null || b.im != null; if (cx) z.im = new double[z.re.length];
        for (int j = 0; j < a.c; j++) for (int i = 0; i < a.r; i++) for (int q = 0; q < b.c; q++) for (int p = 0; p < b.r; p++) {
            int k = i * b.r + p + (j * b.c + q) * z.r, u = i + j * a.r, v = p + q * b.r;
            z.re[k] = a.re[u] * b.re[v] - (cx ? a.imag(u) * b.imag(v) : 0);
            if (cx) z.im[k] = a.re[u] * b.imag(v) + a.imag(u) * b.re[v];
        }
        return z;
    }
    static Num neg(Num a) {
        Num z = new Num(a.r, a.c); z.nd = a.nd; for (int i = 0; i < z.re.length; i++) z.re[i] = -a.re[i];
        if (a.im != null) { z.im = new double[z.re.length]; for (int i = 0; i < z.re.length; i++) z.im[i] = -a.im[i]; }
        return z;
    }
    static Num mpow(Num a, Num b) {
        if (a.re.length == 0 || b.re.length == 0) return Num.EMPTY();
        if (a.re.length == 1) {
            if (b.re.length > 1 && b.r == b.c && b.r > 1) return Lin.expm(times(b, Fun.log(a)));
            return pow(a, b);
        }
        if (b.re.length != 1) throw DIMS();
        if (a.r != a.c) { if (a.vec()) return pow(a, b); throw DIMS(); }
        double p = b.re[0];
        if (b.im == null && p == Math.rint(p) && Math.abs(p) < 1e6) {
            if (p == 0) { Num e = new Num(a.r, a.r); for (int i = 0; i < a.r; i++) e.re[i * (a.r + 1)] = 1; return e; }
            Num x = p < 0 ? Lin.inv(a) : a, z = null; long k = (long) Math.abs(p);
            while (k > 0) { if ((k & 1) == 1) z = z == null ? x : mul(z, x); k >>= 1; if (k > 0) x = mul(x, x); }
            return z == a ? (Num) a.copy() : z;
        }
        boolean sym = a.im == null; for (int i = 0; i < a.r && sym; i++) for (int j = 0; j < i; j++) if (a.get(i, j) != a.get(j, i)) sym = false;
        Num[] e = Lin.eig(a, sym, true);
        Num d = pow(e[1], b), v = e[0], w = new Num(v.r, v.c, v.re.clone(), new double[v.re.length]);
        for (int j = 0; j < v.c; j++) for (int i = 0; i < v.r; i++) { int k = i + j * v.r; double x = v.re[k], y = v.imag(k); w.re[k] = x * d.re[j] - y * d.imag(j); w.im[k] = x * d.imag(j) + y * d.re[j]; }
        return sym ? mul(w.clean(), (Num) v.t()) : Lin.solveRight(w.clean(), v);
    }

    static String code(String op) {
        return switch (op) {
            case "+" -> "a"; case "-" -> "s"; case "*" -> "m"; case "/" -> "r"; case "\\" -> "l"; case "^" -> "p"; case ".*" -> "x"; case "./" -> "d"; case ".\\" -> "q"; case ".^" -> "j";
            case ".*." -> "k"; case "./." -> "y"; case ".\\." -> "z"; case "==" -> "o"; case "<>" -> "n"; case "<" -> "1"; case ">" -> "2"; case "<=" -> "3"; case ">=" -> "4"; case "&", "&&" -> "h"; case "|", "||" -> "g";
            default -> "?";
        };
    }
    static String tcode(Val v) {
        return switch (v.type()) {
            case 1 -> v instanceof Num n && n.nd != null ? "hm" : "s"; case 2 -> "p"; case 4 -> "b"; case 8 -> "i"; case 10 -> "c"; case 13 -> "mc"; case 130 -> "fptr"; case 129 -> "ip"; case 15 -> "l";
            default -> v.typeName();
        };
    }

    static Val binary(Engine e, String op, Val a, Val b) {
        if (a instanceof Num x && b instanceof Num y) return numeric(op, x, y);
        if (a instanceof Lst || b instanceof Lst || a instanceof Fn || b instanceof Fn) {
            String f = "%" + tcode(a) + "_" + code(op) + "_" + tcode(b);
            Fn fn = e.function(f);
            if (fn != null) return e.call(fn, new Val[]{a, b}, 1)[0];
            if (op.equals("==") || op.equals("<>")) return listCompare(e, op, a, b);
            throw new SciError("the operation " + op + " is not defined for " + a.typeName() + " and " + b.typeName() + " (function " + f + ")", 144);
        }
        if (a instanceof Str || b instanceof Str) {
            if (a instanceof Str x && b instanceof Str y) {
                switch (op) {
                    case "+": {
                        if (x.s.length == 0) return y; if (y.s.length == 0) return x;
                        Str like = x.s.length == 1 ? y : x;
                        if (x.s.length != 1 && y.s.length != 1 && (x.r != y.r || x.c != y.c)) throw DIMS();
                        Str z = new Str(like.r, like.c); for (int i = 0; i < z.s.length; i++) z.s[i] = x.s[x.s.length == 1 ? 0 : i] + y.s[y.s.length == 1 ? 0 : i];
                        return z;
                    }
                    case "==": case "<>": {
                        boolean eq = op.equals("==");
                        if (x.s.length != 1 && y.s.length != 1 && (x.r != y.r || x.c != y.c)) return new Bool(!eq);
                        Str like = x.s.length == 1 ? y : x;
                        Bool z = new Bool(like.r, like.c); for (int i = 0; i < z.b.length; i++) z.b[i] = x.s[x.s.length == 1 ? 0 : i].equals(y.s[y.s.length == 1 ? 0 : i]) == eq;
                        return z;
                    }
                    default:
                }
            }
            if (op.equals("==")) return new Bool(false);
            if (op.equals("<>")) return new Bool(true);
            if (op.equals("+") && a.isEmpty() && a instanceof Num) return b;
            if (op.equals("+") && b.isEmpty() && b instanceof Num) return a;
            String f = "%" + tcode(a) + "_" + code(op) + "_" + tcode(b);
            Fn fn = e.function(f); if (fn != null) return e.call(fn, new Val[]{a, b}, 1)[0];
            throw new SciError("Undefined operation for the given operands.\ncheck or define function " + f + " for overloading.", 144);
        }
        if (a instanceof Poly || b instanceof Poly) return poly(op, a, b);
        if (a instanceof Int || b instanceof Int) return integer(op, a, b);
        if (a instanceof Bool x && b instanceof Bool y && (op.equals("==") || op.equals("<>"))) {
            if (x.b.length == 0 || y.b.length == 0) return new Bool((x.b.length == y.b.length) == op.equals("=="));
        }
        return numeric(op, num(a), num(b));
    }

    static Val numeric(String op, Num a, Num b) {
        switch (op) {
            case "+": return add(a, b, 1);
            case "-": return add(a, b, -1);
            case "*": return mul(a, b);
            case ".*": return times(a, b);
            case "./": return over(a, b);
            case ".\\": return over(b, a);
            case "/":
                if (b.re.length == 1 || a.re.length == 0 || b.re.length == 0) return over(a, b);
                if (a.re.length == 1 && b.r == 1 || a.c != b.c) { if (a.c != b.c) throw DIMS(); }
                return Lin.solveRight(a, b);
            case "\\":
                if (a.re.length == 1 || a.re.length == 0 || b.re.length == 0) return over(b, a);
                return Lin.solve(a, b);
            case "^": return mpow(a, b);
            case ".^": return pow(a, b);
            case ".*.": return kron(a, b);
            case "./.": return kron(a, over(new Num(1), b));
            default: return compare(op, a, b);
        }
    }
    static Bool compare(String op, Num a, Num b) {
        boolean sa = a.re.length == 1, sb = b.re.length == 1;
        int n = a.re.length, m = b.re.length;
        if (n == 0 || m == 0) {
            if (op.equals("==")) return new Bool(n == m); if (op.equals("<>")) return new Bool(n != m);
            return new Bool(0, 0);
        }
        if (!sa && !sb && (a.r != b.r || a.c != b.c || !java.util.Arrays.equals(a.dims(), b.dims()))) {
            if (op.equals("==")) return new Bool(false); if (op.equals("<>")) return new Bool(true);
            throw DIMS();
        }
        Num like = sa ? b : a; Bool z = new Bool(like.r, like.c); z.nd = like.nd;
        int k = switch (op) { case "==" -> 0; case "<>" -> 1; case "<" -> 2; case ">" -> 3; case "<=" -> 4; case ">=" -> 5; case "&", "&&" -> 6; case "|", "||" -> 7; default -> throw new SciError("unknown operation " + op); };
        boolean cx = a.im != null || b.im != null;
        for (int i = 0; i < z.b.length; i++) {
            int p = sa ? 0 : i, q = sb ? 0 : i; double x = a.re[p], y = b.re[q];
            z.b[i] = switch (k) {
                case 0 -> x == y && (!cx || a.imag(p) == b.imag(q)); case 1 -> x != y || (cx && a.imag(p) != b.imag(q));
                case 2 -> x < y; case 3 -> x > y; case 4 -> x <= y; case 5 -> x >= y; case 6 -> x != 0 && y != 0; default -> x != 0 || y != 0;
            };
        }
        return z;
    }
    private static Val integer(String op, Val a, Val b) {
        int kind = a instanceof Int x && b instanceof Int y ? Math.max(x.kind, y.kind) : a instanceof Int x ? x.kind : ((Int) b).kind;
        Num z0 = num(a), z1 = num(b);
        if (op.equals("/") || op.equals("./")) { Num q = over(z0, z1); return Int.from(kind, q); }
        Val z = numeric(op, z0, z1);
        return z instanceof Bool ? z : Int.from(kind, z);
    }
    private static Val poly(String op, Val a, Val b) {
        String var = a instanceof Poly x ? x.var : ((Poly) b).var;
        if (a.isEmpty() || b.isEmpty()) return Num.EMPTY();
        if (op.equals("^") || op.equals(".^")) {
            Poly x = Poly.from(a, var); int k = (int) num(b).re[0]; Poly z = new Poly(var, x.r, x.c);
            for (int i = 0; i < z.p.length; i++) { double[] q = {1}; for (int j = 0; j < k; j++) q = Poly.mul(q, x.p[i]); z.p[i] = q; }
            return z;
        }
        Poly x = Poly.from(a, var), y = Poly.from(b, var);
        boolean sa = x.p.length == 1, sb = y.p.length == 1;
        if (op.equals("*") && !sa && !sb) {
            if (x.c != y.r) throw DIMS();
            Poly z = new Poly(var, x.r, y.c);
            for (int i = 0; i < x.r; i++) for (int j = 0; j < y.c; j++) { double[] q = {0}; for (int k = 0; k < x.c; k++) q = Poly.add(q, Poly.mul(x.p[i + k * x.r], y.p[k + j * y.r]), 1); z.p[i + j * z.r] = q; }
            return z;
        }
        if (!sa && !sb && (x.r != y.r || x.c != y.c)) throw DIMS();
        Poly like = sa ? y : x, z = new Poly(var, like.r, like.c); Bool bo = new Bool(like.r, like.c);
        for (int i = 0; i < z.p.length; i++) {
            double[] p = x.p[sa ? 0 : i], q = y.p[sb ? 0 : i];
            switch (op) {
                case "+": z.p[i] = Poly.add(p, q, 1); break;
                case "-": z.p[i] = Poly.add(p, q, -1); break;
                case "*": case ".*": z.p[i] = Poly.mul(p, q); break;
                case "/": case "./": if (q.length > 1) throw new SciError("rational functions are not supported"); z.p[i] = Poly.mul(p, new double[]{1 / q[0]}); break;
                case "==": bo.b[i] = java.util.Arrays.equals(p, q); break;
                case "<>": bo.b[i] = !java.util.Arrays.equals(p, q); break;
                default: throw new SciError("the operation " + op + " is not defined for polynomials");
            }
        }
        return op.equals("==") || op.equals("<>") ? bo : z;
    }
    private static Val listCompare(Engine e, String op, Val a, Val b) {
        boolean eq = op.equals("==");
        if (!(a instanceof Lst x) || !(b instanceof Lst y)) {
            if (a instanceof Fn f && b instanceof Fn g) return new Bool((f == g || f.name.equals(g.name)) == eq);
            return new Bool(!eq);
        }
        if (x.v.size() != y.v.size() || x.kind != y.kind) return new Bool(!eq);
        Bool z = new Bool(1, x.v.size());
        for (int i = 0; i < z.b.length; i++) z.b[i] = same(x.v.get(i), y.v.get(i)) == eq;
        return z;
    }
    /** True when two values are identical in type, shape and content. */
    static boolean same(Val a, Val b) {
        if (a == b) return true; if (a == null || b == null || a.type() != b.type()) return false;
        if (a instanceof Lst x) {
            Lst y = (Lst) b; if (x.v.size() != y.v.size()) return false;
            for (int i = 0; i < x.v.size(); i++) if (!same(x.v.get(i), y.v.get(i))) return false;
            return true;
        }
        if (a.rows() != b.rows() || a.cols() != b.cols()) return false;
        if (a instanceof Num x) { Num y = (Num) b; for (int i = 0; i < x.re.length; i++) if (x.re[i] != y.re[i] || x.imag(i) != y.imag(i)) return false; return true; }
        if (a instanceof Str x) return java.util.Arrays.equals(x.s, ((Str) b).s);
        if (a instanceof Bool x) return java.util.Arrays.equals(x.b, ((Bool) b).b);
        if (a instanceof Int x) return java.util.Arrays.equals(x.v, ((Int) b).v);
        if (a instanceof Poly x) return java.util.Arrays.deepEquals(x.p, ((Poly) b).p);
        return a instanceof Fn x && x.name.equals(((Fn) b).name);
    }

    static Val unary(Engine e, String op, Val a) {
        if (a instanceof Lst || a instanceof Fn) {
            String f = "%" + tcode(a) + "_" + (op.equals("-") ? "s" : op.equals("+") ? "a" : op.equals("~") ? "5" : op.equals(".'") ? "0" : "t");
            Fn fn = e.function(f); if (fn == null) throw new SciError("the operation " + op + " is not defined for " + a.typeName() + " (function " + f + ")", 144);
            return e.call(fn, new Val[]{a}, 1)[0];
        }
        switch (op) {
            case "-":
                if (a instanceof Poly p) { Poly z = new Poly(p.var, p.r, p.c); for (int i = 0; i < p.p.length; i++) z.p[i] = Poly.mul(p.p[i], new double[]{-1}); return z; }
                if (a instanceof Int p) { Int z = new Int(p.kind, p.r, p.c); for (int i = 0; i < p.v.length; i++) z.v[i] = Int.wrap(p.kind, -p.v[i]); return z; }
                if (a instanceof Str) throw new SciError("Undefined operation for the given operands.\ncheck or define function %c_s for overloading.", 144);
                return neg(num(a));
            case "+": return a;
            case "~": {
                if (a instanceof Bool b) { Bool z = new Bool(b.r, b.c); z.nd = b.nd; for (int i = 0; i < z.b.length; i++) z.b[i] = !b.b[i]; return z; }
                Num b = num(a); if (b.re.length == 0) return b; Bool z = new Bool(b.r, b.c); z.nd = b.nd; for (int i = 0; i < z.b.length; i++) z.b[i] = b.re[i] == 0; return z;
            }
            default: {
                Arr t = ((Arr) a).t();
                if (op.equals("'") && t instanceof Num n && n.im != null) for (int i = 0; i < n.im.length; i++) n.im[i] = -n.im[i];
                return t;
            }
        }
    }

    // ---- joining
    static Val cat2(Arr x, Arr y) { return cat(null, x, y, true); }
    static Val hcat(Engine e, Val a, Val b) { return cat(e, a, b, true); }
    static Val vcat(Engine e, Val a, Val b) { return cat(e, a, b, false); }
    private static Val cat(Engine e, Val a, Val b, boolean h) {
        boolean la = a instanceof Lst || a instanceof Fn, lb = b instanceof Lst || b instanceof Fn;
        if (la || lb) {
            if (a.type() == 1 && a.isEmpty()) return b; if (b.type() == 1 && b.isEmpty()) return a;
            String f = "%" + tcode(a) + (h ? "_c_" : "_f_") + tcode(b); Fn fn = e.function(f);
            if (fn != null) return e.call(fn, new Val[]{a, b}, 1)[0];
            throw new SciError("cannot join " + a.typeName() + " and " + b.typeName() + " (function " + f + ")", 144);
        }
        Arr x = (Arr) a, y = (Arr) b;
        if (x.size() == 0) { if (x.type() == 1 || x.type() == y.type() || true) return y; }
        if (y.size() == 0) return x;
        if (x.getClass() != y.getClass() || x instanceof Int) { Arr[] u = unify(e, x, y, h ? "c" : "f"); if (u.length == 1) return u[0]; x = u[0]; y = u[1]; }
        if (h) {
            if (x.r != y.r) throw new SciError("inconsistent row/column dimensions", 5);
            Arr z = x.make(x.r, x.c + y.c);
            if (z instanceof Num zn && x instanceof Num xn && y instanceof Num yn && xn.im == null && yn.im == null) {
                System.arraycopy(xn.re, 0, zn.re, 0, xn.re.length); System.arraycopy(yn.re, 0, zn.re, xn.re.length, yn.re.length); return zn;
            }
            int n = x.size(); for (int i = 0; i < n; i++) z.put(i, x, i); for (int i = 0; i < y.size(); i++) z.put(n + i, y, i);
            return z;
        }
        if (x.c != y.c) throw new SciError("inconsistent row/column dimensions", 6);
        Arr z = x.make(x.r + y.r, x.c);
        for (int j = 0; j < x.c; j++) { for (int i = 0; i < x.r; i++) z.put(i + j * z.r, x, i + j * x.r); for (int i = 0; i < y.r; i++) z.put(x.r + i + j * z.r, y, i + j * y.r); }
        return z;
    }
    /** Brings two arrays to one kind before joining them. */
    static Arr[] unify(Engine e, Arr x, Arr y, String op) {
        if (x instanceof Str || y instanceof Str) {
            if (x instanceof Str && y instanceof Str) return new Arr[]{x, y};
            Fn fn = e.function("%" + tcode(x) + "_" + op + "_" + tcode(y));
            if (fn != null) return new Arr[]{(Arr) e.call(fn, new Val[]{x, y}, 1)[0]};
            throw new SciError("Undefined operation for the given operands.\ncheck or define function %" + tcode(x) + "_" + op + "_" + tcode(y) + " for overloading.", 144);
        }
        if (x instanceof Poly p) return new Arr[]{x, Poly.from(y, p.var)};
        if (y instanceof Poly p) return new Arr[]{Poly.from(x, p.var), y};
        if (x instanceof Int a) { int k = y instanceof Int b ? Math.max(a.kind, b.kind) : a.kind; return new Arr[]{Int.from(k, x), Int.from(k, y)}; }
        if (y instanceof Int b) return new Arr[]{Int.from(b.kind, x), y};
        return new Arr[]{num(x), num(y)};
    }
    static Val matrix(Engine e, List<List<Val>> rows) {
        // fast path: plain numbers
        if (rows.size() == 1) {
            List<Val> r = rows.get(0); if (r.size() == 1) return r.get(0);
            boolean all = true; for (Val v : r) if (!(v instanceof Num n) || n.re.length != 1 || n.im != null) { all = false; break; }
            if (all) { Num z = new Num(1, r.size()); for (int i = 0; i < z.re.length; i++) z.re[i] = ((Num) r.get(i)).re[0]; return z; }
        }
        Val out = null;
        for (List<Val> r : rows) {
            Val row = r.get(0); for (int i = 1; i < r.size(); i++) row = hcat(e, row, r.get(i));
            out = out == null ? row : vcat(e, out, row);
        }
        return out == null ? Num.EMPTY() : out;
    }

    // ---- reading parts
    /** Zero-based positions meant by an index value for a dimension of length n. */
    static int[] at(Val i, int n, boolean grow) {
        if (i instanceof Colon) { int[] a = new int[n]; for (int k = 0; k < n; k++) a[k] = k; return a; }
        if (i instanceof Bool b) {
            int m = 0; for (boolean x : b.b) if (x) m++;
            int[] a = new int[m]; m = 0; for (int k = 0; k < b.b.length; k++) if (b.b[k]) { if (k >= n && !grow) throw new SciError("Invalid index.", 21); a[m++] = k; }
            return a;
        }
        if (i instanceof Str) throw new SciError("Invalid index.", 21);
        Num v = num(i); int[] a = new int[v.re.length];
        for (int k = 0; k < a.length; k++) {
            int q = (int) v.re[k];
            if (q < 1) throw new SciError(q == 0 ? "Invalid index." : "Invalid index.", 21);
            if (q > n && !grow) throw new SciError("Invalid index.", 21);
            a[k] = q - 1;
        }
        return a;
    }
    static Arr get(Arr x, Val[] ix) {
        if (x.size() == 0) return Num.EMPTY();
        if (ix.length == 1) {
            Val i = ix[0]; int n = x.size();
            if (i instanceof Num v && v.re.length == 1 && v.im == null) {
                int q = (int) v.re[0]; if (q < 1 || q > n) throw new SciError("Invalid index.", 21);
                if (x instanceof Num xn && xn.im == null) return new Num(xn.re[q - 1]);
                Arr z = x.make(1, 1); z.put(0, x, q - 1); return z instanceof Num zn ? zn.clean() : z;
            }
            if (i instanceof Colon) { Arr z = x.reshape(n, n == 0 ? 0 : 1); return z; }
            int[] p = at(i, n, false);
            if (p.length == 0) return empty(x);
            int ir = i.rows(), ic = i.cols(); int r, c;
            if (i instanceof Bool) { if (x.r == 1 && x.c != 1) { r = 1; c = p.length; } else { r = p.length; c = 1; } }
            else if (ir != 1 && ic != 1) { r = ir; c = ic; }
            else if (x.r == 1 && x.c != 1) { r = 1; c = p.length; }
            else if (x.c == 1 && x.r != 1) { r = p.length; c = 1; }
            else { r = ir; c = ic; }
            Arr z = x.take(p, r, c); return z instanceof Num zn ? zn.clean() : z;
        }
        int[] d = x.dims();
        if (ix.length == 2 && d.length <= 2) {
            if (x instanceof Num xn && xn.im == null && ix[0] instanceof Num a && ix[1] instanceof Num b && a.re.length == 1 && b.re.length == 1) {
                int i = (int) a.re[0], j = (int) b.re[0]; if (i < 1 || j < 1 || i > x.r || j > x.c) throw new SciError("Invalid index.", 21);
                return new Num(xn.re[i - 1 + (j - 1) * x.r]);
            }
            int[] p = at(ix[0], x.r, false), q = at(ix[1], x.c, false);
            if (p.length == 0 || q.length == 0) return empty(x);
            Arr z = x.make(p.length, q.length);
            if (x instanceof Num xn && xn.im == null) {
                double[] o = ((Num) z).re; int k = 0;
                for (int j : q) { int base = j * x.r; for (int i : p) o[k++] = xn.re[base + i]; }
                return z;
            }
            int k = 0; for (int j : q) for (int i : p) z.put(k++, x, i + j * x.r);
            return z instanceof Num zn ? zn.clean() : z;
        }
        // more than two dimensions
        int m = ix.length; int[] dd = fold(d, m); int[][] p = new int[m][]; int tot = 1; int[] nd = new int[m];
        for (int k = 0; k < m; k++) { p[k] = at(ix[k], dd[k], false); nd[k] = p[k].length; tot *= nd[k]; }
        if (tot == 0) return empty(x);
        Arr z = x.make(tot, 1); int[] c = new int[m];
        for (int o = 0; o < tot; o++) {
            int pos = 0, s = 1; for (int k = 0; k < m; k++) { pos += p[k][c[k]] * s; s *= dd[k]; }
            z.put(o, x, pos); for (int k = 0; k < m; k++) { if (++c[k] < nd[k]) break; c[k] = 0; }
        }
        return z.dims(nd);
    }
    /** The dimensions seen through m indices. */
    static int[] fold(int[] d, int m) {
        int[] q = new int[m]; java.util.Arrays.fill(q, 1);
        for (int k = 0; k < d.length; k++) if (k < m) q[k] = d[k]; else q[m - 1] *= d[k];
        return q;
    }
    static Arr empty(Arr x) { return x instanceof Bool || x instanceof Num || x instanceof Str || true ? Num.EMPTY() : x.make(0, 0); }

    // ---- changing parts
    static Arr delete(Arr x, Val[] ix) {
        if (x.size() == 0) return Num.EMPTY();
        if (ix.length == 1) {
            int n = x.size(); boolean[] rm = new boolean[n]; int k = 0;
            for (int i : at(ix[0], n, true)) if (i < n && !rm[i]) { rm[i] = true; k++; }
            if (k == 0) return x; if (k == n) return empty(x);
            int[] keep = new int[n - k]; int q = 0; for (int i = 0; i < n; i++) if (!rm[i]) keep[q++] = i;
            return x.r == 1 ? x.take(keep, 1, keep.length) : x.take(keep, keep.length, 1);
        }
        int[] d = fold(x.dims(), ix.length); int which = -1;
        for (int k = 0; k < ix.length; k++) {
            int[] p = at(ix[k], d[k], true); boolean[] s = new boolean[d[k]]; int c = 0; for (int i : p) if (i < d[k] && !s[i]) { s[i] = true; c++; }
            if (p.length == 0) return x;
            if (c < d[k]) { if (which >= 0) throw new SciError("Submatrix incorrectly defined.", 15); which = k; }
        }
        if (which < 0) return empty(x);
        boolean[] s = new boolean[d[which]]; int left = d[which]; for (int i : at(ix[which], d[which], true)) if (i < d[which] && !s[i]) { s[i] = true; left--; }
        Num keep = new Num(1, left); int q = 0; for (int i = 0; i < s.length; i++) if (!s[i]) keep.re[q++] = i + 1;
        Val[] iy = new Val[ix.length]; for (int k = 0; k < iy.length; k++) iy[k] = k == which ? keep : Colon.ALL;
        return get(x, iy);
    }
    /** x with x(ix) = v; x is changed in place when nothing else uses it. */
    static Arr set(Engine e, Arr x, Val[] ix, Arr v) {
        if (v.size() == 0) {
            boolean none = false; for (Val i : ix) if (!(i instanceof Colon) && at(i, 1 << 30, true).length == 0) none = true;
            if (none) return x;
            if (v instanceof Num) return x.size() == 0 ? x : delete(x, ix);
            throw new SciError("Submatrix incorrectly defined.", 15);
        }
        boolean fresh = false;
        if (x.getClass() != v.getClass() || x instanceof Int) {
            if (x.size() == 0) { x = v.make(0, 0); fresh = true; }
            else {
                if (x instanceof Str && !(v instanceof Str) || v instanceof Str && !(x instanceof Str)) {
                    Fn fn = e.function("%" + tcode(v) + "_i_" + tcode(x));
                    if (fn != null) { Val[] a = new Val[ix.length + 2]; System.arraycopy(ix, 0, a, 0, ix.length); a[ix.length] = v; a[ix.length + 1] = x; return (Arr) e.call(fn, a, 1)[0]; }
                    throw new SciError("Submatrix incorrectly defined: text and numbers cannot be mixed.", 15);
                }
                if (x instanceof Int xi) v = Int.from(xi.kind, v);
                else if (x instanceof Bool && v instanceof Num) { x = num(x); fresh = true; }
                else { int[] nd = x.nd; Arr[] u = unify(e, x, v, "i"); if (u[0] != x) fresh = true; x = u[0]; x.nd = nd; v = u[1]; }
            }
        }
        if (ix.length == 1) {
            int n = x.size(); Val i0 = ix[0];
            if (i0 instanceof Num iv && iv.re.length == 1 && v.size() == 1) {
                int q = (int) iv.re[0]; if (q < 1) throw new SciError("Invalid index.", 21);
                if (q <= n) { Arr z = x.shared && !fresh ? x.copy() : x; z.put(q - 1, v, 0); return z; }
            }
            if (i0 instanceof Colon && n == 0) return v.reshape(v.size(), 1);
            int[] p = at(i0, n, true); if (p.length == 0) return x;
            if (v.size() != 1 && v.size() != p.length) throw new SciError("Submatrix incorrectly defined.", 15);
            int mx = 0; for (int q : p) mx = Math.max(mx, q + 1);
            Arr z;
            if (mx > n) {
                if (x.r > 1 && x.c > 1) throw new SciError("Submatrix incorrectly defined.", 15);
                boolean row = n == 0 || n == 1 ? (n == 0 || n == 1) && v.size() > 1 && v.r == 1 : x.r == 1;
                z = row ? x.make(1, mx) : x.make(mx, 1); for (int k = 0; k < n; k++) z.put(k, x, k);
            } else z = x.shared && !fresh ? x.copy() : x;
            boolean one = v.size() == 1; for (int k = 0; k < p.length; k++) z.put(p[k], v, one ? 0 : k);
            return z;
        }
        int m = ix.length; int[] d = fold(x.dims(), Math.max(m, x.dims().length));
        if (d.length > m) d = fold(x.dims(), m);
        if (x.size() == 0) { d = new int[m]; }
        int[][] p = new int[m][]; int tot = 1; int[] nd = d.clone(); boolean grow = false; int vd = 0;
        int[] vdim = v.dims(); java.util.ArrayList<Integer> big = new ArrayList<>(); for (int q : vdim) if (q != 1) big.add(q);
        // how long a bare colon is when the array is still empty
        for (int k = 0; k < m; k++) {
            if (ix[k] instanceof Colon && d[k] == 0) {
                int len = v.size() == 1 ? 1 : m == vdim.length ? vdim[k] : (vd < big.size() ? big.get(vd) : 1);
                p[k] = new int[len]; for (int i = 0; i < len; i++) p[k][i] = i;
            } else p[k] = at(ix[k], d[k], true);
            if (p[k].length != 1) vd++;
            for (int q : p[k]) if (q + 1 > nd[k]) { nd[k] = q + 1; grow = true; }
            tot *= p[k].length;
        }
        if (tot == 0) return x;
        if (v.size() != 1) {
            if (v.size() != tot) throw new SciError("Submatrix incorrectly defined.", 15);
            ArrayList<Integer> a = new ArrayList<>(); for (int[] q : p) if (q.length != 1) a.add(q.length);
            if (!a.equals(big)) throw new SciError("Submatrix incorrectly defined.", 15);
        }
        Arr z;
        if (grow) {
            int sz = 1; for (int q : nd) sz *= q;
            z = x.make(sz, 1); int[] c = new int[m]; int n = x.size();
            for (int o = 0; o < n; o++) { int pos = 0, s = 1; for (int k = 0; k < m; k++) { pos += c[k] * s; s *= nd[k]; } z.put(pos, x, o); for (int k = 0; k < m; k++) { if (++c[k] < d[k]) break; c[k] = 0; } }
            z.dims(nd);
        } else z = x.shared && !fresh ? x.copy() : x;
        boolean one = v.size() == 1;
        if (m == 2) { int o = 0, r = nd[0]; for (int j : p[1]) for (int i : p[0]) z.put(i + j * r, v, one ? 0 : o++); return z; }
        int[] c = new int[m];
        for (int o = 0; o < tot; o++) {
            int pos = 0, s = 1; for (int k = 0; k < m; k++) { pos += p[k][c[k]] * s; s *= nd[k]; }
            z.put(pos, v, one ? 0 : o); for (int k = 0; k < m; k++) { if (++c[k] < p[k].length) break; c[k] = 0; }
        }
        return z;
    }
    static Num range(double a, double s, double b) {
        if (s == 0 || (b - a) * s < 0 || Double.isNaN(a + b + s)) return Num.EMPTY();
        int n = (int) Math.floor((b - a) / s * (1 + 2.220446e-16 * 2) + 1e-10) + 1;
        Num z = new Num(1, n); for (int i = 0; i < n; i++) z.re[i] = a + i * s; return z;
    }
    static boolean truth(Val v) {
        if (v instanceof Bool b) { if (b.b.length == 0) return false; for (boolean x : b.b) if (!x) return false; return true; }
        if (v instanceof Str) throw new SciError("a condition cannot be text");
        Num n = num(v); if (n.re.length == 0) return false; for (double x : n.re) if (x == 0) return false; return true;
    }
}
