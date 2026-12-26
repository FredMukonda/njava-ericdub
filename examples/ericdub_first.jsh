// ericdub_first: first steps with EricDub
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

// ===== Step 1: data that come with the package =====
EricDub.databases();                       // the names of the data bases
EricDub.load("bdhenderic");                // UK money demand of Hendry and Ericsson: lm1, lp, ly, rnet
EricDub.names();                           // what is now in the workspace

// ===== Step 2: a regression on time series, by their names =====
EricDub.bounds("1964q3", "1989q2");        // the estimation period
var r = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");

// ===== Step 3: use the results in Java =====
r.fields();                                // the names of the results
double[] beta = r.vec("beta");
String.format("R2 = %.4f, first coefficient = %.4f", r.num("rsqr"), beta[0]);
r.show("pvalue");

// ===== Step 4: tests =====
var a = EricDub.arlm(r, 4);                // autocorrelation of the residuals
var w = EricDub.white(r);                  // heteroskedasticity
var c = EricDub.cusumb("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");

// ===== Step 5: charts =====
EricDub.pltseries("lm1-lp", "ly", "title=real money and income");

// ===== Step 6: find your way =====
EricDub.find("cointegration");             // functions that speak of cointegration
EricDub.functions("GARCH");                // the same with what they do
EricDub.doc("johansen");                   // arguments and results of one function
