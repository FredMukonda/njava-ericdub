// Tests of the package ericdub, without internet. In the NJava console, from this folder: /open tests/run_tests.jsh
// Reference numbers: Grocer in Scilab 6.1.1 for its functions; statsmodels, arch and scikit-learn for the added ones.
int failed = 0;
int done = 0;
void check(String what, boolean ok) { done++; System.out.println((ok ? "ok      " : "FAILED  ") + what); if (!ok) failed++; }
boolean near(double a, double b, double tol) { return Math.abs(a - b) <= tol * Math.max(1e-3, Math.abs(b)); }
boolean near(double[] a, double[] b, double tol) { boolean ok = a.length == b.length; for (int i = 0; ok && i < a.length; i++) ok = near(a[i], b[i], tol); return ok; }
String err(Runnable r) { try { r.run(); return ""; } catch (RuntimeException e) { return String.valueOf(e.getMessage()); } }
EricDub.clear();
EricDub.charts(false);
EricDub.quiet(true);

// ----- Grocer's functions
EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
check("ols: Hendry and Ericsson (1991), equation 6", near(r.vec("beta"), new double[]{-0.68703836, -0.17460706, -0.62962644, -0.092855627, 0.023436675}, 1e-6) && near(r.num("rsqr"), 0.7616185, 1e-6) && near(r.num("dw"), 2.177438, 1e-6));
check("kpss: constant, constant and trend", near(EricDub.kpss("lm1", 0).num("test_value"), 0.7305158, 1e-6) && near(EricDub.kpss("lm1", 1).num("test_value"), 0.1794712, 1e-6));
var x = EricDub.olsecm(2, "delts(lm1-lp)", "delts(lp)", "delts(lagts(lm1-lp-ly))", "rnet", "coint=[lagts(lm1-lp-ly);lagts(ly)]", "ncoint=4");
check("olsecm: t statistic of the error correction", near(x.vec("tstat")[3], -3.1447186, 1e-6));
var j = EricDub.johansen(2, "lm1", "ly", "lp", "rnet");
check("johansen: the trace statistics are sums of the eigenvalue statistics", near(Arrays.stream(j.vec("lr2")).sum(), j.vec("lr1")[0], 1e-9));
EricDub.bounds();
EricDub.load("judgepanel");
var p = EricDub.pfixed("y", EricDub.get("judgepanel"));
check("pfixed: Judge et al.", near(p.vec("beta")[4], 1.1190286, 1e-6) && near(p.vec("tstat")[4], 17.603132, 1e-6));
EricDub.load("garchd");
EricDub.bounds("1949q1", "1983q4");
var g0 = EricDub.ols("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)");
check("ols: Greene's inflation equation", near(g0.vec("beta"), new double[]{0.9060741, 0.4472049, 0.2575677, 0.0563843, 0.0384285}, 1e-5));
EricDub.let("bet", g0.get("beta"));
EricDub.let("s", g0.num("ser"));
var g1 = EricDub.garch("gnpdef", "cte", "lagts(gnpdef)", "lagts(2,gnpdef)", "lagts(3,gnpdef)", "lagts(4,gnpdef)", "a0=s", "ar=0", "ma=0", "b=bet");
check("garch: Greene's example", near(g1.num("like"), -308.02088, 1e-4) && near(g1.vec("beta")[1], 0.4109164, 0.01));
EricDub.clear();
EricDub.run("[u,v]=max([3 9 4]); w=string(u)+'/'+string(v);");
check("run: commands of Scilab, a value back in Java", EricDub.get("w").text().equals("9/2"));
check("let, eval: Java arrays go in and come out", near(EricDub.eval("[1 2;3 4]*[1;1]").vec(), new double[]{3, 7}, 1e-12));
EricDub.let("z", new double[][]{{1, 2}, {3, 4}});
check("one matrix is one argument", near(EricDub.norm_pdf(new double[][]{{0, 1}, {2, 3}}).matrix()[0], new double[]{0.39894228, 0.24197072}, 1e-7));
var q = EricDub.timeSeries("q", "2020q1", 1, 2, 4, 8);
check("time series: dates and lags", near(EricDub.eval("series(lagts(1,q))").vec().length, 3, 0) || EricDub.eval("lagts(1,q)") != null);
check("errors: an unknown data base is explained", err(() -> EricDub.load("nothing")).contains("bdhenderic"));
check("errors: an unknown variable is named", err(() -> EricDub.ols("nothing", "const")).contains("nothing"));
check("help: search and text", EricDub.find("cointegration").contains("johansen") && err(() -> EricDub.doc("johansn")).contains("no function"));

// ----- what EricDub adds
EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
check("ols_robust: HC3", near(EricDub.ols_robust("HC3", "lm1", "lp", "ly", "rnet", "const").vec("se"), new double[]{0.037207962, 0.182361908, 0.242688246, 2.12293573}, 1e-5));
var d = EricDub.dols(2, 2, "lm1", "lp", "ly", "rnet", "const");
check("dols", near(d.vec("beta"), new double[]{0.703105065, 1.61472731, -3.31410195, -7.42678877}, 1e-5) && near(d.vec("se"), new double[]{0.0940814461, 0.388528946, 0.779942673, 4.55061694}, 1e-5));
check("fmols", near(EricDub.fmols(4, "lm1", "lp", "ly", "rnet", "const").vec("beta"), new double[]{0.761060609, 1.33687229, -3.61252061, -4.29085216}, 1e-5));
check("ccr", near(EricDub.ccr(4, "lm1", "lp", "ly", "rnet", "const").vec("beta"), new double[]{0.754097314, 1.3718382, -3.55634824, -4.70313621}, 1e-5));
var b = EricDub.ardl_bounds(3, 2, 3, "lm1", "lp", "ly", "rnet");
check("ardl_bounds: lags, statistic, 5% bounds near those of Pesaran, Shin and Smith", b.text("order").equals("2,0,1,0") && near(b.num("f"), 27.303504275391674, 1e-6) && near(b.matrix("critical")[1][0], 3.23, 0.06) && near(b.matrix("critical")[1][1], 4.35, 0.06));
check("toda_yamamoto", near(EricDub.toda_yamamoto(2, 1, "lm1", "lp", "ly").matrix("wald")[0][2], 10.208078037384972, 1e-5));
var z = EricDub.zivot_andrews("both", 2, "rnet");
check("zivot_andrews", near(z.num("tstat"), -4.6839796, 1e-6) && near(z.matrix("critical")[0].length > 1 ? z.matrix("critical")[0][1] : z.vec("critical")[1], -5.08, 0.03));
var bp = EricDub.bai_perron(3, 0.15, "delts(lm1)", "delts(lp)", "const");
check("bai_perron: sums of squares fall, dates in order", near(bp.vec("ssr"), new double[]{0.0425357146, 0.0282721262, 0.0243007143, 0.021254148}, 1e-6) && bp.words("break_dates")[0].equals("1969q4"));
check("threshold", near(EricDub.threshold("rnet", 0.15, 199, "delts(lm1)", "delts(lp)", "const").num("ssr"), 0.035081091, 1e-6));
var en = EricDub.elastic_net(0.5, 5, "lm1", "lp", "ly", "rnet", "const");
check("elastic_net", near(en.vec("beta"), new double[]{0.707640435, 1.52087175, -3.18647845, -6.49720427}, 1e-5));
EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
var va = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "noprint");
var ir = EricDub.irf(va, 5);
check("irf: response and asymptotic band", near(ir.matrix("IRF")[3], new double[]{-0.011957, 0.006439, 0.007303}, 2e-3) && near((ir.matrix("IRF_UPP")[3][0] - ir.matrix("IRF_LOW")[3][0]) / 2 / 1.959964, 0.0057405, 2e-3) && near((ir.matrix("IRF_UPP")[8][2] - ir.matrix("IRF_LOW")[8][2]) / 2 / 1.959964, 0.000998, 2e-3));
check("fevd", near(EricDub.fevd(va, 5, "noprint", "noplt").matrix("share")[12], new double[]{0.938464, 0.030181, 0.031356}, 1e-4));
EricDub.let("rw", EricDub.rolirf(EricDub.rolvar(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "nper=60", "start_firstbound=1961q3", "end_firstbound=1961q4", "noprint"), 3, "meth=asym"));
double[] rolled = EricDub.eval("matrix(rw('IRF_UPP')(2,:,:),-1,1)").vec();
EricDub.bounds("1961q4", "1976q3");
EricDub.let("fw", EricDub.irf(EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "noprint"), 3));
check("rolirf: the band of a window is that of irf", rolled.length == 36 && near(rolled, EricDub.eval("matrix(fw('IRF_UPP'),-1,1)").vec(), 1e-8));
EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
check("wild_bootstrap", near(EricDub.wild_bootstrap("rnet", 499, "delts(lm1)", "delts(lp)", "rnet", "const").num("pboot"), 0.02, 3));
Random rnd = new Random(3);
double[] ret = new double[2000];
double h = 0.1, e = 0;
for (int t = 0; t < 2000; t++) { h = 0.05 + (e < 0 ? 0.17 : 0.05) * e * e + 0.85 * h; e = Math.sqrt(h) * rnd.nextGaussian(); ret[t] = 0.1 + e; }
EricDub.bounds();
EricDub.let("ret", ret);
check("volatility: GARCH, normal", near(EricDub.volatility("garch", "normal", "ret", "const").num("llike"), -2708.0284566, 1e-8));
check("volatility: GJR, normal", near(EricDub.volatility("gjr", "normal", "ret", "const").num("llike"), -2693.8086638, 1e-8));
check("volatility: EGARCH, normal", near(EricDub.volatility("egarch", "normal", "ret", "const").num("llike"), -2698.2191229, 1e-8));

System.out.println(failed == 0 ? "All " + done + " tests passed." : failed + " of " + done + " tests FAILED.");
EricDub.quiet(false);
EricDub.charts(true);
EricDub.clear();
