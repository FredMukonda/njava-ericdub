// ms_mean_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// demo of ms_mean

EricDub.load("anas");

EricDub.bounds("1984m2", "2003m1");

EricDub.let("nb_states", 3);
EricDub.let("switch_var", 1);   // variances are not switching
EricDub.let("var_opt", 1);   // heteroskedastik var-cov matrix

var r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "datation=datation_bb",
    "opt_func=optim");
var rf = EricDub.ms_forecast(r, "2003m11");
r.show();
