// ols: the most general function performing least-squares regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
// performs ols for Hendry and Ericsson (1991) equation 6

rols = EricDub.ols("delts(lm1-lp)",
    new String[][]{{"delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const"}});
// same results as previous call to ols

rols = EricDub.ols(EricDub.eval("delts(lm1-lp)"), EricDub.eval("delts(lp)"),
    EricDub.eval("delts(lagts(1,(lm1-lp)-ly))"), EricDub.get("rnet"), EricDub.eval("lagts(1,(lm1-lp)-ly)"),
    "const");
// same results as 2 previous calls to ols, except that the third example does not keep the names of the variables,
// which are named 'endogenous', 'exogenous # 1', 'exogenous # 2', 'exogenous # 3', 'exogenous # 4', 'exogenous # 5'.

rols = EricDub.ols(EricDub.eval("delts(lm1-lp)"), EricDub.eval("delts(lp)"),
    EricDub.eval("delts(lagts(1,(lm1-lp)-ly))"), EricDub.get("rnet"), EricDub.eval("lagts(1,(lm1-lp)-ly)"),
    "const", "noprint");
// same results as 2 first calls to ols, except that the results are not displayed on screen
// (this can be done later by typing prtuniv(rols)).

EricDub.run("""
y=grand(100,1, 'nor',0,1);
x=grand(100,4, 'nor',0,1);
""");
EricDub.ols("y", "x");

EricDub.ols(EricDub.get("y"), EricDub.get("x"));
// same results as above, except that the endogenous variables 'endogenous' instead of y and the exogenous variables
// 'exogenous # 1', 'exogenous # 2', 'exogenous # 3', 'exogenous # 4' instead of 'x_1', 'x_2', 'x_3', 'x_4'.

var r = EricDub.ols("lm1-lp", "ly", "delts(lp)", "rnet", "lagts(lm1-lp)", "lagts(2,lm1-lp)", "lagts(rnet)",
    "saturate(0.01)");
// an example with indicator saturation at size 0.01 (1%)
