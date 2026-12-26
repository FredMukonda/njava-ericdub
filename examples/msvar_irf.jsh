// msvar_irf: provide the impulse response functions (irf) from a Markov-switching VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 2 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("anas");

EricDub.bounds("1984m2", "2003m1");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);
EricDub.let("var_opt", 3);

// the most interesting case: AR coefficients are swicthing
var r1 = EricDub.ms_var("all", 2, new String[]{"delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"));
var resirf1 = EricDub.msvar_irf(r1, 10);
resirf1.show();
EricDub.let("resirf1", resirf1);
EricDub.run("pltmsirf1(resirf1)");
// the case when only constants and variances switch
var r2 = EricDub.ms_var("const", 2, new String[]{"delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"));
var resirf2 = EricDub.msvar_irf(r2, 10);
resirf2.show();
EricDub.let("resirf2", resirf2);
EricDub.run("pltmsirf1(resirf2)");
// the case when only constants switch
EricDub.let("switch_var", 1);
var r3 = EricDub.ms_var("const", 2, new String[]{"delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"));
var resirf3 = EricDub.msvar_irf(r3, 10);
resirf3.show();
EricDub.let("resirf3", resirf3);
EricDub.run("pltmsirf1(resirf3)");
