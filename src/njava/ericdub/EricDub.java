package njava.ericdub;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

import njava.ericdub.sci.Session;
import tech.tablesaw.api.ColumnType;
import tech.tablesaw.api.NumericColumn;
import tech.tablesaw.api.Table;

/**
 * ÉricDub: the econometrics of Grocer, the Scilab toolbox of Éric Dubois, in NJava.
 *
 * <p>Every function of Grocer that has a help page is a method here, with the same name and the same arguments:
 * {@code EricDub.ols("delts(log(m1))", "rnet", "const")}. Text arguments name variables of the workspace or
 * expressions of them, as in Grocer; vectors, matrices, tables and results can be given as Java values.</p>
 *
 * <p>Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.</p>
 */
public final class EricDub {
    private EricDub() {}
    private static Session session;
    private static boolean quiet, charts = true;
    private static PrintStream out = System.out;
    /** An empty argument, [] in Grocer. */
    public static final double[][] EMPTY = {};
    /** A missing value. */
    public static final double NA = Double.NaN;

    static synchronized Session session() {
        if (session == null) {
            session = new Session(home(), (title, chart) -> show(chart));
            session.out(new PrintStream(new java.io.OutputStream() { // System.out may change: the Workbench replaces it
                @Override public void write(int b) { System.out.write(b); }
                @Override public void write(byte[] b, int o, int n) { System.out.write(b, o, n); }
                @Override public void flush() { System.out.flush(); }
            }, true));
            if (quiet) session.quiet(true);
        }
        return session;
    }
    private static void show(org.knowm.xchart.XYChart chart) {
        if (charts) try { njava.Plot.show(chart); } catch (java.awt.HeadlessException e) { charts = false; System.out.println("there is no screen here: charts are not shown, EricDub.save(\"file.png\") saves the last one"); }
    }
    private static String home() {
        String h = System.getProperty("ericdub.home");
        if (h == null) h = njava.Pkg.dir("ericdub").toString();
        return h.replace('\\', '/');
    }
    static void print(String s) { if (!quiet) System.out.println(s); }

    // ---- data and workspace

    /** Loads one of the data bases of the package, load("bdhenderic"), or a file saved before. Its series become variables of the workspace. */
    public static void load(String name) {
        java.nio.file.Path p = java.nio.file.Path.of(home(), "data", name.endsWith(".dat") ? name : name + ".dat");
        String f = java.nio.file.Files.exists(p) ? p.toString() : name;
        if (!java.nio.file.Files.exists(java.nio.file.Path.of(f))) throw new IllegalArgumentException("there is no data base called " + name + "; the package has: " + String.join(" ", databases()));
        session().run("load('" + f.replace('\\', '/').replace("'", "''") + "')");
    }
    /** The names of the data bases of the package. */
    public static List<String> databases() {
        List<String> a = new ArrayList<>(); String[] f = new java.io.File(home(), "data").list(); if (f != null) for (String s : f) if (s.endsWith(".dat")) a.add(s.substring(0, s.length() - 4)); java.util.Collections.sort(a, String.CASE_INSENSITIVE_ORDER); return a;
    }
    /** Gives a name in the workspace to a number, text, vector, matrix, list or result. */
    public static void let(String name, Object value) { session().set(name, plain(value)); }
    /** Makes a time series: series("gdp", "1990q1", 100, 101.5, ...). Dates: 1990a, 1990q1, 1990m1, 1990w1, 1990/12/31. */
    public static Res timeSeries(String name, String start, double... values) { Session s = session(); Object v = s.call("reshape", 1, values, start)[0]; s.set(name, v); return new Res(v); }
    /** Puts the columns of a table in the workspace as vectors. */
    public static void use(Table t) { use(t, null); }
    /** Puts the columns of numbers of a table in the workspace as time series that start at this date. */
    public static void use(Table t, String start) {
        List<String> done = new ArrayList<>();
        for (var c : t.columns()) {
            String n = c.name().trim().replaceAll("[^A-Za-z0-9_]", "_"); if (n.isEmpty() || Character.isDigit(n.charAt(0))) n = "v_" + n;
            if (c instanceof NumericColumn<?> k) { double[] d = k.asDoubleArray(); if (start == null) let(n, d); else timeSeries(n, start, d); done.add(n); }
            else if (c.type() == ColumnType.STRING && start == null) { let(n, t.stringColumn(c.name()).asObjectArray()); done.add(n); }
        }
        print("in the workspace: " + String.join(" ", done));
    }
    /** A variable of the workspace. */
    public static Res get(String name) { return new Res(session().get(name)); }
    /** The names of the variables of the workspace. */
    public static List<String> names() { return session().names(); }
    /** Empties the workspace. */
    public static void clear() { session = null; }
    /** The value of an expression of the workspace: eval("delts(log(lm1))"). */
    public static Res eval(String expression) { return new Res(session().eval(expression)); }
    /** Runs commands written for Grocer, exactly as they are typed in Scilab. */
    public static void run(String commands) { session().run(commands); }

    // ---- calls

    /** Calls any function of Grocer by its name. */
    public static Res call(String function, Object... args) { Object[] r = session().call(function, 1, plain(args)); return r.length == 0 || r[0] == null ? null : new Res(r[0]); }
    /** Calls a function that gives several results: many(2, "lratio", ...)[1] is the second one. */
    public static Res[] many(int results, String function, Object... args) { Object[] r = session().call(function, results, plain(args)); Res[] a = new Res[r.length]; for (int i = 0; i < a.length; i++) a[i] = new Res(r[i]); return a; }
    /** An array of text or of rows given alone is one argument, although Java spreads it over the list of arguments. */
    static Object[] whole(Object[] a) { return a != null && a.getClass() != Object[].class && a.getClass() != Res[].class ? new Object[]{a} : a; }
    private static Object[] plain(Object[] a) { a = whole(a); Object[] b = new Object[a.length]; for (int i = 0; i < b.length; i++) b[i] = plain(a[i]); return b; }
    private static Object plain(Object v) {
        if (v instanceof Res r) return r.get();
        if (v instanceof NumericColumn<?> c) return c.asDoubleArray();
        if (v instanceof Table t) { double[][] m = new double[t.rowCount()][t.columnCount()]; for (int j = 0; j < t.columnCount(); j++) { double[] d = t.numberColumn(j).asDoubleArray(); for (int i = 0; i < d.length; i++) m[i][j] = d[i]; } return m; }
        if (v instanceof List<?> l) { List<Object> o = new ArrayList<>(); for (Object x : l) o.add(plain(x)); return o; }
        return v;
    }

    // ---- behaviour

    /** quiet(true): no reports on the console. */
    public static void quiet(boolean q) { quiet = q; if (session != null) session.quiet(q); }
    /** charts(false): the functions draw nothing on the screen; save(path) still works. */
    public static void charts(boolean on) { charts = on; }
    /** Starts the random numbers from a seed. */
    public static void seed(long s) { session().seed(s); }
    /** Saves the last chart as a png file. */
    public static void save(String file) { session().save(file); }
    /** The last chart. */
    public static org.knowm.xchart.XYChart chart() { return session().chart(); }

    /** Prints what a function does, its arguments and its results. */
    public static void doc(String function) {
        String s = Session.source(function); if (s == null) { List<String> near = find(function); throw new IllegalArgumentException("there is no function called " + function + (near.isEmpty() ? "" : "; do you mean " + String.join(", ", near.subList(0, Math.min(8, near.size()))) + "?")); }
        StringBuilder b = new StringBuilder(); boolean in = false; for (String l : s.split("\r?\n")) { String t = l.strip(); if (!in) { b.append(t).append('\n'); if (t.contains("function") && t.endsWith(")") || t.isEmpty()) in = true; continue; } if (t.startsWith("//")) b.append(t.length() > 2 && t.charAt(2) == ' ' ? t.substring(3) : t.substring(2)).append('\n'); else if (!t.isEmpty()) break; }
        System.out.println(b.toString().stripTrailing());
    }
    /** The functions whose name or purpose holds this word. */
    public static List<String> find(String word) {
        String w = word.toLowerCase(Locale.ROOT); List<String> a = new ArrayList<>(); for (String[] f : index()) if (f[1].toLowerCase(Locale.ROOT).contains(w) || f[2].toLowerCase(Locale.ROOT).contains(w)) a.add(f[1]); return a;
    }
    /** Prints the functions by chapter; functions("cointegration") only those that mention the word. */
    public static void functions(String word) {
        String w = word.toLowerCase(Locale.ROOT), last = ""; StringBuilder b = new StringBuilder();
        for (String[] f : index()) if ((f[0] + " " + f[1] + " " + f[2]).toLowerCase(Locale.ROOT).contains(w)) { if (!f[0].equals(last)) { b.append(b.isEmpty() ? "" : "\n").append(f[0]).append('\n').append("=".repeat(f[0].length())).append('\n'); last = f[0]; } b.append(String.format("%-28s %s%n", f[1], f[2])); }
        System.out.println(b.isEmpty() ? "no function mentions " + word : b.toString().stripTrailing());
    }
    public static void functions() { functions(""); }
    private static List<String[]> index;
    private static synchronized List<String[]> index() {
        if (index == null) { List<String[]> l = new ArrayList<>(); try (var i = EricDub.class.getResourceAsStream("/njava/ericdub/functions.txt")) { for (String s : new String(i.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\n")) if (!s.isBlank()) l.add(s.split("\t", 3)); } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); } index = l; }
        return index;
    }
    /** Who wrote what, and the conditions of use. */
    public static void notice() { System.out.println(NOTICE); }
    private static final String NOTICE = """
        Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.

        ÉricDub is derived from Grocer, the econometric toolbox for Scilab, and follows its licence:
        free of charge, for non-commercial use; a commercial use needs an authorisation of the authors
        of Grocer. The methods, reports, examples and data are those of Grocer; the engine that runs
        them, the charts, the unit root tables and the additional estimators were written for NJava in 2026.
        Original source: http://dubois.ensae.net/grocer.html and the ATOMS page of Grocer at Scilab.""";

    // ---- what ÉricDub adds to Grocer

    /** Forecast error variance decomposition of the results of VAR or svar up to a horizon, with a table and a chart; "noprint" and "noplt" leave one out. */
    public static Res fevd(Object var, int horizon, String... options) { Object[] a = new Object[options.length + 2]; a[0] = var; a[1] = horizon; System.arraycopy(options, 0, a, 2, options.length); return call("fevd", a); }
    /** Variance decomposition of a structural VAR at the horizons given, as Grocer computes it; fevd also draws it. */
    public static Res svar_vardecomp(Object svar, double[] horizons, Object... options) { Object[] a = new Object[options.length + 2]; a[0] = svar; double[][] h = new double[horizons.length][1]; for (int i = 0; i < h.length; i++) h[i][0] = horizons[i]; a[1] = h; System.arraycopy(options, 0, a, 2, options.length); return call("svar_vardecomp", a); }
    /** OLS with standard errors that hold when the variance is not constant: type is HC0, HC1, HC2, HC3, HC4 or "cluster=name". */
    public static Res ols_robust(String type, Object y, Object... x) { return More.olsRobust(type, y, x); }
    /** Tests that one coefficient is zero with a wild bootstrap under the null hypothesis. */
    public static Res wild_bootstrap(String coefficient, int draws, Object y, Object... x) { return More.wildBootstrap(coefficient, draws, y, x); }
    /** ARDL bounds test of Pesaran, Shin and Smith; lags chosen by the AIC up to p and q; kase 1 to 5 sets constant and trend. The bounds are simulated for the size of the sample. */
    public static Res ardl_bounds(int p, int q, int kase, Object y, Object... x) { return More.ardl(p, q, kase, y, x); }
    /** Long-run relation by dynamic OLS (Stock and Watson). */
    public static Res dols(int leads, int lags, Object y, Object... x) { return More.cointreg("dols", leads, lags, y, x); }
    /** Long-run relation by fully modified OLS (Phillips and Hansen); a negative bandwidth is chosen from the sample size. */
    public static Res fmols(int bandwidth, Object y, Object... x) { return More.cointreg("fmols", bandwidth, 0, y, x); }
    /** Long-run relation by the canonical cointegrating regression (Park); a negative bandwidth is chosen from the sample size. */
    public static Res ccr(int bandwidth, Object y, Object... x) { return More.cointreg("ccr", bandwidth, 0, y, x); }
    /** Granger causality between variables in levels (Toda and Yamamoto): p lags are tested and dmax lags added. */
    public static Res toda_yamamoto(int p, int dmax, Object... variables) { return More.todaYamamoto(p, dmax, variables); }
    /** Unit root test with one break at an unknown date (Zivot and Andrews): the break is in the "level", the "trend" or "both"; negative lags are chosen by the AIC. */
    public static Res zivot_andrews(String model, int lags, Object y) { return More.zivotAndrews(model, lags, y); }
    /** Several breaks at unknown dates (Bai and Perron): at most max breaks, each regime with at least the share trim of the sample. */
    public static Res bai_perron(int max, double trim, Object y, Object... x) { return More.baiPerron(max, trim, y, x); }
    /** Regression with two regimes set by the level of a variable (Hansen), with a bootstrap test of one regime. */
    public static Res threshold(Object by, double trim, int draws, Object y, Object... x) { return More.threshold(by, trim, draws, y, x); }
    /** Volatility models: kind is "garch", "gjr" or "egarch", law is "normal" or "t". */
    public static Res volatility(String kind, String law, Object y, Object... x) { return More.volatility(kind, law, y, x); }
    /** Elastic net (alpha = 1 is the lasso) with the penalty chosen by cross-validation on blocks of neighbouring observations. */
    public static Res elastic_net(double alpha, int folds, Object y, Object... x) { return More.elasticNet(alpha, folds, y, x); }

    // ---- the functions of Grocer
    /** Expand an annual series into a monthly one. */
    public static Res a2m(Object... args) { return call("a2m", args); }
    /** Expand an annual series into a quarterly one. */
    public static Res a2q(Object... args) { return call("a2q", args); }
    /** Expand a b-monthly series into a monthly one. */
    public static Res b2m(Object... args) { return call("b2m", args); }
    /** Transforms a character into the corresponding frequency. */
    public static Res car2freq(Object... args) { return call("car2freq", args); }
    /** Transforms daily data into monthly ones. */
    public static Res da2m(Object... args) { return call("da2m", args); }
    /** Transforms daily data into monthly ones. */
    public static Res da2q(Object... args) { return call("da2q", args); }
    /** Return the frequency of a date. */
    public static Res date2fq(Object... args) { return call("date2fq", args); }
    /** Return the numerical representation of a date. */
    public static Res date2num(Object... args) { return call("date2num", args); }
    /** Return the numerical representation and the frequency of a date. */
    public static Res date2num_fq(Object... args) { return call("date2num_fq", args); }
    /** Retrieve from a matrix of dates in string format their numerical representation. */
    public static Res date2num_m(Object... args) { return call("date2num_m", args); }
    /** date2num_m of one matrix. */
    public static Res date2num_m(double[][] a) { return call("date2num_m", (Object) a); }
    /** date2num_m of one list of texts. */
    public static Res date2num_m(String[] a) { return call("date2num_m", (Object) a); }
    /** For a given date, give the corresponding date at a higher frequency, with the corresponding subdivision given by ind. The same purpose as datelf2hf0 but with some tests on the input. */
    public static Res datelf2hf(Object... args) { return call("datelf2hf", args); }
    /** For a given date, gives the corresponding date at a highest frequency and for the subdivision ind of the original date. */
    public static Res datelf2hf0(Object... args) { return call("datelf2hf0", args); }
    /** Retrieve the dates of a time series. */
    public static Res datets(Object... args) { return call("datets", args); }
    /** Create the default data base of the frequencies and their literal representation. */
    public static Res def0_basets(Object... args) { return call("def0_basets", args); }
    /** Create the data base of the frequencies and their literal representation. */
    public static Res def_basets(Object... args) { return call("def_basets", args); }
    /** def_basets of one matrix. */
    public static Res def_basets(double[][] a) { return call("def_basets", (Object) a); }
    /** def_basets of one list of texts. */
    public static Res def_basets(String[] a) { return call("def_basets", (Object) a); }
    /** Create the data base for the format of daily dates. */
    public static Res def_dailyform(Object... args) { return call("def_dailyform", args); }
    /** Compute x(t)-x(t-n) for a timeseries or a tsmat x while ignoring na values. */
    public static Res delda(Object... args) { return call("delda", args); }
    /** Compute x(t)-x(t-n) for a timeseries x. */
    public static Res delts(Object... args) { return call("delts", args); }
    /** Computes the number of observations between 2 dates. */
    public static Res diff_date(Object... args) { return call("diff_date", args); }
    /** Create a dummy variable equal to 1 over a sub-period, 0 over the rest of the period. */
    public static Res dummy(Object... args) { return call("dummy", args); }
    /** dummy of one matrix. */
    public static Res dummy(double[][] a) { return call("dummy", (Object) a); }
    /** dummy of one list of texts. */
    public static Res dummy(String[] a) { return call("dummy", (Object) a); }
    /** Extrapolate the first time series by the growth rate of the following ones over the future of each preceding time series. */
    public static Res extrap(Object... args) { return call("extrap", args); }
    /** Transforms a frequency in the corresponding string. */
    public static Res freq2car(Object... args) { return call("freq2car", args); }
    /** Return the frequency of a time series. */
    public static Res freqts(Object... args) { return call("freqts", args); }
    /** Return the frequency of a time series. */
    public static Res freqts_c(Object... args) { return call("freqts_c", args); }
    /** Computes ts(t)/ts(t-lag_gr)-1. */
    public static Res growthr(Object... args) { return call("growthr", args); }
    /** Compute x(t-n) for a timeseries or a tsmat x, while ignoring na values. */
    public static Res lagda(Object... args) { return call("lagda", args); }
    /** Computes x(t-n) for a timeseries x(t). */
    public static Res lagts(Object... args) { return call("lagts", args); }
    /** Transforms monthly data into quarterly ones. */
    public static Res m2a(Object... args) { return call("m2a", args); }
    /** Transform monthly data into quarterly ones. */
    public static Res m2q(Object... args) { return call("m2q", args); }
    /** Transform a date in numerical presentation into its string format. */
    public static Res num2date(Object... args) { return call("num2date", args); }
    /** The same as the portable troll function overlay Creates a timeseries by overlaying several timeseries. */
    public static Res overlay(Object... args) { return call("overlay", args); }
    /** Prints time series. */
    public static Res prtts(Object... args) { return call("prtts", args); }
    /** Transforms quarterly data into annual ones. */
    public static Res q2a(Object... args) { return call("q2a", args); }
    /** Expand a quarterly series into a monthly one. */
    public static Res q2m(Object... args) { return call("q2m", args); }
    /** Create a time series from a vector of values and a beginning date. */
    public static Res reshape(Object... args) { return call("reshape", args); }
    /** Transform a date in numerical presentation into its string format. */
    public static Res seasdummy(Object... args) { return call("seasdummy", args); }
    /** Return the vector of a time series values. */
    public static Res series(Object... args) { return call("series", args); }
    /** Calculate the standard deviation of a vector, a timeseries or a tlist in tsmat formatand lt;and lt;. */
    public static Res st_dev(Object... args) { return call("st_dev", args); }
    /** Take a timeseries over a subperiod. */
    public static Res subper(Object... args) { return call("subper", args); }
    /** Transforms the values of a timeseries into the vector of its value. */
    public static Res ts2vec(Object... args) { return call("ts2vec", args); }
    /** Extrapolates a ts. */
    public static Res ts_extrap(Object... args) { return call("ts_extrap", args); }
    /** Give the value of a timeseries for a given date. */
    public static Res values(Object... args) { return call("values", args); }
    /** At each date, variance of the values of n time series. */
    public static Res var_t(Object... args) { return call("var_t", args); }
    /** Transform into a vector into a ts according to the bounds given in vector boun. */
    public static Res vec2ts(Object... args) { return call("vec2ts", args); }
    /** Add timeseries to a tsmat. */
    public static Res addts2tsmat(Object... args) { return call("addts2tsmat", args); }
    /** Transform a database made of ts in a tsmat. */
    public static Res db2tsmat(Object... args) { return call("db2tsmat", args); }
    /** Transform n ts in a tsmat. */
    public static Res ts2tsmat(Object... args) { return call("ts2tsmat", args); }
    /** Transform a tsmat into n ts. */
    public static Res tsmat2ts(Object... args) { return call("tsmat2ts", args); }
    /** Extrapolates variables of a tsmat. */
    public static Res tsmat_extrap(Object... args) { return call("tsmat_extrap", args); }
    /** Change how names change after an operation performed on a tsmat. */
    public static Res set_tsmat_names(Object... args) { return call("set_tsmat_names", args); }
    /** Provides the vector (n x 1) or ts y such as: * y(t) = rho*y(t-1) + x(t) * y(t0) = x(t0) for the first observation t0. */
    public static Res autocum(Object... args) { return call("autocum", args); }
    /** autocum of one matrix. */
    public static Res autocum(double[][] a) { return call("autocum", (Object) a); }
    /** autocum of one list of texts. */
    public static Res autocum(String[] a) { return call("autocum", (Object) a); }
    /** Return the # of columns in a matrix x. */
    public static Res cols(Object... args) { return call("cols", args); }
    /** cols of one matrix. */
    public static Res cols(double[][] a) { return call("cols", (Object) a); }
    /** cols of one list of texts. */
    public static Res cols(String[] a) { return call("cols", (Object) a); }
    /** Make a,b scalars equal to constant matrices of size(x) or leaves them unchanged if they are already common_size. */
    public static Res com_size(Object... args) { return call("com_size", args); }
    /** com_size of one matrix. */
    public static Res com_size(double[][] a) { return call("com_size", (Object) a); }
    /** com_size of one list of texts. */
    public static Res com_size(String[] a) { return call("com_size", (Object) a); }
    /** Given any (m X n) matrix A, return the (mn X mn) K matrix such that: vec(A')=K*vec(A). */
    public static Res commutation(Object... args) { return call("commutation", args); }
    /** commutation of one matrix. */
    public static Res commutation(double[][] a) { return call("commutation", (Object) a); }
    /** commutation of one list of texts. */
    public static Res commutation(String[] a) { return call("commutation", (Object) a); }
    /** Circular lag function. */
    public static Res crlag(Object... args) { return call("crlag", args); }
    /** crlag of one matrix. */
    public static Res crlag(double[][] a) { return call("crlag", (Object) a); }
    /** crlag of one list of texts. */
    public static Res crlag(String[] a) { return call("crlag", (Object) a); }
    /** Gives the content of a database (simple but not elegant and, I presume, not efficient). */
    public static Res dblist(Object... args) { return call("dblist", args); }
    /** dblist of one matrix. */
    public static Res dblist(double[][] a) { return call("dblist", (Object) a); }
    /** dblist of one list of texts. */
    public static Res dblist(String[] a) { return call("dblist", (Object) a); }
    /** Determines the list of default coefs names in a set of equations. */
    public static Res defaultcoef(Object... args) { return call("defaultcoef", args); }
    /** defaultcoef of one matrix. */
    public static Res defaultcoef(double[][] a) { return call("defaultcoef", (Object) a); }
    /** defaultcoef of one list of texts. */
    public static Res defaultcoef(String[] a) { return call("defaultcoef", (Object) a); }
    /** Removes a polynomial trend of order p from the columns of y (called by an example of Grocer, but absent from it) * y = a (n x k) matrix * p = the order of the trend (-1: y is returned as it is). */
    public static Res detrend(Object... args) { return call("detrend", args); }
    /** detrend of one matrix. */
    public static Res detrend(double[][] a) { return call("detrend", (Object) a); }
    /** detrend of one list of texts. */
    public static Res detrend(String[] a) { return call("detrend", (Object) a); }
    /** Computes the product of diag(A) and B. */
    public static Res dmult(Object... args) { return call("dmult", args); }
    /** dmult of one matrix. */
    public static Res dmult(double[][] a) { return call("dmult", (Object) a); }
    /** dmult of one list of texts. */
    public static Res dmult(String[] a) { return call("dmult", (Object) a); }
    /** Return Magnus and Neudecker's duplication matrix of size n. */
    public static Res duplication(Object... args) { return call("duplication", args); }
    /** duplication of one matrix. */
    public static Res duplication(double[][] a) { return call("duplication", (Object) a); }
    /** duplication of one list of texts. */
    public static Res duplication(String[] a) { return call("duplication", (Object) a); }
    /** Gives the Esater date for any year after 1583. */
    public static Res easter_date(Object... args) { return call("easter_date", args); }
    /** easter_date of one matrix. */
    public static Res easter_date(double[][] a) { return call("easter_date", (Object) a); }
    /** easter_date of one list of texts. */
    public static Res easter_date(String[] a) { return call("easter_date", (Object) a); }
    /** Return Magnus and Neudecker's elimination matrix of size n. */
    public static Res elimination(Object... args) { return call("elimination", args); }
    /** elimination of one matrix. */
    public static Res elimination(double[][] a) { return call("elimination", (Object) a); }
    /** elimination of one list of texts. */
    public static Res elimination(String[] a) { return call("elimination", (Object) a); }
    /** Export the content of a data base or a list of variables bd to a file that Excel can read. */
    public static Res expbd2csv(Object... args) { return call("expbd2csv", args); }
    /** expbd2csv of one matrix. */
    public static Res expbd2csv(double[][] a) { return call("expbd2csv", (Object) a); }
    /** expbd2csv of one list of texts. */
    public static Res expbd2csv(String[] a) { return call("expbd2csv", (Object) a); }
    /** Export the content of a data base or a list of variables bd to a file that Excel can read. */
    public static Res expbd2exc(Object... args) { return call("expbd2exc", args); }
    /** expbd2exc of one matrix. */
    public static Res expbd2exc(double[][] a) { return call("expbd2exc", (Object) a); }
    /** expbd2exc of one list of texts. */
    public static Res expbd2exc(String[] a) { return call("expbd2exc", (Object) a); }
    /** Export the content of a data base or a list of variables bd to a xls or xlxs Excel file. */
    public static Res expbd2xls(Object... args) { return call("expbd2xls", args); }
    /** expbd2xls of one matrix. */
    public static Res expbd2xls(double[][] a) { return call("expbd2xls", (Object) a); }
    /** expbd2xls of one list of texts. */
    public static Res expbd2xls(String[] a) { return call("expbd2xls", (Object) a); }
    /** From a table (implicitly of stats...) filled for some values for the # of observations, calculate the corresponding values for n observations. */
    public static Res extraptab(Object... args) { return call("extraptab", args); }
    /** extraptab of one matrix. */
    public static Res extraptab(double[][] a) { return call("extraptab", (Object) a); }
    /** extraptab of one list of texts. */
    public static Res extraptab(String[] a) { return call("extraptab", (Object) a); }
    /** In an equation where the coefficients are given by default (car1,...,carn) find the last coefficient in this equation and infer the names of the coefficients. */
    public static Res findcoef(Object... args) { return call("findcoef", args); }
    /** findcoef of one matrix. */
    public static Res findcoef(double[][] a) { return call("findcoef", (Object) a); }
    /** findcoef of one list of texts. */
    public static Res findcoef(String[] a) { return call("findcoef", (Object) a); }
    /** Dispatch the French public holidays according to the days of the week. */
    public static Res French_holi_inwd(Object... args) { return call("French_holi_inwd", args); }
    /** French_holi_inwd of one matrix. */
    public static Res French_holi_inwd(double[][] a) { return call("French_holi_inwd", (Object) a); }
    /** French_holi_inwd of one list of texts. */
    public static Res French_holi_inwd(String[] a) { return call("French_holi_inwd", (Object) a); }
    /** Make the fusion between the vectors of a list. */
    public static Res fuslist(Object... args) { return call("fuslist", args); }
    /** fuslist of one matrix. */
    public static Res fuslist(double[][] a) { return call("fuslist", (Object) a); }
    /** fuslist of one list of texts. */
    public static Res fuslist(String[] a) { return call("fuslist", (Object) a); }
    /** Makes the fusion of (n x1) vectors and sort them in increasing order. */
    public static Res fusvect(Object... args) { return call("fusvect", args); }
    /** fusvect of one matrix. */
    public static Res fusvect(double[][] a) { return call("fusvect", (Object) a); }
    /** fusvect of one list of texts. */
    public static Res fusvect(String[] a) { return call("fusvect", (Object) a); }
    /** Gets the name of the OS. */
    public static Res getconfig(Object... args) { return call("getconfig", args); }
    /** getconfig of one matrix. */
    public static Res getconfig(double[][] a) { return call("getconfig", (Object) a); }
    /** getconfig of one list of texts. */
    public static Res getconfig(String[] a) { return call("getconfig", (Object) a); }
    /** Importation of an excel file saved under csv format. */
    public static Res impexc2bd(Object... args) { return call("impexc2bd", args); }
    /** impexc2bd of one matrix. */
    public static Res impexc2bd(double[][] a) { return call("impexc2bd", (Object) a); }
    /** impexc2bd of one list of texts. */
    public static Res impexc2bd(String[] a) { return call("impexc2bd", (Object) a); }
    /** Download a file from internet. */
    public static Res internet2sci(Object... args) { return call("internet2sci", args); }
    /** internet2sci of one matrix. */
    public static Res internet2sci(double[][] a) { return call("internet2sci", (Object) a); }
    /** internet2sci of one list of texts. */
    public static Res internet2sci(String[] a) { return call("internet2sci", (Object) a); }
    /** A dummy function to mimic Gauss invpd simply returns the inverse, with no checking for positive definiteness. */
    public static Res invpd(Object... args) { return call("invpd", args); }
    /** invpd of one matrix. */
    public static Res invpd(double[][] a) { return call("invpd", (Object) a); }
    /** invpd of one list of texts. */
    public static Res invpd(String[] a) { return call("invpd", (Object) a); }
    /** Inverse of vech. */
    public static Res invvech(Object... args) { return call("invvech", args); }
    /** invvech of one matrix. */
    public static Res invvech(double[][] a) { return call("invvech", (Object) a); }
    /** invvech of one list of texts. */
    public static Res invvech(String[] a) { return call("invvech", (Object) a); }
    /** Check if a variable is empty. */
    public static Res is_empty(Object... args) { return call("is_empty", args); }
    /** is_empty of one matrix. */
    public static Res is_empty(double[][] a) { return call("is_empty", (Object) a); }
    /** is_empty of one list of texts. */
    public static Res is_empty(String[] a) { return call("is_empty", (Object) a); }
    /** Determines if argument x is scalar. */
    public static Res is_scalar(Object... args) { return call("is_scalar", args); }
    /** is_scalar of one matrix. */
    public static Res is_scalar(double[][] a) { return call("is_scalar", (Object) a); }
    /** is_scalar of one list of texts. */
    public static Res is_scalar(String[] a) { return call("is_scalar", (Object) a); }
    /** (similar to the one with the same name in portable troll) concatenate elements which can be strings or matrix of strings; when some arguments are vectors of string, then the function creates a string for each element .... */
    public static Res joinstr(Object... args) { return call("joinstr", args); }
    /** joinstr of one matrix. */
    public static Res joinstr(double[][] a) { return call("joinstr", (Object) a); }
    /** joinstr of one list of texts. */
    public static Res joinstr(String[] a) { return call("joinstr", (Object) a); }
    /** Generates lags and leads from a data matrix. */
    public static Res lag(Object... args) { return call("lag", args); }
    /** lag of one matrix. */
    public static Res lag(double[][] a) { return call("lag", (Object) a); }
    /** lag of one list of texts. */
    public static Res lag(String[] a) { return call("lag", (Object) a); }
    /** Estimate the long run variance of a stationary series (see Salani (1999), "Guide Pratique des Sries Stationnaires", Economie et Prvision, 137, 119-140. */
    public static Res longrun_variance(Object... args) { return call("longrun_variance", args); }
    /** longrun_variance of one matrix. */
    public static Res longrun_variance(double[][] a) { return call("longrun_variance", (Object) a); }
    /** longrun_variance of one list of texts. */
    public static Res longrun_variance(String[] a) { return call("longrun_variance", (Object) a); }
    /** Mimics gauss operation ./: perform matrix division even if matrices are not of the same dimension, but are row or column compatible. */
    public static Res matdiv(Object... args) { return call("matdiv", args); }
    /** matdiv of one matrix. */
    public static Res matdiv(double[][] a) { return call("matdiv", (Object) a); }
    /** matdiv of one list of texts. */
    public static Res matdiv(String[] a) { return call("matdiv", (Object) a); }
    /** Mimics gauss operation .*: perform matrix multiplication even if matrices are not of the same dimension, but are row or column compatible. */
    public static Res matmul(Object... args) { return call("matmul", args); }
    /** matmul of one matrix. */
    public static Res matmul(double[][] a) { return call("matmul", (Object) a); }
    /** matmul of one list of texts. */
    public static Res matmul(String[] a) { return call("matmul", (Object) a); }
    /** Function that mimics gauss function meanc: takes the mean of each column of a matrix and stores it in a column. */
    public static Res meanc(Object... args) { return call("meanc", args); }
    /** meanc of one matrix. */
    public static Res meanc(double[][] a) { return call("meanc", (Object) a); }
    /** meanc of one list of texts. */
    public static Res meanc(String[] a) { return call("meanc", (Object) a); }
    /** Function that mimics gauss function miss: converts to NA prespecified values in a matrix. */
    public static Res miss(Object... args) { return call("miss", args); }
    /** miss of one matrix. */
    public static Res miss(double[][] a) { return call("miss", (Object) a); }
    /** miss of one list of texts. */
    public static Res miss(String[] a) { return call("miss", (Object) a); }
    /** Function that mimics gauss function missrv: converts NA to prespecified values in a matrix. */
    public static Res missrv(Object... args) { return call("missrv", args); }
    /** missrv of one matrix. */
    public static Res missrv(double[][] a) { return call("missrv", (Object) a); }
    /** missrv of one list of texts. */
    public static Res missrv(String[] a) { return call("missrv", (Object) a); }
    /** Generate a matrix of n lags from a matrix (or vector) containing a set of vectors (For use in var routines). */
    public static Res mlag(Object... args) { return call("mlag", args); }
    /** mlag of one matrix. */
    public static Res mlag(double[][] a) { return call("mlag", (Object) a); }
    /** mlag of one list of texts. */
    public static Res mlag(String[] a) { return call("mlag", (Object) a); }
    /** Generate a matrix of n lags from a matrix (or vector) containing a set of vectors (For use in var routines). */
    public static Res mlag0(Object... args) { return call("mlag0", args); }
    /** mlag0 of one matrix. */
    public static Res mlag0(double[][] a) { return call("mlag0", (Object) a); }
    /** mlag0 of one list of texts. */
    public static Res mlag0(String[] a) { return call("mlag0", (Object) a); }
    /** Generates a matrix of n lags from a matrix (or vector) containing a set of vectors (For use in var routines). */
    public static Res mlagb(Object... args) { return call("mlagb", args); }
    /** mlagb of one matrix. */
    public static Res mlagb(double[][] a) { return call("mlagb", (Object) a); }
    /** mlagb of one list of texts. */
    public static Res mlagb(String[] a) { return call("mlagb", (Object) a); }
    /** Compute multivariate block-bootstrap. */
    public static Res mvblockboot(Object... args) { return call("mvblockboot", args); }
    /** mvblockboot of one matrix. */
    public static Res mvblockboot(double[][] a) { return call("mvblockboot", (Object) a); }
    /** mvblockboot of one list of texts. */
    public static Res mvblockboot(String[] a) { return call("mvblockboot", (Object) a); }
    /** Calculate the variance over non %nan values. */
    public static Res nanvar(Object... args) { return call("nanvar", args); }
    /** nanvar of one matrix. */
    public static Res nanvar(double[][] a) { return call("nanvar", (Object) a); }
    /** nanvar of one list of texts. */
    public static Res nanvar(String[] a) { return call("nanvar", (Object) a); }
    /** Calculates the number of a peculiar day (Monday, Tuesday...) of the week in selected months. */
    public static Res nb_days_permonth(Object... args) { return call("nb_days_permonth", args); }
    /** nb_days_permonth of one matrix. */
    public static Res nb_days_permonth(double[][] a) { return call("nb_days_permonth", (Object) a); }
    /** nb_days_permonth of one list of texts. */
    public static Res nb_days_permonth(String[] a) { return call("nb_days_permonth", (Object) a); }
    /** Perform the Newey_West variance estimator if no truncation lag (l) is provided by the user, then it is fixed at floor(5*nobs^0.25). */
    public static Res newey_west(Object... args) { return call("newey_west", args); }
    /** newey_west of one matrix. */
    public static Res newey_west(double[][] a) { return call("newey_west", (Object) a); }
    /** newey_west of one list of texts. */
    public static Res newey_west(String[] a) { return call("newey_west", (Object) a); }
    /** Function that mimics gauss function packr: deletes the rows of a matrix that contain any missing values. */
    public static Res packr(Object... args) { return call("packr", args); }
    /** packr of one matrix. */
    public static Res packr(double[][] a) { return call("packr", (Object) a); }
    /** packr of one list of texts. */
    public static Res packr(String[] a) { return call("packr", (Object) a); }
    /** Function that mimics gauss function polymult polymult = Scilab function convol ! (but with greater precision). */
    public static Res polymult(Object... args) { return call("polymult", args); }
    /** polymult of one matrix. */
    public static Res polymult(double[][] a) { return call("polymult", (Object) a); }
    /** polymult of one list of texts. */
    public static Res polymult(String[] a) { return call("polymult", (Object) a); }
    /** Produce an explanatory variables matrix containing a polynomial time-trend. */
    public static Res ptrend(Object... args) { return call("ptrend", args); }
    /** ptrend of one matrix. */
    public static Res ptrend(double[][] a) { return call("ptrend", (Object) a); }
    /** ptrend of one list of texts. */
    public static Res ptrend(String[] a) { return call("ptrend", (Object) a); }
    /** Importation of an excel file saved under csv format. */
    public static Res readxls2bd(Object... args) { return call("readxls2bd", args); }
    /** readxls2bd of one matrix. */
    public static Res readxls2bd(double[][] a) { return call("readxls2bd", (Object) a); }
    /** readxls2bd of one list of texts. */
    public static Res readxls2bd(String[] a) { return call("readxls2bd", (Object) a); }
    /** Read xls or xlsx files into Scilab. */
    public static Res readxlsx(Object... args) { return call("readxlsx", args); }
    /** readxlsx of one matrix. */
    public static Res readxlsx(double[][] a) { return call("readxlsx", (Object) a); }
    /** readxlsx of one list of texts. */
    public static Res readxlsx(String[] a) { return call("readxlsx", (Object) a); }
    /** Fills missing values (%nan) in an matrix using. */
    public static Res remNaNs_spline(Object... args) { return call("remNaNs_spline", args); }
    /** remNaNs_spline of one matrix. */
    public static Res remNaNs_spline(double[][] a) { return call("remNaNs_spline", (Object) a); }
    /** remNaNs_spline of one list of texts. */
    public static Res remNaNs_spline(String[] a) { return call("remNaNs_spline", (Object) a); }
    /** Mimics Matlab function repmat. */
    public static Res repmat(Object... args) { return call("repmat", args); }
    /** repmat of one matrix. */
    public static Res repmat(double[][] a) { return call("repmat", (Object) a); }
    /** repmat of one list of texts. */
    public static Res repmat(String[] a) { return call("repmat", (Object) a); }
    /** Function that mimics gauss function reshape. */
    public static Res reshape_gauss(Object... args) { return call("reshape_gauss", args); }
    /** reshape_gauss of one matrix. */
    public static Res reshape_gauss(double[][] a) { return call("reshape_gauss", (Object) a); }
    /** reshape_gauss of one list of texts. */
    public static Res reshape_gauss(String[] a) { return call("reshape_gauss", (Object) a); }
    /** Function that mimics gauss function rev: reverses the order of the rows of a matrix. */
    public static Res rev(Object... args) { return call("rev", args); }
    /** rev of one matrix. */
    public static Res rev(double[][] a) { return call("rev", (Object) a); }
    /** rev of one list of texts. */
    public static Res rev(String[] a) { return call("rev", (Object) a); }
    /** Return the # of columns in a matrix x. */
    public static Res rows(Object... args) { return call("rows", args); }
    /** rows of one matrix. */
    public static Res rows(double[][] a) { return call("rows", (Object) a); }
    /** rows of one list of texts. */
    public static Res rows(String[] a) { return call("rows", (Object) a); }
    /** Unzip a file from Scilab. */
    public static Res sci_unzip(Object... args) { return call("sci_unzip", args); }
    /** sci_unzip of one matrix. */
    public static Res sci_unzip(double[][] a) { return call("sci_unzip", (Object) a); }
    /** sci_unzip of one list of texts. */
    public static Res sci_unzip(String[] a) { return call("sci_unzip", (Object) a); }
    /** Find the indexes of the constant columns in a matrix. */
    public static Res search_cte(Object... args) { return call("search_cte", args); }
    /** search_cte of one matrix. */
    public static Res search_cte(double[][] a) { return call("search_cte", (Object) a); }
    /** search_cte of one list of texts. */
    public static Res search_cte(String[] a) { return call("search_cte", (Object) a); }
    /** Produce a sequence of values. */
    public static Res seqa(Object... args) { return call("seqa", args); }
    /** seqa of one matrix. */
    public static Res seqa(double[][] a) { return call("seqa", (Object) a); }
    /** seqa of one list of texts. */
    public static Res seqa(String[] a) { return call("seqa", (Object) a); }
    /** Mimics gauss shiftr function. */
    public static Res shiftr(Object... args) { return call("shiftr", args); }
    /** shiftr of one matrix. */
    public static Res shiftr(double[][] a) { return call("shiftr", (Object) a); }
    /** shiftr of one list of texts. */
    public static Res shiftr(String[] a) { return call("shiftr", (Object) a); }
    /** Function that mimics gauss function sortc: sorts a matrix according to the value of one of its columns. */
    public static Res sortc(Object... args) { return call("sortc", args); }
    /** sortc of one matrix. */
    public static Res sortc(double[][] a) { return call("sortc", (Object) a); }
    /** sortc of one list of texts. */
    public static Res sortc(String[] a) { return call("sortc", (Object) a); }
    /** Filter a series using a 15-term two-sided Spencer filter. */
    public static Res spencer(Object... args) { return call("spencer", args); }
    /** spencer of one matrix. */
    public static Res spencer(double[][] a) { return call("spencer", (Object) a); }
    /** spencer of one list of texts. */
    public static Res spencer(String[] a) { return call("spencer", (Object) a); }
    /** Function that mimics gauss function stdc: takes the standard deviations of each column of a matrix and stores them in a column. */
    public static Res stdc(Object... args) { return call("stdc", args); }
    /** stdc of one matrix. */
    public static Res stdc(double[][] a) { return call("stdc", (Object) a); }
    /** stdc of one list of texts. */
    public static Res stdc(String[] a) { return call("stdc", (Object) a); }
    /** Function that mimics matlab function str2mat: forms the string matrix. */
    public static Res str2mat(Object... args) { return call("str2mat", args); }
    /** str2mat of one matrix. */
    public static Res str2mat(double[][] a) { return call("str2mat", (Object) a); }
    /** str2mat of one list of texts. */
    public static Res str2mat(String[] a) { return call("str2mat", (Object) a); }
    /** Given a string 'xxx=yy1 sep ... sep yyn', define the vector ['yy1';...;'yyn']. */
    public static Res str2vec(Object... args) { return call("str2vec", args); }
    /** str2vec of one matrix. */
    public static Res str2vec(double[][] a) { return call("str2vec", (Object) a); }
    /** str2vec of one list of texts. */
    public static Res str2vec(String[] a) { return call("str2vec", (Object) a); }
    /** Susbititue obj2 to obj1 in string txt provided it is alone or preceded by one of the characters in vector before and followed by one of the characters in vector after. */
    public static Res strsubst_trueobj(Object... args) { return call("strsubst_trueobj", args); }
    /** strsubst_trueobj of one matrix. */
    public static Res strsubst_trueobj(double[][] a) { return call("strsubst_trueobj", (Object) a); }
    /** strsubst_trueobj of one list of texts. */
    public static Res strsubst_trueobj(String[] a) { return call("strsubst_trueobj", (Object) a); }
    /** If x is a vector, substract its mean and divide by its standard deviation. If x is a matrix, do the above for each column. */
    public static Res studentize(Object... args) { return call("studentize", args); }
    /** studentize of one matrix. */
    public static Res studentize(double[][] a) { return call("studentize", (Object) a); }
    /** studentize of one list of texts. */
    public static Res studentize(String[] a) { return call("studentize", (Object) a); }
    /** Produce matrix differences. */
    public static Res tdiff(Object... args) { return call("tdiff", args); }
    /** tdiff of one matrix. */
    public static Res tdiff(double[][] a) { return call("tdiff", (Object) a); }
    /** tdiff of one list of texts. */
    public static Res tdiff(String[] a) { return call("tdiff", (Object) a); }
    /** Differenciation and Box-Cox transformation. */
    public static Res transdif(Object... args) { return call("transdif", args); }
    /** transdif of one matrix. */
    public static Res transdif(double[][] a) { return call("transdif", (Object) a); }
    /** transdif of one list of texts. */
    public static Res transdif(String[] a) { return call("transdif", (Object) a); }
    /** Produce a vector equal to a time-trend with exponentiation p exponentiation p. */
    public static Res trend(Object... args) { return call("trend", args); }
    /** trend of one matrix. */
    public static Res trend(double[][] a) { return call("trend", (Object) a); }
    /** trend of one list of texts. */
    public static Res trend(String[] a) { return call("trend", (Object) a); }
    /** Return a matrix (or vector) x stripped of the specified rows. */
    public static Res trimr(Object... args) { return call("trimr", args); }
    /** trimr of one matrix. */
    public static Res trimr(double[][] a) { return call("trimr", (Object) a); }
    /** trimr of one list of texts. */
    public static Res trimr(String[] a) { return call("trimr", (Object) a); }
    /** This function removes the drift or a linear time trend from a time series using the formula drift = (x(T) - x(1)) / (T-1). */
    public static Res undrift(Object... args) { return call("undrift", args); }
    /** undrift of one matrix. */
    public static Res undrift(double[][] a) { return call("undrift", (Object) a); }
    /** undrift of one list of texts. */
    public static Res undrift(String[] a) { return call("undrift", (Object) a); }
    /** Uninstall grocer. */
    public static Res uninstall_grocer(Object... args) { return call("uninstall_grocer", args); }
    /** uninstall_grocer of one matrix. */
    public static Res uninstall_grocer(double[][] a) { return call("uninstall_grocer", (Object) a); }
    /** uninstall_grocer of one list of texts. */
    public static Res uninstall_grocer(String[] a) { return call("uninstall_grocer", (Object) a); }
    /** Transform a covariance matrix in a correlation matrix. */
    public static Res var2cor(Object... args) { return call("var2cor", args); }
    /** var2cor of one matrix. */
    public static Res var2cor(double[][] a) { return call("var2cor", (Object) a); }
    /** var2cor of one list of texts. */
    public static Res var2cor(String[] a) { return call("var2cor", (Object) a); }
    /** Calculate the variance-covariance matrix of z columns. */
    public static Res varcov0(Object... args) { return call("varcov0", args); }
    /** varcov0 of one matrix. */
    public static Res varcov0(double[][] a) { return call("varcov0", (Object) a); }
    /** varcov0 of one list of texts. */
    public static Res varcov0(String[] a) { return call("varcov0", (Object) a); }
    /** Create a column vector by stacking columns of x. */
    public static Res vec(Object... args) { return call("vec", args); }
    /** vec of one matrix. */
    public static Res vec(double[][] a) { return call("vec", (Object) a); }
    /** vec of one list of texts. */
    public static Res vec(String[] a) { return call("vec", (Object) a); }
    /** Transform a vector in its column form. */
    public static Res vec2col(Object... args) { return call("vec2col", args); }
    /** vec2col of one matrix. */
    public static Res vec2col(double[][] a) { return call("vec2col", (Object) a); }
    /** vec2col of one list of texts. */
    public static Res vec2col(String[] a) { return call("vec2col", (Object) a); }
    /** Transform a vector in its row form. */
    public static Res vec2row(Object... args) { return call("vec2row", args); }
    /** vec2row of one matrix. */
    public static Res vec2row(double[][] a) { return call("vec2row", (Object) a); }
    /** vec2row of one list of texts. */
    public static Res vec2row(String[] a) { return call("vec2row", (Object) a); }
    /** Create a column vector by stacking columns of x on and below the diagonal. */
    public static Res vech(Object... args) { return call("vech", args); }
    /** vech of one matrix. */
    public static Res vech(double[][] a) { return call("vech", (Object) a); }
    /** vech of one list of texts. */
    public static Res vech(String[] a) { return call("vech", (Object) a); }
    /** Mimics gauss function vech, that a creates a column vector by stacking columns of x on and below the diagonal. Note that the conventions are not the same as for grocer function vech. */
    public static Res vech_gauss(Object... args) { return call("vech_gauss", args); }
    /** vech_gauss of one matrix. */
    public static Res vech_gauss(double[][] a) { return call("vech_gauss", (Object) a); }
    /** vech_gauss of one list of texts. */
    public static Res vech_gauss(String[] a) { return call("vech_gauss", (Object) a); }
    /** Creates a column vector by stacking rows of x. */
    public static Res vecr(Object... args) { return call("vecr", args); }
    /** vecr of one matrix. */
    public static Res vecr(double[][] a) { return call("vecr", (Object) a); }
    /** vecr of one list of texts. */
    public static Res vecr(String[] a) { return call("vecr", (Object) a); }
    /** Mimics gauss function xpnd. */
    public static Res xpnd1(Object... args) { return call("xpnd1", args); }
    /** xpnd1 of one matrix. */
    public static Res xpnd1(double[][] a) { return call("xpnd1", (Object) a); }
    /** xpnd1 of one list of texts. */
    public static Res xpnd1(String[] a) { return call("xpnd1", (Object) a); }
    /** Sets the bounds of a regression. */
    public static Res bounds(Object... args) { return call("bounds", args); }
    /** bounds of one matrix. */
    public static Res bounds(double[][] a) { return call("bounds", (Object) a); }
    /** bounds of one list of texts. */
    public static Res bounds(String[] a) { return call("bounds", (Object) a); }
    /** Splits the list l1 in 2 lists containing the elements that do (l3) or do not (l1) verify the conditions contained in list l2. */
    public static Res explolist(Object... args) { return call("explolist", args); }
    /** explolist of one matrix. */
    public static Res explolist(double[][] a) { return call("explolist", (Object) a); }
    /** explolist of one list of texts. */
    public static Res explolist(String[] a) { return call("explolist", (Object) a); }
    /** Explode n lists of variables into matrices, names and define corresponding bounds. */
    public static Res explon(Object... args) { return call("explon", args); }
    /** explon of one matrix. */
    public static Res explon(double[][] a) { return call("explon", (Object) a); }
    /** explon of one list of texts. */
    public static Res explon(String[] a) { return call("explon", (Object) a); }
    /** Explode several variables into matrices, names and define corresponding bounds. */
    public static Res explone(Object... args) { return call("explone", args); }
    /** explone of one matrix. */
    public static Res explone(double[][] a) { return call("explone", (Object) a); }
    /** explone of one list of texts. */
    public static Res explone(String[] a) { return call("explone", (Object) a); }
    /** From a list of ts find the greatest time span over which the series are simultaneously defined and non NA and store in a vector the corresponding values. */
    public static Res explots(Object... args) { return call("explots", args); }
    /** explots of one matrix. */
    public static Res explots(double[][] a) { return call("explots", (Object) a); }
    /** explots of one list of texts. */
    public static Res explots(String[] a) { return call("explots", (Object) a); }
    /** Explode endogenous and exogenous variables into matrices, names and define corresponding bounds. */
    public static Res explouniv(Object... args) { return call("explouniv", args); }
    /** explouniv of one matrix. */
    public static Res explouniv(double[][] a) { return call("explouniv", (Object) a); }
    /** explouniv of one list of texts. */
    public static Res explouniv(String[] a) { return call("explouniv", (Object) a); }
    /** From a list of series retrieve their names or give them names if they don't have (when an element is not string), store the ts in a list, store the values of the vectors and matrices in a unique matrix, store the inde.... */
    public static Res explovars(Object... args) { return call("explovars", args); }
    /** explovars of one matrix. */
    public static Res explovars(double[][] a) { return call("explovars", (Object) a); }
    /** explovars of one list of texts. */
    public static Res explovars(String[] a) { return call("explovars", (Object) a); }
    /** Lag bounds in a regression. */
    public static Res lagbounds(Object... args) { return call("lagbounds", args); }
    /** lagbounds of one matrix. */
    public static Res lagbounds(double[][] a) { return call("lagbounds", (Object) a); }
    /** lagbounds of one list of texts. */
    public static Res lagbounds(String[] a) { return call("lagbounds", (Object) a); }
    /** Transform into a ts an object in a results tlist according to the bounds saved in the tlist. */
    public static Res res2ts(Object... args) { return call("res2ts", args); }
    /** res2ts of one matrix. */
    public static Res res2ts(double[][] a) { return call("res2ts", (Object) a); }
    /** res2ts of one list of texts. */
    public static Res res2ts(String[] a) { return call("res2ts", (Object) a); }
    /** Computes finite symmetric difference Hessian. */
    public static Res hessian(Object... args) { return call("hessian", args); }
    /** Maximize a (log likelihood) function. */
    public static Res maxlik(Object... args) { return call("maxlik", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by Grau-Sanchez, Grau and Noguera "On the computational efficiency index and some iterative methods for solving systems of nonlinear equations".... */
    public static Res newton_GGN11(Object... args) { return call("newton_GGN11", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by Grau-Sanchez, Grau and Noguera "On the computational efficiency index and some iterative methods for solving systems of nonlinear equations".... */
    public static Res newton_GGN11_sp(Object... args) { return call("newton_GGN11_sp", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by Ullah in his thesis "Numerical Iterative Methods For Nonlinear Problems", p. 37. */
    public static Res newton_U15(Object... args) { return call("newton_U15", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by Ullah in his thesis "Numerical Iterative Methods For Nonlinear Problems", p. 37 Adpated to a problem when the Jacobian is sparse. */
    public static Res newton_U15_sp(Object... args) { return call("newton_U15_sp", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by X. Wang, J. Kou and C. Gu( 2011), Semilocal convergence of a sixth-order Jarrat method in Banach spaces, Numer. Algorithms, 57, 441456. */
    public static Res newton_WKG11(Object... args) { return call("newton_WKG11", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by X. Wang, J. Kou and C. Gu( 2011), Semilocal convergence of a sixth-order Jarrat method in Banach spaces, Numer. Algorithms, 57, 441456. Adpa.... */
    public static Res newton_WKG11_sp(Object... args) { return call("newton_WKG11_sp", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by X. Y. Xiao and H. W. Yin, Increasing the order of convergence for iterative methods to solve nonlinear systems, Calcolo. A, Quarterly on Num.... */
    public static Res newton_XY16(Object... args) { return call("newton_XY16", args); }
    /** Find the 0 of an equation using the variant of the Newton method provided by X. Y. Xiao and H. W. Yin, Increasing the order of convergence for iterative methods to solve nonlinear systems, Calcolo. A, Quarterly on Num.... */
    public static Res newton_XY16_sp(Object... args) { return call("newton_XY16_sp", args); }
    /** Calculate a numerical derivative of function namefunc at point param. */
    public static Res numz0(Object... args) { return call("numz0", args); }
    /** Grocer optimization function. */
    public static Res optimg(Object... args) { return call("optimg", args); }
    /** Evaluate minus the gradient of the log-likelihood for ols model with AR1 errors. */
    public static Res ar1_grad(Object... args) { return call("ar1_grad", args); }
    /** Evaluate ols model with AR1 errors log-likelihood. */
    public static Res ar1_like(Object... args) { return call("ar1_like", args); }
    /** Save into the database functions.dat a string vector of functions and a string of the inverse of these functions. */
    public static Res define_func2inv(Object... args) { return call("define_func2inv", args); }
    /** define_func2inv of one matrix. */
    public static Res define_func2inv(double[][] a) { return call("define_func2inv", (Object) a); }
    /** define_func2inv of one list of texts. */
    public static Res define_func2inv(String[] a) { return call("define_func2inv", (Object) a); }
    /** Performs a linear Deming regression to find the linear coefficients: y = b(1) + b(2)*x under the assumptions that x and y *both* contain measurement error with measurement error variance related as lambda = sigma2_y/s.... */
    public static Res deming(Object... args) { return call("deming", args); }
    /** Performs a linear Deming regression to find the linear coefficients: y = b(1) + b(2)*x under the assumptions that x and y *both* contain measurement error with measurement error variance related as lambda = sigma2_y/s.... */
    public static Res deming1(Object... args) { return call("deming1", args); }
    /** Provides a dynamic forecast from an equation estimated by ols(), hwhite(), olst(), lad(),. */
    public static Res dynfore(Object... args) { return call("dynfore", args); }
    /** Generalized least-squares regression. */
    public static Res gls(Object... args) { return call("gls", args); }
    /** Generalized least-squares regression when variables looks like in the textbook. */
    public static Res gls1(Object... args) { return call("gls1", args); }
    /** Computes White's adjusted heteroscedastic consistent Least-squares Regression. */
    public static Res hwhite(Object... args) { return call("hwhite", args); }
    /** Computes White's adjusted heteroscedastic consistent Least-squares Regression for equations of a model. */
    public static Res hwhitemod(Object... args) { return call("hwhitemod", args); }
    /** Provide inversion of the matrix (x'x) using the QR decomposition. */
    public static Res invxpx(Object... args) { return call("invxpx", args); }
    /** Compute instrumental variables estimation for a single equation. */
    public static Res iv(Object... args) { return call("iv", args); }
    /** Compute instrumental variables estimation when all variables are in vector or matrix form. */
    public static Res iv1(Object... args) { return call("iv1", args); }
    /** Estimate with instrumental variables an equation of a model. */
    public static Res ivmod(Object... args) { return call("ivmod", args); }
    /** Performs least absolute deviations regression. */
    public static Res lad(Object... args) { return call("lad", args); }
    /** Performs least absolute deviations regression. */
    public static Res lad1(Object... args) { return call("lad1", args); }
    /** Compute least absolute deviations regression for equations of a model. */
    public static Res ladmod(Object... args) { return call("ladmod", args); }
    /** Computes x'*u*u'*x References: H. White 1980, Econometrica Vol. 48 pp. 818-838. */
    public static Res mcov(Object... args) { return call("mcov", args); }
    /** Non linear least-squares regression. */
    public static Res nls(Object... args) { return call("nls", args); }
    /** Estimate by non-linear least squares an equation of a model. */
    public static Res nlsmod(Object... args) { return call("nlsmod", args); }
    /** Computes Newey-West's adjusted heteroskedastic and autocorrelation consistent (HAC) Least-squares Regression. */
    public static Res nwest(Object... args) { return call("nwest", args); }
    /** Computes Newey-West's adjusted heteroskedastic and autocorrelation consistent (HAC) Least-squares Regression. */
    public static Res nwest1(Object... args) { return call("nwest1", args); }
    /** Computes Newey-West's adjusted heteroskedastic and autocorrelation consistent (HAC) Least-squares Regression for equations of a model. */
    public static Res nwestmod(Object... args) { return call("nwestmod", args); }
    /** The most general function performing least-squares regression. */
    public static Res ols(Object... args) { return call("ols", args); }
    /** The most basic least-squares regression: provides only bhat and the inverse of matrix x'*x. */
    public static Res ols0(Object... args) { return call("ols0", args); }
    /** One of the numerous functions performing ordinary least squares: this one assumes that x et y are already a matrix and a vector and does not provide DW, R statistics. */
    public static Res ols1(Object... args) { return call("ols1", args); }
    /** Least-squares regression when variables looks like in the textbook more efficient than ols (but less user-friendly). */
    public static Res ols2(Object... args) { return call("ols2", args); }
    /** Least-squarols regrolssion with constraint Rb= r when variables look like in the textbook more efficient than ols (but less user-friendly). */
    public static Res ols2_cons(Object... args) { return call("ols2_cons", args); }
    /** Perform constrained least-squares regression when the constraints take the form: Rb = r. */
    public static Res ols_cons(Object... args) { return call("ols_cons", args); }
    /** Computes maximum likelihood ols regression for AR1 errors. */
    public static Res olsar1(Object... args) { return call("olsar1", args); }
    /** Computes maximum likelihood ols regression for AR1 errors. */
    public static Res olsar1_1(Object... args) { return call("olsar1_1", args); }
    /** Perform the estimation of an ols model with arma errors. */
    public static Res olsarma(Object... args) { return call("olsarma", args); }
    /** Perform the estimation of ols model with arma errores. */
    public static Res olsarma1(Object... args) { return call("olsarma1", args); }
    /** Perform the estimation of an ols model with arma errors for an equation in a model. */
    public static Res olsarmamod(Object... args) { return call("olsarmamod", args); }
    /** Compute Cochrane-Orcutt ols Regression for AR1 errors. */
    public static Res olsc(Object... args) { return call("olsc", args); }
    /** Compute Cochrane-Orcutt ols Regression for AR1 errors; low level function where variables are already in a matrix form; only the final rho, beta and their successive values are provided. */
    public static Res olsc0(Object... args) { return call("olsc0", args); }
    /** Compute Cochrane-Orcutt ols Regression for AR1 errors; low level function where variables are already in a matrix form. */
    public static Res olsc1(Object... args) { return call("olsc1", args); }
    /** Compute Cochrane-Orcutt ols Regression for AR1 errors for equations of a model. */
    public static Res olscmod(Object... args) { return call("olscmod", args); }
    /** Estimate by ols equations of a model. */
    public static Res olsmod(Object... args) { return call("olsmod", args); }
    /** Perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called xi by D.F. Hendry.... */
    public static Res olspec(Object... args) { return call("olspec", args); }
    /** Perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called xi by D.F. Hendry.... */
    public static Res olspec1(Object... args) { return call("olspec1", args); }
    /** Perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called xi by D.F. Hendry.... */
    public static Res olspecmod(Object... args) { return call("olspecmod", args); }
    /** Ols with t-distributed errors. */
    public static Res olst(Object... args) { return call("olst", args); }
    /** Ols with t-distributed errors. */
    public static Res olst1(Object... args) { return call("olst1", args); }
    /** Estimate by ols with t-distributed errors equations of a model. */
    public static Res olstmod(Object... args) { return call("olstmod", args); }
    /** Perform quantile regression. */
    public static Res qreg(Object... args) { return call("qreg", args); }
    /** Provides quantile regression on matrices. */
    public static Res qreg1(Object... args) { return call("qreg1", args); }
    /** Computes Hoerl-Kennard Ridge Regression. */
    public static Res ridge(Object... args) { return call("ridge", args); }
    /** Computes Hoerl-Kennard Ridge Regression. */
    public static Res ridge1(Object... args) { return call("ridge1", args); }
    /** Computes Hoerl-Kennard Ridge Regression for equations of a model. */
    public static Res ridgemod(Object... args) { return call("ridgemod", args); }
    /** Robust regression using iteratively reweighted least-squares. */
    public static Res robust(Object... args) { return call("robust", args); }
    /** Computes rolling/recursive regression and performs h-step ahead forecasts. */
    public static Res rolreg(Object... args) { return call("rolreg", args); }
    /** Provides a static forecast from an equation estimated by ols(), hwhite(), olst(), lad(),. */
    public static Res statfore(Object... args) { return call("statfore", args); }
    /** Computes Theil-Goldberger mixed estimator y = X B + E, E = N(0,sige*IN) c = R B + U, U = N(0,v). */
    public static Res theil(Object... args) { return call("theil", args); }
    /** Computes Theil-Goldberger mixed estimator y = X B + E, E = N(0,sige*IN) c = R B + U, U = N(0,v). */
    public static Res theil1(Object... args) { return call("theil1", args); }
    /** Perform the Andrews and Andrews and Ploberger stability tests, with asymptotic and bootstrapped p-values. */
    public static Res AndPlob(Object... args) { return call("AndPlob", args); }
    /** Computes a test for ARCH(p). */
    public static Res archz(Object... args) { return call("archz", args); }
    /** Computes a test for ARCH(p). */
    public static Res archz0(Object... args) { return call("archz0", args); }
    /** Lagrange multiplier autocorrelation test. */
    public static Res arlm(Object... args) { return call("arlm", args); }
    /** LM test of autocorrelation. */
    public static Res arlm0(Object... args) { return call("arlm0", args); }
    /** LM multivariate test of autocorrelation. */
    public static Res arlm0_multi(Object... args) { return call("arlm0_multi", args); }
    /** Computes and prints BKW colinearity variance-decomposition proportions matrix. */
    public static Res bkw(Object... args) { return call("bkw", args); }
    /** Computes and prints BKW colinearity variance-decomposition proportions matrix. */
    public static Res bkw_scale(Object... args) { return call("bkw_scale", args); }
    /** Computes BKW COND index of a x matrix (with variables studentized to achieve invariance with respect to their scale). */
    public static Res bkwols(Object... args) { return call("bkwols", args); }
    /** Breusch and Pagan heteroskedasticity test. */
    public static Res bpagan(Object... args) { return call("bpagan", args); }
    /** Breusch and Pagan heteroscedasticity test low level command: assumes that the x variables, including the constant, have already been stacked in matrix x2. */
    public static Res bpagan0(Object... args) { return call("bpagan0", args); }
    /** Provides the classical Chow test. */
    public static Res chowtest(Object... args) { return call("chowtest", args); }
    /** Provides the classical Chow test without printing its results, nor storing them in a tlist (see Chowtest()). */
    public static Res chowtest0(Object... args) { return call("chowtest0", args); }
    /** Compute Clark and West test of forecast accuracy between nested models with the test of of martingal difference hypothesis as a special case. */
    public static Res clwest(Object... args) { return call("clwest", args); }
    /** Compute backward cusum and cusum-squares test and plots the tests values along with their 5% confidence bands. */
    public static Res cusumb(Object... args) { return call("cusumb", args); }
    /** Compute cusum and cusum-squares test and plots the tests values along with their 5% confidence bands. */
    public static Res cusumf(Object... args) { return call("cusumf", args); }
    /** Give the 1%,5% and 10% stat level of the cusum- squared statistics. */
    public static Res cusumsq_tab(Object... args) { return call("cusumsq_tab", args); }
    /** Compute test of accuracy of forecast of direction of change. */
    public static Res dchange(Object... args) { return call("dchange", args); }
    /** Presents basic statistics on a variable. */
    public static Res des_stat(Object... args) { return call("des_stat", args); }
    /** Computes BKW (influential observation diagnostics) dfbetas, dffits, hat-matrix, studentized residuals. */
    public static Res dfbeta(Object... args) { return call("dfbeta", args); }
    /** Compute Diebold and Mariano test for predictive accuracy while allowing for small sample correction as proposed by Harvey et al. */
    public static Res diebmar(Object... args) { return call("diebmar", args); }
    /** "omnibus" normality test. */
    public static Res doornhans(Object... args) { return call("doornhans", args); }
    /** "omnibus" normality test. */
    public static Res doornhans0(Object... args) { return call("doornhans0", args); }
    /** Provides the value of the Xi hetero test and its significance level. */
    public static Res hetero_sq(Object... args) { return call("hetero_sq", args); }
    /** Provides the value of the Xi hetero test and its significance level. */
    public static Res hetero_sq0(Object... args) { return call("hetero_sq0", args); }
    /** LM multivariate test of heteroskedasticity. */
    public static Res hetero_sq0_multi(Object... args) { return call("hetero_sq0_multi", args); }
    /** Jarque and Bera normality test. */
    public static Res jbnorm(Object... args) { return call("jbnorm", args); }
    /** Jarque and Bera normality test. */
    public static Res jbnorm0(Object... args) { return call("jbnorm0", args); }
    /** Jarque and Bera normality test for a vector. */
    public static Res jbnorm_var1(Object... args) { return call("jbnorm_var1", args); }
    /** Computes the Li-Mac Leod Q test of squared autocorrelations for a vector or the residuals of a tlist. */
    public static Res li_mcleod(Object... args) { return call("li_mcleod", args); }
    /** Computes the Ljung-Box Q test of autocorrelation for a vector or the residuals of a results tlist. */
    public static Res ljungbox(Object... args) { return call("ljungbox", args); }
    /** Performs out-of-sample predictive failure test. */
    public static Res predfail(Object... args) { return call("predfail", args); }
    /** Chow "predictive failure" test. */
    public static Res predfailin(Object... args) { return call("predfailin", args); }
    /** Chow "predictive failure" test. */
    public static Res predfailin0(Object... args) { return call("predfailin0", args); }
    /** Compute recursive residuals. */
    public static Res recresid(Object... args) { return call("recresid", args); }
    /** Estimate the reliability of the variables in a regression. */
    public static Res reliability(Object... args) { return call("reliability", args); }
    /** Ramsay (1969) linearity test. */
    public static Res reset(Object... args) { return call("reset", args); }
    /** Ramsey (1969) linearity test. */
    public static Res reset0(Object... args) { return call("reset0", args); }
    /** Computes Wald Chi-squared test for linear constraints on parameters. */
    public static Res waldchi(Object... args) { return call("waldchi", args); }
    /** Computes Wald F-test for two regressions. */
    public static Res waldf(Object... args) { return call("waldf", args); }
    /** Computes Wald F-test for two regressions. */
    public static Res waldf0(Object... args) { return call("waldf0", args); }
    /** White heteroskedasticity test. */
    public static Res white(Object... args) { return call("white", args); }
    /** Provides the value of the White test and its significance level. */
    public static Res white0(Object... args) { return call("white0", args); }
    /** Carry out augmented Dickey-Fuller tests on a time-series vector. */
    public static Res adf(Object... args) { return call("adf", args); }
    /** Compute augmented Dickey-Fuller statistic for residuals from a cointegrating regression, allowing for deterministic polynomial trends. */
    public static Res cadf(Object... args) { return call("cadf", args); }
    /** Computes critical values and p-values using the response surfaces in Ericsson and MacKinnon (1999) as implemented in the program ECMtest.xls (version 1.0). */
    public static Res critecm(Object... args) { return call("critecm", args); }
    /** Carry out Elliott-Rothenberg-Stock (ERS) test on a time-series vector. */
    public static Res ers(Object... args) { return call("ers", args); }
    /** Performs the KPSS test. */
    public static Res kpss(Object... args) { return call("kpss", args); }
    /** Error correction test for cointegration. */
    public static Res olsecm(Object... args) { return call("olsecm", args); }
    /** Compute Phillips-Perron test of a unit root hypothesis based on a Dickey-Fuller/Augmented Dickey-Fuller regression. */
    public static Res phil_perr(Object... args) { return call("phil_perr", args); }
    /** Return critical values for the Zt statistic used in cadf(). */
    public static Res rztcrit(Object... args) { return call("rztcrit", args); }
    /** Computes Schmidt-Phillips test. */
    public static Res schmiphi(Object... args) { return call("schmiphi", args); }
    /** Compute Schmidt-Phillips critical values. */
    public static Res schmiphi_tab(Object... args) { return call("schmiphi_tab", args); }
    /** Find critical values for Johansen maximum eigenvalue statistic. */
    public static Res c_sja(Object... args) { return call("c_sja", args); }
    /** Find critical values for Johansen trace statistic. */
    public static Res c_sjt(Object... args) { return call("c_sjt", args); }
    /** Perform Johansen cointegration tests. */
    public static Res johansen(Object... args) { return call("johansen", args); }
    /** In the Johansen procedure, impose and test restrictions on the cointegration relations (beta coefficients). */
    public static Res johansen_beta_part(Object... args) { return call("johansen_beta_part", args); }
    /** In the Johansen procedure, impose and test common restrictions on the cointegration relations (beta coefficients). */
    public static Res johansen_common_beta(Object... args) { return call("johansen_common_beta", args); }
    /** Calculate eigen values of a johansen procdure. */
    public static Res johansen_eigen(Object... args) { return call("johansen_eigen", args); }
    /** In the Johansen procedure, impose and test that some columns of the alpha coefficients (the error corrections) are known. */
    public static Res johansen_known_alpha(Object... args) { return call("johansen_known_alpha", args); }
    /** In the Johansen procedure, impose and test some of the cointegration relations (beta coefficients). */
    public static Res johansen_known_beta(Object... args) { return call("johansen_known_beta", args); }
    /** Normalize the eigen vector and error correction term from a johansen estimation. */
    public static Res johansen_normalize(Object... args) { return call("johansen_normalize", args); }
    /** In the Johansen procedure, test that an exogenous variable has been correctly included in the cointegrating vectors. */
    public static Res johansen_test_exo_lt(Object... args) { return call("johansen_test_exo_lt", args); }
    /** In the Johansen procedure, test the long run weak exogenity of a subset of variables. */
    public static Res johansen_test_lr_weakexo(Object... args) { return call("johansen_test_lr_weakexo", args); }
    /** Transforms a list of strings into the column vector equal to the evaluation of the list of equations contained in grocer_listeq at point grocer_a. */
    public static Res eq2xcol(Object... args) { return call("eq2xcol", args); }
    /** Recovers from an equation the name of the endogenous variable, the indexes of the coefficients (in a vector) and the names of the exogenous variables (also in a vector). */
    public static Res eqlist(Object... args) { return call("eqlist", args); }
    /** Retrieve from the equations the list of endogenous, exogenous and instruments for a Two-Stage or Three-Stage Least-squares Regression. */
    public static Res exploeqs(Object... args) { return call("exploeqs", args); }
    /** From a series of equations retrieve the matrix of exogenous variables, taking into acount the constraints (if any) imposed on the coefficients; the equations must be linear in the coefficients. */
    public static Res explosys(Object... args) { return call("explosys", args); }
    /** Provide Zellner Seemingly Unrelated Regression. */
    public static Res sur(Object... args) { return call("sur", args); }
    /** Estimate by ols equations of a model. */
    public static Res surmod(Object... args) { return call("surmod", args); }
    /** Explode a list of equations into the lists of variables, coefficients, their index in each equation, value of endogenous variables, name of exogenous variables and, if necessary, updates the bounds. */
    public static Res syslist(Object... args) { return call("syslist", args); }
    /** Computes Three-Stage Least-squares Regression. */
    public static Res threesls(Object... args) { return call("threesls", args); }
    /** Computes Two-Stage Least-squares Regression. */
    public static Res twosls(Object... args) { return call("twosls", args); }
    /** Performs bayesian error correction model estimation. */
    public static Res becm(Object... args) { return call("becm", args); }
    /** Performs a Bayesian vector autoregression of order grocer_nlag. */
    public static Res bvar(Object... args) { return call("bvar", args); }
    /** Performs a Bayesian vector autoregression of order nlag. */
    public static Res bvar1(Object... args) { return call("bvar1", args); }
    /** Performs error correction model estimation. */
    public static Res ecm(Object... args) { return call("ecm", args); }
    /** TVP-VAR Time varying structural VAR with heteroskedastic covariance matrix. ************************************************************ The model is:. */
    public static Res Hetero_TVP_VAR(Object... args) { return call("Hetero_TVP_VAR", args); }
    /** TVP-VAR Time varying structural VAR with heteroskedastic covariance matrix. ************************************************************ The model is:. */
    public static Res Hetero_TVP_VAR1(Object... args) { return call("Hetero_TVP_VAR1", args); }
    /** Impulse response function for a Time varying structural VAR with with heteroskedastic covariance matrix. */
    public static Res Hetero_TVP_VAR_irf(Object... args) { return call("Hetero_TVP_VAR_irf", args); }
    /** Plots the time-varying standard deviations of residuals from a TVP VAR estimation. */
    public static Res Hetero_TVP_VAR_stdresid(Object... args) { return call("Hetero_TVP_VAR_stdresid", args); }
    /** Calculates Impulse Response Function for VAR. */
    public static Res irf(Object... args) { return call("irf", args); }
    /** Calculates Impulse Response Function for VAR (low level function). */
    public static Res irf0(Object... args) { return call("irf0", args); }
    /** Calculates standard error of Impulse Response Function for VAR by means of the asymptotic formula. */
    public static Res irf_asy(Object... args) { return call("irf_asy", args); }
    /** Calculates standard error of Impulse Response Function for VAR by means of bootstrapping. */
    public static Res irf_bs(Object... args) { return call("irf_bs", args); }
    /** Calculates Impulse Response Function for rolling VAR. */
    public static Res rolirf(Object... args) { return call("rolirf", args); }
    /** Computes rolling VAR. */
    public static Res rolvar(Object... args) { return call("rolvar", args); }
    /** Perform Granger (non-)causality tests for a rolling VAR. */
    public static Res rolvar_granger(Object... args) { return call("rolvar_granger", args); }
    /** Determines bvar() function scaling factor using a univariate AR model (called by bvar1() only). */
    public static Res scstd(Object... args) { return call("scstd", args); }
    /** Switch from a VAR estimated in reduced form to a sttuctural VAR, such as: B*u=A*eps with: * u = (correlated) residuals from the reduced form * eps = (uncorrelated) structural residuals. */
    public static Res svar(Object... args) { return call("svar", args); }
    /** Switch from a VAR estimated in reduced form to a structural VAR, such as: B*u=A*eps with: * u = (correlated) residuals from the reduced form * eps = (uncorrelated) structural residuals. */
    public static Res svar1(Object... args) { return call("svar1", args); }
    /** Do Theil-Goldberger for bvar model (called by bvar.sci). */
    public static Res theilbv(Object... args) { return call("theilbv", args); }
    /** Computes MCMC convergence diagnostics for some type of results (At, Bt, S, Q, W or Htstd) from a tvp-var results. */
    public static Res tvpvar_diagnos(Object... args) { return call("tvpvar_diagnos", args); }
    /** Computes MCMC convergence diagnostics for some type of results (At, Bt, S, Q, W or Htstd) from a tvp-var results. */
    public static Res tvpvar_diagnos_all(Object... args) { return call("tvpvar_diagnos_all", args); }
    /** Prints the results of tvp_var diagnostics for matrices Q, S, W and Sigma(t) and plots the corresponding results. */
    public static Res tvpvar_diagnos_hyperp(Object... args) { return call("tvpvar_diagnos_hyperp", args); }
    /** From broad parameters entered by the user, provide the prior tlist needed by fucntion Hetero_TVP_VAR function. */
    public static Res tvpvar_prior0(Object... args) { return call("tvpvar_prior0", args); }
    /** Performs vector autogressive estimation. */
    public static Res VAR(Object... args) { return call("VAR", args); }
    /** Performs vector autogressive estimation. */
    public static Res var1(Object... args) { return call("var1", args); }
    /** Performs vector autogressive estimation and returns only residuals. */
    public static Res vare(Object... args) { return call("vare", args); }
    /** Performs forecasting by the mean of a vector autogressive estimation. */
    public static Res varf(Object... args) { return call("varf", args); }
    /** Perform Granger (non-)causality tests for a VAR. */
    public static Res vargranger(Object... args) { return call("vargranger", args); }
    /** Perform the estimation of a VAR models with factors as exogenous variables The model is: Y_t = sum{i=1:p}{A_i*Y_{t-i}}+sum{j=1:k}{lambda_j*F_t}+ui_t ARF(L)*F_t = MAF(L)*e_t. */
    public static Res varwithfac(Object... args) { return call("varwithfac", args); }
    /** Find sample autocorrelation coefficients. */
    public static Res acf(Object... args) { return call("acf", args); }
    /** Explodes a Varmax model for estimation uses The input arguments corresponding to the model: (I + AR1B + ... +ARpB^p)(I + ARS1B^s + ... + ARSpsB^pss) y(t) = (G0 + G1B + ... + GtB^l) u(t) + (I + MA1B + ... + MAqB^q)(I +.... */
    public static Res arma2param(Object... args) { return call("arma2param", args); }
    /** Computes the partial derivatives of the matrices in reduced form of a VARMAX model with respect to i-th parameter of the theta vector. */
    public static Res arma_dv(Object... args) { return call("arma_dv", args); }
    /** Calculates a 2 sided k-period centered moving average. */
    public static Res mak(Object... args) { return call("mak", args); }
    /** Calculates a 2 sided k-period centered moving average. */
    public static Res makts(Object... args) { return call("makts", args); }
    /** Calculates a 1 sided k-period moving average. */
    public static Res maok(Object... args) { return call("maok", args); }
    /** Calculates a 1 sided k-period moving average. */
    public static Res maokts(Object... args) { return call("maokts", args); }
    /** Find sample partial autocorrelation coefficients. */
    public static Res pacf(Object... args) { return call("pacf", args); }
    /** Recovers the matrices of an ARMA process from the values of the estimated parameters. */
    public static Res theta2arm2(Object... args) { return call("theta2arm2", args); }
    /** Converts a VARMA model to reduced form VARMAX notation. The input arguments corresponding to the model: (I + AR1B + ... +ARpB^p)(I + ARS1B^s + ... + ARSpsB^pss) y(t) = (G0 + G1B + ... + GtB^l) u(t) + (I + MA1B + ... +.... */
    public static Res theta2arma(Object... args) { return call("theta2arma", args); }
    /** Reverses roots lower than 1 in a L polynom and calculates the correction to apply to the variance of residuals. */
    public static Res transf_roots(Object... args) { return call("transf_roots", args); }
    /** Estimate a VARMA model using E4 functions the ARMA model has the following form: AR(L)*ARS(L^s) y = MA(L)*MAS(L^s) e [+G(L)X] where L is the lag operator, X is an optional vector of exogenous variables. */
    public static Res varma(Object... args) { return call("varma", args); }
    /** Performs forecasting from a VARMA model. */
    public static Res varmaf(Object... args) { return call("varmaf", args); }
    /** Regression estimation with garch(p,q) errors y(t) = X(t)*b + e(t), e(t) = N(0,h(t)) h(t) = a0 + ar(1)*h(t-1) + ... + ar(p)*h(t-p) + ma(1)*e(t-1)^2 + ... + ma(q)*e(t-q)^2. */
    public static Res garch(Object... args) { return call("garch", args); }
    /** Gradient for garch model. */
    public static Res garch_grad(Object... args) { return call("garch_grad", args); }
    /** Gradient for garch model. */
    public static Res garch_grad2(Object... args) { return call("garch_grad2", args); }
    /** Log likelihood for garch model. */
    public static Res garch_like(Object... args) { return call("garch_like", args); }
    /** Generate garch model sigmas over time given maximum likelihood estimates. */
    public static Res garch_sigt(Object... args) { return call("garch_sigt", args); }
    /** Function to transform the a0,ar(p),ma(q) parameters parameters of a garch(p,q). */
    public static Res garch_trans(Object... args) { return call("garch_trans", args); }
    /** From the specifications list given by the user, build the function which performs these specification tests and their corresponding names. */
    public static Res auto_test(Object... args) { return call("auto_test", args); }
    /** Automatic selection of a model by least-squares regressions or maximum likelihodd along the lines suggested by Hendry and Krolzig and Doornik: starting from the list of exogenous variables provided by the user, the fu.... */
    public static Res automatic(Object... args) { return call("automatic", args); }
    /** Automatic selection of a model by least-squares regressions as in Hendry and Krozlig, while imposing the sign of selected coefficients. */
    public static Res automatic_signed(Object... args) { return call("automatic_signed", args); }
    /** Transform a tlist result from the automatic VAR estimation into a proper VAR tlist, for axample for the sake of IRF calculations. Rsqr, Rbar and derived statistics are absent even in the presence of constants in the e.... */
    public static Res autovar2var(Object... args) { return call("autovar2var", args); }
    /** Provide the vectors of 5 statistics of specification tests (2 Chow tests, the Doornik and Hansen normality test, the Breusch-Pagan autocorrelation test, the heteroscedasticity test) and their p-values. */
    public static Res test_spec0(Object... args) { return call("test_spec0", args); }
    /** Provide the vectors of 3 statistics of specification tests (the Doornik and Hansen normality test, the Breusch-Pagan autocorrelation test, the heteroscedasticity test) and their p-values. */
    public static Res test_varspec0(Object... args) { return call("test_varspec0", args); }
    /** Kalman filter. */
    public static Res filter(Object... args) { return call("filter", args); }
    /** Generate model loglikelihood in a kalman model: y(t) = X(t)*B(t) + e(t), e(t) = N(0,R) B(t) = Z(t) * B(t-1) + v(t), v(t) = N(0,Q). */
    public static Res filter_like(Object... args) { return call("filter_like", args); }
    /** Maximum likelihood estimation of a kalman model: y(t) = X(t)*B(t) + Z(t)*A + e(t), e(t) = N(0,R) B(t) = Z(t) * B(t-1) + v(t), v(t) = N(0,Q). */
    public static Res kalman(Object... args) { return call("kalman", args); }
    /** Provide smoothed values from a Kalman filtering. */
    public static Res smoothing(Object... args) { return call("smoothing", args); }
    /** Time-varying parameter maximum likelihood estimation of the linear regression model y(t) = X(t)*B(t) + e(t), e(t) = N(0,R) B(t) = B(t-1) + v(t), v(t) = N(0,Q). */
    public static Res tvp(Object... args) { return call("tvp", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param1(Object... args) { return call("tvp_param1", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param1a(Object... args) { return call("tvp_param1a", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param1ad(Object... args) { return call("tvp_param1ad", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param1d(Object... args) { return call("tvp_param1d", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param2(Object... args) { return call("tvp_param2", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param2a(Object... args) { return call("tvp_param2a", args); }
    /** In a time-varying estimation, transform the vectors parameters into their matrix and vectors counterpart in the corresponding Kalman filter. */
    public static Res tvp_param2ad(Object... args) { return call("tvp_param2ad", args); }
    /** Beta function. */
    public static Res beta(Object... args) { return call("beta", args); }
    /** beta of one matrix. */
    public static Res beta(double[][] a) { return call("beta", (Object) a); }
    /** beta of one list of texts. */
    public static Res beta(String[] a) { return call("beta", (Object) a); }
    /** Pdf of the beta(a,b) distribution. */
    public static Res beta_pdf(Object... args) { return call("beta_pdf", args); }
    /** beta_pdf of one matrix. */
    public static Res beta_pdf(double[][] a) { return call("beta_pdf", (Object) a); }
    /** beta_pdf of one list of texts. */
    public static Res beta_pdf(String[] a) { return call("beta_pdf", (Object) a); }
    /** Random draws from the beta(a,b) distribution. */
    public static Res beta_rnd(Object... args) { return call("beta_rnd", args); }
    /** beta_rnd of one matrix. */
    public static Res beta_rnd(double[][] a) { return call("beta_rnd", (Object) a); }
    /** beta_rnd of one list of texts. */
    public static Res beta_rnd(String[] a) { return call("beta_rnd", (Object) a); }
    /** Generate binomial coefficients. */
    public static Res bincoef(Object... args) { return call("bincoef", args); }
    /** bincoef of one matrix. */
    public static Res bincoef(double[][] a) { return call("bincoef", (Object) a); }
    /** bincoef of one list of texts. */
    public static Res bincoef(String[] a) { return call("bincoef", (Object) a); }
    /** Random sampling from a binomial distribution. */
    public static Res bino_rnd(Object... args) { return call("bino_rnd", args); }
    /** bino_rnd of one matrix. */
    public static Res bino_rnd(double[][] a) { return call("bino_rnd", (Object) a); }
    /** bino_rnd of one list of texts. */
    public static Res bino_rnd(String[] a) { return call("bino_rnd", (Object) a); }
    /** Returns the pdf at x of the chisquared(n) distribution. */
    public static Res chis_pdf(Object... args) { return call("chis_pdf", args); }
    /** chis_pdf of one matrix. */
    public static Res chis_pdf(double[][] a) { return call("chis_pdf", (Object) a); }
    /** chis_pdf of one list of texts. */
    public static Res chis_pdf(String[] a) { return call("chis_pdf", (Object) a); }
    /** Generates random chi-squared deviates. */
    public static Res chis_rnd(Object... args) { return call("chis_rnd", args); }
    /** chis_rnd of one matrix. */
    public static Res chis_rnd(double[][] a) { return call("chis_rnd", (Object) a); }
    /** chis_rnd of one list of texts. */
    public static Res chis_rnd(String[] a) { return call("chis_rnd", (Object) a); }
    /** Returns pdf at x of the F(a,b) distribution. */
    public static Res fdis_pdf(Object... args) { return call("fdis_pdf", args); }
    /** fdis_pdf of one matrix. */
    public static Res fdis_pdf(double[][] a) { return call("fdis_pdf", (Object) a); }
    /** fdis_pdf of one list of texts. */
    public static Res fdis_pdf(String[] a) { return call("fdis_pdf", (Object) a); }
    /** Returns random draws from the F(a,b) distribution. */
    public static Res fdis_rnd(Object... args) { return call("fdis_rnd", args); }
    /** fdis_rnd of one matrix. */
    public static Res fdis_rnd(double[][] a) { return call("fdis_rnd", (Object) a); }
    /** fdis_rnd of one list of texts. */
    public static Res fdis_rnd(String[] a) { return call("fdis_rnd", (Object) a); }
    /** Returns the pdf at x of the gamma(a) distribution. */
    public static Res gamm_pdf(Object... args) { return call("gamm_pdf", args); }
    /** gamm_pdf of one matrix. */
    public static Res gamm_pdf(double[][] a) { return call("gamm_pdf", (Object) a); }
    /** gamm_pdf of one list of texts. */
    public static Res gamm_pdf(String[] a) { return call("gamm_pdf", (Object) a); }
    /** A matrix of random draws from the gamma distribution. */
    public static Res gamm_rnd(Object... args) { return call("gamm_rnd", args); }
    /** gamm_rnd of one matrix. */
    public static Res gamm_rnd(double[][] a) { return call("gamm_rnd", (Object) a); }
    /** gamm_rnd of one list of texts. */
    public static Res gamm_rnd(String[] a) { return call("gamm_rnd", (Object) a); }
    /** Hypergeometric cdf function. */
    public static Res hypg_cdf(Object... args) { return call("hypg_cdf", args); }
    /** hypg_cdf of one matrix. */
    public static Res hypg_cdf(double[][] a) { return call("hypg_cdf", (Object) a); }
    /** hypg_cdf of one list of texts. */
    public static Res hypg_cdf(String[] a) { return call("hypg_cdf", (Object) a); }
    /** Hypergeometric inverse (quantile) function. */
    public static Res hypg_inv(Object... args) { return call("hypg_inv", args); }
    /** hypg_inv of one matrix. */
    public static Res hypg_inv(double[][] a) { return call("hypg_inv", (Object) a); }
    /** hypg_inv of one list of texts. */
    public static Res hypg_inv(String[] a) { return call("hypg_inv", (Object) a); }
    /** Hypergeometric pdf function. */
    public static Res hypg_pdf(Object... args) { return call("hypg_pdf", args); }
    /** hypg_pdf of one matrix. */
    public static Res hypg_pdf(double[][] a) { return call("hypg_pdf", (Object) a); }
    /** hypg_pdf of one list of texts. */
    public static Res hypg_pdf(String[] a) { return call("hypg_pdf", (Object) a); }
    /** Hypergeometric random draws prob(X=x) = (N)^-1 (K)(N-K) (n) (x)(n-x). */
    public static Res hypg_rnd(Object... args) { return call("hypg_rnd", args); }
    /** hypg_rnd of one matrix. */
    public static Res hypg_rnd(double[][] a) { return call("hypg_rnd", (Object) a); }
    /** hypg_rnd of one list of texts. */
    public static Res hypg_rnd(String[] a) { return call("hypg_rnd", (Object) a); }
    /** Computes cdf of the lognormal distribution. */
    public static Res logn_cdf(Object... args) { return call("logn_cdf", args); }
    /** logn_cdf of one matrix. */
    public static Res logn_cdf(double[][] a) { return call("logn_cdf", (Object) a); }
    /** logn_cdf of one list of texts. */
    public static Res logn_cdf(String[] a) { return call("logn_cdf", (Object) a); }
    /** Computes inverse cdf (quantile) of the lognormal distribution. */
    public static Res logn_inv(Object... args) { return call("logn_inv", args); }
    /** logn_inv of one matrix. */
    public static Res logn_inv(double[][] a) { return call("logn_inv", (Object) a); }
    /** logn_inv of one list of texts. */
    public static Res logn_inv(String[] a) { return call("logn_inv", (Object) a); }
    /** Pdf of the lognormal distribution for each component of x with mean m, variance v. */
    public static Res logn_pdf(Object... args) { return call("logn_pdf", args); }
    /** logn_pdf of one matrix. */
    public static Res logn_pdf(double[][] a) { return call("logn_pdf", (Object) a); }
    /** logn_pdf of one list of texts. */
    public static Res logn_pdf(String[] a) { return call("logn_pdf", (Object) a); }
    /** Random draws from the lognormal distribution. */
    public static Res logn_rnd(Object... args) { return call("logn_rnd", args); }
    /** logn_rnd of one matrix. */
    public static Res logn_rnd(double[][] a) { return call("logn_rnd", (Object) a); }
    /** logn_rnd of one list of texts. */
    public static Res logn_rnd(String[] a) { return call("logn_rnd", (Object) a); }
    /** Cdf of the logistic distribution. */
    public static Res logt_cdf(Object... args) { return call("logt_cdf", args); }
    /** logt_cdf of one matrix. */
    public static Res logt_cdf(double[][] a) { return call("logt_cdf", (Object) a); }
    /** logt_cdf of one list of texts. */
    public static Res logt_cdf(String[] a) { return call("logt_cdf", (Object) a); }
    /** Inv of the logistic distribution. */
    public static Res logt_inv(Object... args) { return call("logt_inv", args); }
    /** logt_inv of one matrix. */
    public static Res logt_inv(double[][] a) { return call("logt_inv", (Object) a); }
    /** logt_inv of one list of texts. */
    public static Res logt_inv(String[] a) { return call("logt_inv", (Object) a); }
    /** Pdf of the logistic distribution at x. */
    public static Res logt_pdf(Object... args) { return call("logt_pdf", args); }
    /** logt_pdf of one matrix. */
    public static Res logt_pdf(double[][] a) { return call("logt_pdf", (Object) a); }
    /** logt_pdf of one list of texts. */
    public static Res logt_pdf(String[] a) { return call("logt_pdf", (Object) a); }
    /** Random draws from the logistic distribution. */
    public static Res logt_rnd(Object... args) { return call("logt_rnd", args); }
    /** logt_rnd of one matrix. */
    public static Res logt_rnd(double[][] a) { return call("logt_rnd", (Object) a); }
    /** logt_rnd of one list of texts. */
    public static Res logt_rnd(String[] a) { return call("logt_rnd", (Object) a); }
    /** Computes the normal probability density function for each component of x with mean m, variance v. */
    public static Res norm_pdf(Object... args) { return call("norm_pdf", args); }
    /** norm_pdf of one matrix. */
    public static Res norm_pdf(double[][] a) { return call("norm_pdf", (Object) a); }
    /** norm_pdf of one list of texts. */
    public static Res norm_pdf(String[] a) { return call("norm_pdf", (Object) a); }
    /** Random multivariate vector based on var-cov matrix sig. */
    public static Res norm_rnd(Object... args) { return call("norm_rnd", args); }
    /** norm_rnd of one matrix. */
    public static Res norm_rnd(double[][] a) { return call("norm_rnd", (Object) a); }
    /** norm_rnd of one list of texts. */
    public static Res norm_rnd(String[] a) { return call("norm_rnd", (Object) a); }
    /** Computes the normal probability density function at x of the Poisson distribution with parameter lambda. */
    public static Res pois_pdf(Object... args) { return call("pois_pdf", args); }
    /** pois_pdf of one matrix. */
    public static Res pois_pdf(double[][] a) { return call("pois_pdf", (Object) a); }
    /** pois_pdf of one list of texts. */
    public static Res pois_pdf(String[] a) { return call("pois_pdf", (Object) a); }
    /** Generate random draws from the possion distribution. */
    public static Res pois_rnd(Object... args) { return call("pois_rnd", args); }
    /** pois_rnd of one matrix. */
    public static Res pois_rnd(double[][] a) { return call("pois_rnd", (Object) a); }
    /** pois_rnd of one list of texts. */
    public static Res pois_rnd(String[] a) { return call("pois_rnd", (Object) a); }
    /** Calculate the quantiles of variables X. */
    public static Res quantile(Object... args) { return call("quantile", args); }
    /** quantile of one matrix. */
    public static Res quantile(double[][] a) { return call("quantile", (Object) a); }
    /** quantile of one list of texts. */
    public static Res quantile(String[] a) { return call("quantile", (Object) a); }
    /** Computes the standard normal probability density for each component of x with mean=0, variance=1. */
    public static Res stdn_pdf(Object... args) { return call("stdn_pdf", args); }
    /** stdn_pdf of one matrix. */
    public static Res stdn_pdf(double[][] a) { return call("stdn_pdf", (Object) a); }
    /** stdn_pdf of one list of texts. */
    public static Res stdn_pdf(String[] a) { return call("stdn_pdf", (Object) a); }
    /** Returns the pdf at x of the t(n) distribution. */
    public static Res tdis_pdf(Object... args) { return call("tdis_pdf", args); }
    /** tdis_pdf of one matrix. */
    public static Res tdis_pdf(double[][] a) { return call("tdis_pdf", (Object) a); }
    /** tdis_pdf of one list of texts. */
    public static Res tdis_pdf(String[] a) { return call("tdis_pdf", (Object) a); }
    /** Returns random draws from the t(n) distribution. */
    public static Res tdis_rnd(Object... args) { return call("tdis_rnd", args); }
    /** tdis_rnd of one matrix. */
    public static Res tdis_rnd(double[][] a) { return call("tdis_rnd", (Object) a); }
    /** tdis_rnd of one list of texts. */
    public static Res tdis_rnd(String[] a) { return call("tdis_rnd", (Object) a); }
    /** Returns a uniform random number between a,b. */
    public static Res unif_rnd(Object... args) { return call("unif_rnd", args); }
    /** unif_rnd of one matrix. */
    public static Res unif_rnd(double[][] a) { return call("unif_rnd", (Object) a); }
    /** unif_rnd of one list of texts. */
    public static Res unif_rnd(String[] a) { return call("unif_rnd", (Object) a); }
    /** Generate random wishart matrix. */
    public static Res wish_rnd(Object... args) { return call("wish_rnd", args); }
    /** wish_rnd of one matrix. */
    public static Res wish_rnd(double[][] a) { return call("wish_rnd", (Object) a); }
    /** wish_rnd of one list of texts. */
    public static Res wish_rnd(String[] a) { return call("wish_rnd", (Object) a); }
    /** Evaluate autocovariance generating function for AR and  MA at point w. */
    public static Res agf(Object... args) { return call("agf", args); }
    /** Randomization test to evaluate the leading profile of a series against another one Test the null H0: leads are not significant. */
    public static Res banerji(Object... args) { return call("banerji", args); }
    /** Computes Baxter-King filter. */
    public static Res bkfilter(Object... args) { return call("bkfilter", args); }
    /** Perform the boosted Hodrick Prescott filter proposed by Peter C.B. Phillips and Zhentao Shi. */
    public static Res boosted_HP(Object... args) { return call("boosted_HP", args); }
    /** Compute Bry-Boshan or Harding and Pagan turning points dating rules. */
    public static Res brybos(Object... args) { return call("brybos", args); }
    /** Computes Christiano-Fitzgrald filter. */
    public static Res cffilter(Object... args) { return call("cffilter", args); }
    /** Define whether peaks and troughs belong to a recession phase. */
    public static Res define_recession(Object... args) { return call("define_recession", args); }
    /** Hodrick Prescott filter. */
    public static Res hpfilter(Object... args) { return call("hpfilter", args); }
    /** One-sided HP filter one-sided detrended versions of a series using a white-noise + I(2) model. */
    public static Res hpofilter(Object... args) { return call("hpofilter", args); }
    /** Compute the cospectrum, phase spectrum, coherency, dynamic correlation and cohesion of N time series. */
    public static Res spectral(Object... args) { return call("spectral", args); }
    /** Estimate parametric spectral density of VARMA process. */
    public static Res specvarma(Object... args) { return call("specvarma", args); }
    /** Balances an identity that does not numerically adjust; the residual is shared on each term according to its absolute weight. */
    public static Res balance_identity(Object... args) { return call("balance_identity", args); }
    /** Calculates contribution of variable vari to the evolution of an endogenous variable, with response function mainf_proxy. */
    public static Res contrib(Object... args) { return call("contrib", args); }
    /** Calculates contributions of exogenous variables to the annual growth rate of an endogenous variable when the econometric equation is estimated on the logarithm of the quarterly observations of the variable. */
    public static Res contrib_logq2gra(Object... args) { return call("contrib_logq2gra", args); }
    /** Infinite Moving average representation of an ARMA process, supposed to be written: (1-ar(L))xt = ma(L) ut. */
    public static Res mainf(Object... args) { return call("mainf", args); }
    /** mainf of one matrix. */
    public static Res mainf(double[][] a) { return call("mainf", (Object) a); }
    /** mainf of one list of texts. */
    public static Res mainf(String[] a) { return call("mainf", (Object) a); }
    /** Tests for cross-sectional dependence in homegeneous or heterogeneous panels (Bias-adjusted LM tests and Pesaran 2004 test). */
    public static Res cdtest(Object... args) { return call("cdtest", args); }
    /** Pesaran (2004) test of cross-sectional dependence in heterogeneous panel data models. */
    public static Res cdtest_he0(Object... args) { return call("cdtest_he0", args); }
    /** Pesaran et alii bias-adjusted LM test of cross-sectional dependence in heterogeneous panel data models. */
    public static Res cdtest_lmadj_he0(Object... args) { return call("cdtest_lmadj_he0", args); }
    /** Baltagi et et alii bias-adjusted LM test of cross-sectional dependence in homogeneous panel data models. */
    public static Res cdtest_lmadj_ho0(Object... args) { return call("cdtest_lmadj_ho0", args); }
    /** In a moving-block bootstrap, gives the matrix that decomposes the initial sample into overlapping block and the matrix that randomly selects them. */
    public static Res movblockboot(Object... args) { return call("movblockboot", args); }
    /** Build a panel tlist. */
    public static Res paneldb(Object... args) { return call("paneldb", args); }
    /** Compute the fitted values of a panel regression (work with pooled, fixed effect and  random effect estimation). */
    public static Res panelfit(Object... args) { return call("panelfit", args); }
    /** Performs Between Estimation for Panel Data (for balanced or unbalanced data). */
    public static Res pbetween(Object... args) { return call("pbetween", args); }
    /** Performs Random Effects Estimation for Panel Data (for balanced or unbalanced data). */
    public static Res pbetween1(Object... args) { return call("pbetween1", args); }
    /** Pesaran et alii common correlated effects estimators for static and dynamic heterogeneous panel data models. */
    public static Res pcce(Object... args) { return call("pcce", args); }
    /** Pesaran's common correlated effects mean group estimator for heterogeneous panel models. */
    public static Res pccemg1(Object... args) { return call("pccemg1", args); }
    /** Performs Pesaran's common correlated effects pooled estimator heterogeneous panel models. */
    public static Res pccep1(Object... args) { return call("pccep1", args); }
    /** Pesaran and Chudik common correlated effects mean group estimator for heterogenous dynamic panel data models. */
    public static Res pdccemg1(Object... args) { return call("pdccemg1", args); }
    /** Pesaran and Chudik common correlated effects mean group estimator with the half-panel jackknife correction for heterogeneous dynamic panel data models. */
    public static Res pdccemg_jkn1(Object... args) { return call("pdccemg_jkn1", args); }
    /** Performs HAC or standard fixed effects estimation for panel data (for balanced or unbalanced data). */
    public static Res pfixed(Object... args) { return call("pfixed", args); }
    /** Performs Fixed Effects Estimation for Panel Data (for balanced or unbalanced data) using the within-groups estimation procedure. */
    public static Res pfixed1(Object... args) { return call("pfixed1", args); }
    /** Performs Fixed Effects Estimation for Panel Data (for balanced or unbalanced data) using the within-groups estimation procedure and Asymptotic Robust VCV . */
    public static Res pfixed_hac1(Object... args) { return call("pfixed_hac1", args); }
    /** Fixed effects estimation for panel data using the within-groups estimation procedure and moving-block bootstrap percentile-t confidence intervals for the coefficients. */
    public static Res pfixed_mbb1(Object... args) { return call("pfixed_mbb1", args); }
    /** Performs Haussman test, used for testing the specification of the fixed or random effects model. */
    public static Res phaussman(Object... args) { return call("phaussman", args); }
    /** Performs HAC or standard pooled effect estimation for panel data (for balanced or unbalanced data). */
    public static Res ppooled(Object... args) { return call("ppooled", args); }
    /** Performs Pooled Least Squares for Panel Data (for balanced or unbalanced data). */
    public static Res ppooled1(Object... args) { return call("ppooled1", args); }
    /** Performs Pooled HAC Least Squares for Panel Data (for balanced data). */
    public static Res ppooled_hac1(Object... args) { return call("ppooled_hac1", args); }
    /** Performs Random Effects Estimation for Panel Data (for balanced or unbalanced data). */
    public static Res prandom(Object... args) { return call("prandom", args); }
    /** Performs Random Effects Estimation for Panel Data (for balanced or unbalanced data). */
    public static Res prandom1(Object... args) { return call("prandom1", args); }
    /** ADF (1981) Unit Root Tests on Individual Times Series Augmented Dickey Fuller Tests for a collection of series entered as matrix. Lag Selection is perfromed with the k-max Criterion proposed by Dickey et Fuller (1981).... */
    public static Res ADF_Individual(Object... args) { return call("ADF_Individual", args); }
    /** Bai and Ng (2004) test of unit root "A PANIC attack on unit root and cointegration", Econometrica, vol; 72, n4, p.1127-1177. */
    public static Res BNG_ur(Object... args) { return call("BNG_ur", args); }
    /** Bai and Ng (2004) test of unit root "A PANIC attack on unit root and cointegration", Econometrica, vol; 72, n4, p.1127-1177. */
    public static Res BNG_ur1(Object... args) { return call("BNG_ur1", args); }
    /** Chang (2002) unit root test "Nonlinear IV unit root test in panels with cross-sectional dependency", Journal of Econometrics, 110, 261-292n. */
    public static Res Chang_IV(Object... args) { return call("Chang_IV", args); }
    /** Chang (2002) unit root test "Nonlinear IV unit root test in panels with cross- sectional dependency", Journal of Econometrics, 110, 261-292. */
    public static Res Chang_IV1(Object... args) { return call("Chang_IV1", args); }
    /** Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics. */
    public static Res Choi(Object... args) { return call("Choi", args); }
    /** Choi(2006) Test of Unit Root "Unit Root Tests for Cross-Sectionally Correlated Panels" in Frontiers of Analysis and Applied Research, Cambridge University Press. */
    public static Res Choi1(Object... args) { return call("Choi1", args); }
    /** Im, Pesaran and Shin (2003) test of unit root "Testing for Unit Root in Heterogeneous Panels", Journal of Econometrics, 115, p. 53-74. */
    public static Res IPS(Object... args) { return call("IPS", args); }
    /** Im, Pesaran and Shin (2003) test of unit root "Testing for Unit Root in Heterogeneous Panels", Journal of Econometrics, 115, p. 53-74. */
    public static Res IPS1(Object... args) { return call("IPS1", args); }
    /** Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics. */
    public static Res Levin_Lin(Object... args) { return call("Levin_Lin", args); }
    /** Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics. */
    public static Res Levin_Lin1(Object... args) { return call("Levin_Lin1", args); }
    /** Levin an Lin (1992) Unit Root Tests on Panel Data Levin, Lin and Chu (2002), Journal of Econometrics. */
    public static Res Maddala_Wu(Object... args) { return call("Maddala_Wu", args); }
    /** Maddala and Wu(1999) Test of Unit Root "A Comparative Study of Unit Root Tests with Panel Data and a New simple test", Oxford Bulletin of Economics and Statistics, Special Issue, p. 631-652. */
    public static Res Maddala_Wu1(Object... args) { return call("Maddala_Wu1", args); }
    /** Moon and Perron (2003) test of unit root "Testing for a Unit Root in Panels with Dynamic Factors", Journal of Econometrics, Elsevier, vol. 122(1), p. 81-126, September. */
    public static Res Moon_Perron(Object... args) { return call("Moon_Perron", args); }
    /** Moon and Perron (2003) test of unit root "Testing for a Unit Root in Panels with Dynamic Factors", Journal of Econometrics, Elsevier, vol. 122(1), p. 81-126, September. */
    public static Res Moon_Perron1(Object... args) { return call("Moon_Perron1", args); }
    /** Pesaran (2007) unit root test "A simple panel unit root test in the presence of cross-section dependence", Journal of Applied Econometrics, John Wiley and  Sons, Ltd., vol. 22(2), pages 265-312. */
    public static Res Pesaran(Object... args) { return call("Pesaran", args); }
    /** Pesaran (2007) unit root test "A simple panel unit root test in the presence of cross-section dependence", Journal of Applied Econometrics, John Wiley and  Sons, Ltd., vol. 22(2), pages 265-312. */
    public static Res Pesaran1(Object... args) { return call("Pesaran1", args); }
    /** Generate a temporal aggregation matrix. */
    public static Res aggreg1(Object... args) { return call("aggreg1", args); }
    /** Temporal disaggregation using the Boot-Feibes-Lisman method. */
    public static Res bfl(Object... args) { return call("bfl", args); }
    /** Temporal disaggregation using the Boot-Feibes-Lisman method. */
    public static Res bfl1(Object... args) { return call("bfl1", args); }
    /** Temporal disaggregation using the Chow-Lin method (high level function with vectors, matrices or ts and the possibility of default parmaters). */
    public static Res chowlin(Object... args) { return call("chowlin", args); }
    /** Temporal disaggregation using the Chow-Lin method (low-level function with matrices). */
    public static Res chowlin1(Object... args) { return call("chowlin1", args); }
    /** Multivariate temporal disaggregation with transversal constraint. */
    public static Res denton(Object... args) { return call("denton", args); }
    /** Multivariate temporal disaggregation with transversal constraint. */
    public static Res denton1(Object... args) { return call("denton1", args); }
    /** Multivariate temporal disaggregation with transversal constraint. */
    public static Res difonzo(Object... args) { return call("difonzo", args); }
    /** Multivariate temporal disaggregation with transversal constraint. */
    public static Res difonzo1(Object... args) { return call("difonzo1", args); }
    /** Provide Insee's method for desaggegating time series with a high frequency indicator. The regression allows for: (a) AR(1) or RW rsiduals (b) inclusion or exclusion of a constant. */
    public static Res etalcalinsee(Object... args) { return call("etalcalinsee", args); }
    /** Temporal disaggregation using the Fernandez method. */
    public static Res fernandez(Object... args) { return call("fernandez", args); }
    /** Temporal disaggregation using the Fernandez method. */
    public static Res fernandez1(Object... args) { return call("fernandez1", args); }
    /** Temporal disaggregation using the Litterman method (high level function with vectors, matrices or ts and the possibilty of default parmaters). */
    public static Res litterman(Object... args) { return call("litterman", args); }
    /** Temporal disaggregation using the Litterman method. */
    public static Res litterman1(Object... args) { return call("litterman1", args); }
    /** Divides the data into quantiles with a kernel method. */
    public static Res cod_kern(Object... args) { return call("cod_kern", args); }
    /** Estimate a MSVAR model by the maximum likelihood method. */
    public static Res ms_estimate(Object... args) { return call("ms_estimate", args); }
    /** Forecast with a MSVAR model. */
    public static Res ms_forecast(Object... args) { return call("ms_forecast", args); }
    /** Estimate a Markvov Switching (MS) mean-variance model by the maximum likelihood method. */
    public static Res ms_mean(Object... args) { return call("ms_mean", args); }
    /** Run out-of-sample an estimated Markov-switching VAR. */
    public static Res ms_mean_oos(Object... args) { return call("ms_mean_oos", args); }
    /** Estimate a ms turning point model. */
    public static Res ms_quali(Object... args) { return call("ms_quali", args); }
    /** Estimate a Markvov Switching (MS) regression model by the maximum likelihood method. */
    public static Res ms_reg(Object... args) { return call("ms_reg", args); }
    /** Run out-of-sample an estimated Markov-switching regression model. */
    public static Res ms_reg_oos(Object... args) { return call("ms_reg_oos", args); }
    /** Estimate a Markvov Switching VAR model by the maximum likelihood method. */
    public static Res ms_var(Object... args) { return call("ms_var", args); }
    /** Run out-of-sample an estaimated Markov-switching VAR. */
    public static Res ms_var_oos(Object... args) { return call("ms_var_oos", args); }
    /** Produce an artificial Markov switching VAR process. */
    public static Res msvar_draw(Object... args) { return call("msvar_draw", args); }
    /** Provide the impulse response functions (irf) from a Markov-switching VAR. */
    public static Res msvar_irf(Object... args) { return call("msvar_irf", args); }
    /** Calculate confidence bands for impulse response functions for a Markov-switching VAR. */
    public static Res msvar_irf_cb(Object... args) { return call("msvar_irf_cb", args); }
    /** From a MSVAR estimation, compute hessian, gradians, stdev, tstat, pvalues and print parameters, adapted courtesy of Thierry Roncalli (1995). */
    public static Res MSVAR_stderr(Object... args) { return call("MSVAR_stderr", args); }
    /** Convert "base 2" codes for models into bit. */
    public static Res bintodec(Object... args) { return call("bintodec", args); }
    /** Compute bayesian model averaging under g-prior with selection of g-prior as proposed by Fernadez et alii (2001). */
    public static Res bma_g(Object... args) { return call("bma_g", args); }
    /** Bayes model averaging estimates of Fernadez, Levy and Steel. */
    public static Res bma_g1(Object... args) { return call("bma_g1", args); }
    /** Compute bayesian model averaging under g-prior with selection of g-prior as proposed by Fernadez et alii (2001). */
    public static Res bma_g_signed(Object... args) { return call("bma_g_signed", args); }
    /** Evaluates log marginal posterior of OLS bma model (OLS Bayesian model averaging). */
    public static Res bmapost_g(Object... args) { return call("bmapost_g", args); }
    /** Prints the posterior density function of coefficient. */
    public static Res pltdensbma_g(Object... args) { return call("pltdensbma_g", args); }
    /** Prediction using DMA. */
    public static Res DMA(Object... args) { return call("DMA", args); }
    /** Prediction using DMA. */
    public static Res DMA1(Object... args) { return call("DMA1", args); }
    /** Determines if the variables in vinew represent a new model (called by bma_g2). */
    public static Res find_new(Object... args) { return call("find_new", args); }
    /** Function used by sar BMA models to sample variables for changing model size. */
    public static Res jump_g(Object... args) { return call("jump_g", args); }
    /** Function used by bma_g2 to sample variables for changing model size (called by bma_g). */
    public static Res mc3_g(Object... args) { return call("mc3_g", args); }
    /** Estimate model parameters using GMM. */
    public static Res gmm(Object... args) { return call("gmm", args); }
    /** Estimate model parameters using GMM. */
    public static Res gmm1(Object... args) { return call("gmm1", args); }
    /** Andrews-Monahan HAC estimators. */
    public static Res gmmAndMon(Object... args) { return call("gmmAndMon", args); }
    /** Gradiants of moment condition for power utility CCAPM example. */
    public static Res gmmCcapmJ(Object... args) { return call("gmmCcapmJ", args); }
    /** Moments condition for power utility CCAPM example. */
    public static Res gmmCcapmM(Object... args) { return call("gmmCcapmM", args); }
    /** : Plots GMM weighting matrix. */
    public static Res gmmDiagW(Object... args) { return call("gmmDiagW", args); }
    /** Performs D test of model comparison for efficient GMM as proposed by Newey and  West (1987). */
    public static Res gmmDtest(Object... args) { return call("gmmDtest", args); }
    /** Provide Jacobian of moment conditions (Jacobian) for linear GMM estimation. */
    public static Res gmmLinJ(Object... args) { return call("gmmLinJ", args); }
    /** Provide moment conditions and error term for linear GMM estimation. */
    public static Res gmmLinM(Object... args) { return call("gmmLinM", args); }
    /** Performs LM test for efficient GMM. */
    public static Res gmmLM(Object... args) { return call("gmmLM", args); }
    /** Evaluate least squares function m(b)''Wm(b) at b. */
    public static Res gmmLsFunc(Object... args) { return call("gmmLsFunc", args); }
    /** Evaluate 2M(b)'W m(b) gradients of objective function. */
    public static Res gmmLsGrad(Object... args) { return call("gmmLsGrad", args); }
    /** Performs test of moment restriction for efficient GMM. */
    public static Res gmmMomtRestr(Object... args) { return call("gmmMomtRestr", args); }
    /** Provide Jacobian and error term for Mean/StdDev GMM estimation. */
    public static Res gmmMsdJ(Object... args) { return call("gmmMsdJ", args); }
    /** Provide moment conditions and error term for Mean/Covar Estimates. */
    public static Res gmmMsdM(Object... args) { return call("gmmMsdM", args); }
    /** Performs nonlinear Wald test for GMM. */
    public static Res gmmNlWald(Object... args) { return call("gmmNlWald", args); }
    /** Compute the value of the restrictions for a nonlinear Wald test. */
    public static Res gmmRdef(Object... args) { return call("gmmRdef", args); }
    /** Calculates the spectral density matrix S in GMM. */
    public static Res gmmS(Object... args) { return call("gmmS", args); }
    /** Performs linear Wald test for GMM. */
    public static Res gmmWald(Object... args) { return call("gmmWald", args); }
    /** Estimate a dynamic factor model (DFM) with series of potential different frequencies. */
    public static Res DFM_estimate(Object... args) { return call("DFM_estimate", args); }
    /** Factor density estimation using the bootstrap resampling. */
    public static Res fac_density_boot(Object... args) { return call("fac_density_boot", args); }
    /** Factor density estimation using cross-section bootstrap. */
    public static Res fac_density_boot1(Object... args) { return call("fac_density_boot1", args); }
    /** Factor density estimation using leave k-out (rejection prob.=tau). */
    public static Res fac_density_lko(Object... args) { return call("fac_density_lko", args); }
    /** Factor density resampling using the leave k-out method (rejection prob.=tau). */
    public static Res fac_density_lko1(Object... args) { return call("fac_density_lko1", args); }
    /** Perform the estimation of a dynamic factor model with the Kalman filter The model is: yi_t = lambda(i)*F_t+ui_t ARF(L)*F_t = MAF(L)*e_t ARi(L)*ui_t=ei_t. */
    public static Res fac_kalman(Object... args) { return call("fac_kalman", args); }
    /** Static factor analysis estimated by the maximum likelihood method. */
    public static Res fac_ml(Object... args) { return call("fac_ml", args); }
    /** Static factor model. Estimation: Maximum Likelihood (ML). */
    public static Res fac_ml1(Object... args) { return call("fac_ml1", args); }
    /** Static factor analysis. */
    public static Res fac_pca(Object... args) { return call("fac_pca", args); }
    /** Static factor analysis with the selection of the number of factors according to Bai-Ng information criteria. */
    public static Res fac_pca1(Object... args) { return call("fac_pca1", args); }
    /** Principal component Factor estimation on an unbalanced panel. */
    public static Res fac_pca_unbal(Object... args) { return call("fac_pca_unbal", args); }
    /** Principal component Factor estimation on an unbalanced panel. */
    public static Res fac_pca_unbal1(Object... args) { return call("fac_pca_unbal1", args); }
    /** Compute Logit Regression. */
    public static Res logit(Object... args) { return call("logit", args); }
    /** Implements multinomial logistic regression Pr(y_i=j) = exp(x_i''bet_j)/sum_l[exp(x_i''bet_l)] where: i = 1,2,...,nobs j,l = 0,1,2,...,ncat. */
    public static Res multilogit(Object... args) { return call("multilogit", args); }
    /** Implements multinomial logistic regression Pr(y_i=j) = exp(x_i''bet_j)/sum_l[exp(x_i''bet_l)] where: i = 1,2,...,nobs j,l = 0,1,2,...,ncat. */
    public static Res multilogit1(Object... args) { return call("multilogit1", args); }
    /** Compute multivariate ordered logit regression. */
    public static Res ologit(Object... args) { return call("ologit", args); }
    /** Evaluate logit log-likelihood. */
    public static Res ologit1(Object... args) { return call("ologit1", args); }
    /** Evaluate logit log-likelihood. */
    public static Res oprobit(Object... args) { return call("oprobit", args); }
    /** Evaluate probit log-likelihood. */
    public static Res oprobit1(Object... args) { return call("oprobit1", args); }
    /** Computes Probit Regression. */
    public static Res probit(Object... args) { return call("probit", args); }
    /** Computes Tobit Regression. */
    public static Res tobit(Object... args) { return call("tobit", args); }
    /** Translate a file containing gauss programs. */
    public static Res gauss2sci(Object... args) { return call("gauss2sci", args); }
    /** Add a derivative to the list of analytic ones. */
    public static Res add_derivative(Object... args) { return call("add_derivative", args); }
    /** Breaks down an equation into elementary bricks. */
    public static Res analyse_eq(Object... args) { return call("analyse_eq", args); }
    /** Provide the derivative of a function with respect to a variable x. */
    public static Res deriv_eq(Object... args) { return call("deriv_eq", args); }
    /** From an 'equation' tlist, recover the corresponding equation. */
    public static Res rebuild_eq(Object... args) { return call("rebuild_eq", args); }
    /** Add equations to a model. */
    public static Res addeq(Object... args) { return call("addeq", args); }
    /** Add a new variable in one of the possible lists (endoegnous, exogenous, residual). */
    public static Res addsym(Object... args) { return call("addsym", args); }
    /** Find the admissible bounds for a model and its database. */
    public static Res bounds_db4model(Object... args) { return call("bounds_db4model", args); }
    /** Replace equations with other ones in a model. */
    public static Res changeq(Object... args) { return call("changeq", args); }
    /** Changes the status of some variables in a model. */
    public static Res changesym(Object... args) { return call("changesym", args); }
    /** Create the tlist of an empty model, that is without any declaration or equation. */
    public static Res create_emptymodel(Object... args) { return call("create_emptymodel", args); }
    /** From a txt file create a model. */
    public static Res create_model(Object... args) { return call("create_model", args); }
    /** Create the model from an equation of a model. */
    public static Res create_model_eq(Object... args) { return call("create_model_eq", args); }
    /** Delete equations in a model. */
    public static Res deleq(Object... args) { return call("deleq", args); }
    /** Remove some variables from a model. */
    public static Res delsym(Object... args) { return call("delsym", args); }
    /** In a model, finds the equations where an object (endogenous, exogenous, residual, coefficient) is used. */
    public static Res find_in_equations(Object... args) { return call("find_in_equations", args); }
    /** Enter the values of a coefficient or a parameter into a model tlist. */
    public static Res model_setval(Object... args) { return call("model_setval", args); }
    /** For a model and an associated database calculate the rhs minus the lhs of each equation and displays the absolute maximum value if it is above a threshold. */
    public static Res rhs_minus_lhs(Object... args) { return call("rhs_minus_lhs", args); }
    /** In a tsmat associated to a model, set all residuals to 0 (useful for estimation purposes). */
    public static Res set_residuals2zero(Object... args) { return call("set_residuals2zero", args); }
    /** Simulate the impact of shocks to exogenous variables. */
    public static Res simul_shock(Object... args) { return call("simul_shock", args); }
    /** Simulate macroeconometric models with lagged or simultaneous variables. */
    public static Res simulate(Object... args) { return call("simulate", args); }
    /** Simulate an equation of a model. */
    public static Res simulate_eq(Object... args) { return call("simulate_eq", args); }
    /** Calculate the sum of chained volumes of QNA data built as chained volumes series with annual overlap. */
    public static Res add_ann_overlap(Object... args) { return call("add_ann_overlap", args); }
    /** Calculates the price of previous year from series expressed in volume at the chained prices of the previous year. */
    public static Res ann_overlap_2_baseprice(Object... args) { return call("ann_overlap_2_baseprice", args); }
    /** Calculates the volume at the price of previous year from series expressed in volume at the chained prices of the previous year. */
    public static Res ann_overlap_2_lastyvol(Object... args) { return call("ann_overlap_2_lastyvol", args); }
    /** Perform the carryover of a time series. */
    public static Res carryover(Object... args) { return call("carryover", args); }
    /** Perform the aggregation of monthly series that are Laspeyres-type price indices and are computed as annual chain-indices with weights changing each year. */
    public static Res chained_Laspeyres(Object... args) { return call("chained_Laspeyres", args); }
    /** Calculates the contribution to an aggregate of a variable, both expressed in volume at the chained prices of the previous year, using the formula deviced by the French quarterly national accountants. */
    public static Res contrichution(Object... args) { return call("contrichution", args); }
    /** Calculates a quarterly chained volume times series from a quarterly volume times at previous year prices and the corresponding nominal time series. */
    public static Res lastyvol_2_ann_overlap(Object... args) { return call("lastyvol_2_ann_overlap", args); }
    /** The price of previous year from series expressed in volume at a base year. */
    public static Res lastyvol_2_baseprice(Object... args) { return call("lastyvol_2_baseprice", args); }
    /** Split a vector y into a series of vectors, each containing only non NA successive values;save them into a list and save into another list the vectors of corresponding observations. */
    public static Res dealyna(Object... args) { return call("dealyna", args); }
    /** Draw an x axis for a graph which is readable whatever number of values it contains. */
    public static Res drawx(Object... args) { return call("drawx", args); }
    /** Draw a y axis for a graph which is readable whatever number of values it contains. */
    public static Res drawy(Object... args) { return call("drawy", args); }
    /** Draws a fan-chart as the ones used by the Bank of England. */
    public static Res fan_chart(Object... args) { return call("fan_chart", args); }
    /** Change the font of the title. */
    public static Res font_title(Object... args) { return call("font_title", args); }
    /** Plots as an histogram the probability distribution function of a variable. */
    public static Res histg(Object... args) { return call("histg", args); }
    /** Plots series with bars as in Excel. */
    public static Res histo_ts(Object... args) { return call("histo_ts", args); }
    /** LaTex matrix or LaTex table representation of a scilab matrix. */
    public static Res mat2latex(Object... args) { return call("mat2latex", args); }
    /** Mutliple graphs on one window. */
    public static Res mpltseries(Object... args) { return call("mpltseries", args); }
    /** Rounds a matrix to the desired number of decimals and converts it into string. */
    public static Res ndigits(Object... args) { return call("ndigits", args); }
    /** Determines the size of the title chars. */
    public static Res param_g(Object... args) { return call("param_g", args); }
    /** Plots the results of the cusum test. */
    public static Res pltcusum(Object... args) { return call("pltcusum", args); }
    /** Plots the dfbetas coefficients of an ols regression. */
    public static Res plt_dfb(Object... args) { return call("plt_dfb", args); }
    /** Plots the dffits, studentized residuals and hat-matrix diagonal. */
    public static Res plt_dff(Object... args) { return call("plt_dff", args); }
    /** Plot results of the a simulation of a shock on a model. */
    public static Res plt_impact_shock(Object... args) { return call("plt_impact_shock", args); }
    /** Plots results from a acf or pacf estimation. */
    public static Res pltacf(Object... args) { return call("pltacf", args); }
    /** Plots the residuals of an ARMA estimation. */
    public static Res pltfac_kalm(Object... args) { return call("pltfac_kalm", args); }
    /** Plots the results of the impulse functions from a var regression with one graph window per shock. */
    public static Res pltirf1(Object... args) { return call("pltirf1", args); }
    /** Plots the results of the impulse functions from a var regression on a unique graph. */
    public static Res pltirf2(Object... args) { return call("pltirf2", args); }
    /** Plots the states probabilities from a Markov Swiching (ms) regression. */
    public static Res pltms_prob(Object... args) { return call("pltms_prob", args); }
    /** Plots the states probabilities from a Markov Swiching (ms) regression. */
    public static Res pltms_quali(Object... args) { return call("pltms_quali", args); }
    /** Plots the states probabilities from a Markov Swiching (ms) regression. */
    public static Res pltms_resid(Object... args) { return call("pltms_resid", args); }
    /** Plots the original and adjusted endogenous variables from a Markov Swiching (ms) regression. */
    public static Res pltms_yyhat(Object... args) { return call("pltms_yyhat", args); }
    /** Plots series... (scilab function plot2d, but with some scilab parameters fixed and new possibilities, such as ts). */
    public static Res pltseries(Object... args) { return call("pltseries", args); }
    /** Plots series... (scilab function plot2d, but with some scilab parameters fixed and new possibilities, such as ts, the mixing of bars and curves, the possibility to have 2 different axes,...). */
    public static Res pltseries0(Object... args) { return call("pltseries0", args); }
    /** Plots the coefficients of a time-varying regression. */
    public static Res plttvp(Object... args) { return call("plttvp", args); }
    /** Plots the results of least-squares regression. */
    public static Res pltuniv(Object... args) { return call("pltuniv", args); }
    /** Plots the residuals of an ARMA estimation. */
    public static Res pltvarma(Object... args) { return call("pltvarma", args); }
    /** Prints a matrix with aligned columns. */
    public static Res printmat(Object... args) { return call("printmat", args); }
    /** Prints a separator at the end of a printing to make the presentation of results clearer. */
    public static Res printsep(Object... args) { return call("printsep", args); }
    /** Displays results of the a simulation of a shock on a model. */
    public static Res prt_impact_shock(Object... args) { return call("prt_impact_shock", args); }
    /** Print the results of specification tests included in a results tlist. */
    public static Res prt_test(Object... args) { return call("prt_test", args); }
    /** Prints the data from 1 or more tsmat; this is in paticular suited to results from model simulations. */
    public static Res prt_tsmat(Object... args) { return call("prt_tsmat", args); }
    /** Prints the results of automatic() along the options given by the user and stored in lnp. */
    public static Res prtauto(Object... args) { return call("prtauto", args); }
    /** Prints the sub-results named namemod in a tlist provided by automatic when there can be several regressions in the namemod field. */
    public static Res prtauto_multi(Object... args) { return call("prtauto_multi", args); }
    /** Prints the sub-results named namemod in a tlist provided by automatic. */
    public static Res prtauto_univ(Object... args) { return call("prtauto_univ", args); }
    /** Prints the results of a Bayesian Model Averaging. */
    public static Res prtbma_g(Object... args) { return call("prtbma_g", args); }
    /** Print the results of cross-sectional dependence tests. */
    public static Res prtcdtest(Object... args) { return call("prtcdtest", args); }
    /** Prints the results of a Chi2 test. */
    public static Res prtchi(Object... args) { return call("prtchi", args); }
    /** Prints the results of the Diebold-Mariano statistics. */
    public static Res prtdiebmar(Object... args) { return call("prtdiebmar", args); }
    /** Prints the results of least-squares regression on the file out. */
    public static Res prtdisag(Object... args) { return call("prtdisag", args); }
    /** Prints the results of dynamic factor estimation provided by the Kalman filter. */
    public static Res prtfac_kalm(Object... args) { return call("prtfac_kalm", args); }
    /** Prints the results of a dynamic factor analyis. */
    public static Res prtfac_pca(Object... args) { return call("prtfac_pca", args); }
    /** Prints the results of a Fisher test. */
    public static Res prtfish(Object... args) { return call("prtfish", args); }
    /** Prints output using GMM res structure. */
    public static Res prtgmm(Object... args) { return call("prtgmm", args); }
    /** Prints the results of a Haussman test on panel results. */
    public static Res prthaussman(Object... args) { return call("prthaussman", args); }
    /** Prints the results of a Johansen cointegration test on the file out. */
    public static Res prtjohan(Object... args) { return call("prtjohan", args); }
    /** Prints the results of the first nbr cointegration vectors. */
    public static Res prtjohvec(Object... args) { return call("prtjohvec", args); }
    /** Print a MS-VAR set of parameters in a readable form. */
    public static Res prtms(Object... args) { return call("prtms", args); }
    /** Print a HMM model based upon qualitative data. */
    public static Res prtms_quali(Object... args) { return call("prtms_quali", args); }
    /** Prints the results of a regression on the file out. */
    public static Res prtres(Object... args) { return call("prtres", args); }
    /** Prints the results of system regression (sur, 2sls, 3sls) on the file out. */
    public static Res prtsys(Object... args) { return call("prtsys", args); }
    /** Prints the results of a time-varying regression on the file out. */
    public static Res prttvp(Object... args) { return call("prttvp", args); }
    /** Prints the results of unit root tests on the file out. */
    public static Res prtunitr(Object... args) { return call("prtunitr", args); }
    /** Prints the results of univariate regression on the file out. */
    public static Res prtuniv(Object... args) { return call("prtuniv", args); }
    /** Prints the results of a var regression on the file out. */
    public static Res prtvar(Object... args) { return call("prtvar", args); }
    /** Prints the results of a var forecast on the file out. */
    public static Res prtvarf(Object... args) { return call("prtvarf", args); }
    /** Prints the results of a ARMA or VARMA estimation on the file out. */
    public static Res prtvarma(Object... args) { return call("prtvarma", args); }
    /** Determines from the y values of the values of the y scale. */
    public static Res yscale(Object... args) { return call("yscale", args); }
    /** Test if file is an Excel workbook file and get info. */
    public static Res xlinfo(Object... args) { return call("xlinfo", args); }
    /** Read Microsoft Excel spreadsheet file using Java. */
    public static Res xlread(Object... args) { return call("xlread", args); }
    /** Auxiliary function used by xlread. */
    public static Res xlread_data(Object... args) { return call("xlread_data", args); }
    /** Auxiliary function used by xlread. */
    public static Res xlread_scan(Object... args) { return call("xlread_scan", args); }
    /** Write to Microsoft Excel spreadsheet file using Java. */
    public static Res xlwrite(Object... args) { return call("xlwrite", args); }
}
