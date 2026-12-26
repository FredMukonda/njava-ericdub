// prtauto_multi: prints the sub-results named namemod in a tlist provided by automatic when there can be several regressions in the namemod field
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

EricDub.bounds("1964q3", "1989q2");
// column HE in table 9 of Hendry and Krozlig paper
// r=ols('delts(lm1-lp)','lagts(lm1-lp-ly)','delts(lp)','rnet','delts(lagts(lm1-lp-ly))','cte')

// this example allows the user to recover
// the results of columns Final model A and Final model B
// in table 9 of Hendry and Krozlig paper

var r1 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp))",
    "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))", "delts(ly)",
    "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))", "delts(delts(lp))",
    "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "const", "prt=nothing");

EricDub.prtauto_multi(r1, "stage 1 models", true, true);
// displays on screen (no fifth argument) stage 1 models results including specification tests,
// and the path corresponding to the models.

EricDub.prtauto_multi(r1, "stage 2 models", true, false);
// Displays on screen (no fifth argument) stage 2 models results including specification tests,
// but without giving the path corresponding to the models.
