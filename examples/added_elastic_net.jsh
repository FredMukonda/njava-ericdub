// added_elastic_net: lasso and elastic net
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

// which lags of prices, income and the interest rate matter for money growth?
String[] x = new String[12];
for (int i = 0; i < 4; i++) {
    x[i] = "lagts(" + (i + 1) + ",delts(lm1))";
    x[4 + i] = "lagts(" + i + ",delts(lp))";
    x[8 + i] = "lagts(" + i + ",rnet)";
}
var lasso = EricDub.elastic_net(1.0, 5, "delts(lm1)", x);
var net = EricDub.elastic_net(0.5, 5, "delts(lm1)", x);
