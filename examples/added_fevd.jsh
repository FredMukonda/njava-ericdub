// added_fevd: impulse responses and variance decomposition of a VAR
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");               // investment, income and consumption in Germany, Lutkepohl
EricDub.bounds("1960q4", "1978q4");

// ===== Step 1: the VAR =====
var v = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");

// ===== Step 2: impulse responses, with 95% bands =====
var asymptotic = EricDub.irf(v, 10);
var bootstrap = EricDub.irf(v, 10, "meth=bootstrap");

// ===== Step 3: which shock explains the forecast errors, one to ten quarters ahead? =====
var d = EricDub.fevd(v, 10);
d.matrix("share");       // row i + 3 * (h - 1): variable i at horizon h; columns: the shocks

// ===== Step 4: a structural VAR: income reacts at once to investment only, consumption to both =====
var A = new String[]{"A(2,1)=param(1)", "A(3,1)=param(2)", "A(3,2)=param(3)"};
var B = new String[]{"B(1,1)=param(4)", "B(2,2)=param(5)", "B(3,3)=param(6)"};
var s = EricDub.svar(v, A, B);
EricDub.irf(s, 10);      // the bands come from the bootstrap
EricDub.fevd(s, 10);     // the same shares, because this structure is the Choleski order
