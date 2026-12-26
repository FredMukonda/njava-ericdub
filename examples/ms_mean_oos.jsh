// ms_mean_oos: run out-of-sample an estimated Markov-switching VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("anas");

EricDub.bounds("1984m2", "2001m12");
EricDub.let("nb_states", 3);
EricDub.let("switch_var", 1);   // variances are not switching
EricDub.let("var_opt", 1);   // heteroskedastik var-cov matrix

var r1 = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "datation=datation_bb",
    "opt_func=optim");

EricDub.bounds("2002m1", "2003m1");
var r2 = EricDub.ms_mean_oos(r1,
    new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"});
// the ms_mean result stored in tlist r1 is run on the (out-of-) sample '2002m1' to '2003m1'
