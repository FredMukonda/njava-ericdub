// dynfore_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
// set the estimation bounds
EricDub.bounds("1964q3", "1989q2");

// estimate the model by ols and save the results in the tlist
// rols; names are entered between quotes, in order that their
// names appears on the printed results

var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte");

var p = EricDub.dynfore(rols, "lm1", new String[]{"1985q1", "1988q4"});
p.show();

EricDub.let("p", p);
EricDub.pltseries("delts(lm1)", "delts(p)", "title=variation in log(UK M1)", "leg=observed;simulated");
p.show();
