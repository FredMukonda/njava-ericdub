package njava.ericdub.sci;

/** Helpers shared by the built-in functions. */
class B {
    static void f(String name, Fn.Body b) { Engine.BUILT.put(name, new Fn(name, b)); }
    interface V1 { Val f(Val[] a); }
    static void v(String name, V1 b) { f(name, (e, a, n) -> new Val[]{b.f(a)}); }
    static void m(String name, Fun.F1 g) { f(name, (e, a, n) -> new Val[]{Fun.map(Ops.num(a[0]), g)}); }
    static void also(String name, String... others) { for (String o : others) Engine.BUILT.put(o, new Fn(o, Engine.BUILT.get(name).body)); }
    static double d(Val[] a, int i) { Num n = Ops.num(a[i]); if (n.re.length == 0) throw new SciError("a number is expected, not an empty matrix"); return n.re[0]; }
    static int i(Val[] a, int i) { return (int) d(a, i); }
    static String s(Val v) { if (!(v instanceof Str t) || t.s.length == 0) throw new SciError("text is expected here", 246); return t.s[0]; }
    static boolean is(Val[] a, int i, String s) { return i < a.length && a[i] instanceof Str t && t.s.length == 1 && t.s[0].equals(s); }
    static Val[] r(Val... v) { return v; }
    static Num n(double v) { return new Num(v); }
    static Bool b(boolean v) { return new Bool(v); }
    static boolean truth(Val[] a, int i) { return i < a.length && Ops.truth(a[i]); }
    /** 0 over everything, 1 down the columns, 2 along the rows, 3 and more for the further dimensions. */
    static int dir(Val[] a, int i, Val x) {
        if (i >= a.length) return 0; if (a[i] instanceof Str t) return switch (t.s[0]) { case "r" -> 1; case "c" -> 2; case "m" -> x.rows() > 1 ? 1 : 2; default -> 0; }; return (int) d(a, i);
    }
    interface Red { double f(double[] v); }
    /** Applies a summary to all elements or along one dimension. */
    static Num reduce(Num x, int dir, Red f) {
        if (dir == 0) return new Num(f.f(x.re));
        if (x.nd == null && dir <= 2) {
            if (dir == 1) { Num z = new Num(1, x.c); for (int j = 0; j < x.c; j++) z.re[j] = f.f(java.util.Arrays.copyOfRange(x.re, j * x.r, (j + 1) * x.r)); return z; }
            Num z = new Num(x.r, 1); double[] v = new double[x.c]; for (int i = 0; i < x.r; i++) { for (int j = 0; j < x.c; j++) v[j] = x.re[i + j * x.r]; z.re[i] = f.f(v); } return z;
        }
        int[] d = x.dims(); if (dir > d.length) return x; int st = 1; for (int k = 0; k < dir - 1; k++) st *= d[k]; int len = d[dir - 1]; int[] nd = d.clone(); nd[dir - 1] = 1; Num z = new Num(x.re.length / Math.max(1, len), 1); double[] v = new double[len]; int o = 0;
        for (int hi = 0; hi < x.re.length; hi += st * len) for (int lo = 0; lo < st; lo++) { for (int k = 0; k < len; k++) v[k] = x.re[hi + lo + k * st]; z.re[o++] = f.f(v); }
        return (Num) z.dims(nd);
    }
    static Num part(Num x, boolean im) { Num z = new Num(x.r, x.c, im ? (x.im == null ? new double[x.re.length] : x.im.clone()) : x.re.clone()); z.nd = x.nd; return z; }
    static int[] order(int n, java.util.Comparator<Integer> c) { Integer[] o = new Integer[n]; for (int i = 0; i < n; i++) o[i] = i; java.util.Arrays.sort(o, c); int[] p = new int[n]; for (int i = 0; i < n; i++) p[i] = o[i]; return p; }
    static Num idx(int[] p, boolean row) { Num z = row ? new Num(p.length == 0 ? 0 : 1, p.length) : new Num(p.length, p.length == 0 ? 0 : 1); for (int i = 0; i < p.length; i++) z.re[i] = p[i] + 1; return z; }
    static int[] dimsOf(Val[] a) { // zeros(m), zeros(m,n,..) ; zeros(x) takes the size of x
        if (a.length == 0) return new int[]{1, 1};
        if (a.length == 1) { if (a[0] instanceof Arr x && x.size() != 1) return x.dims(); if (a[0] instanceof Arr x && !(x instanceof Str)) return new int[]{1, 1}; if (a[0] instanceof Lst l) return new int[]{l.v.size(), 1}; return new int[]{1, 1}; }
        int[] d = new int[a.length]; for (int i = 0; i < d.length; i++) { d[i] = a[i].isEmpty() ? 0 : Math.max(0, i(a, i)); } boolean z = false; for (int q : d) if (q == 0) z = true; if (z) return new int[]{0, 0}; return d;
    }
    static Num fill(int[] d, double v) { int k = 1; for (int q : d) k *= q; Num z = new Num(k, 1); if (v != 0) java.util.Arrays.fill(z.re, v); if (k == 0) return Num.EMPTY(); return (Num) z.dims(d); }
}
