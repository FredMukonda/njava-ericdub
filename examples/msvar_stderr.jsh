// msvar_stderr: from a MSVAR estimation, compute hessian, gradians, stdev, tstat, pvalues and print parameters, adapted courtesy of Thierry Roncalli (1995)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");
EricDub.bounds("1967m4", "2004m2");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);
EricDub.let("var_opt", 3);
var r = EricDub.ms_var("cte", 3, "100*(log(us_revu)-lagts(2,log(us_revu)))", EricDub.get("nb_states"),
    EricDub.get("switch_var"), EricDub.get("var_opt"), "prt=initial;final", "transf=stud");
r = EricDub.MSVAR_stderr(r, 0.001);
r.show();

// In this example, the second order moments are re-estimated using a larger increment than the one used to estimate the ms_var model (1e-5).
