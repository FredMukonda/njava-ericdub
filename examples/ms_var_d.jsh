// ms_var_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// demo of ms_var

EricDub.load("us_revu");

EricDub.bounds("1967m4", "2004m2");

EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);   // variances are switching
EricDub.let("var_opt", 3);   // heteroskedastik var-cov matrix

var r = EricDub.ms_var("cte", 3, "100*(log(us_revu)-lagts(2,log(us_revu)))", EricDub.get("nb_states"),
    EricDub.get("switch_var"), EricDub.get("var_opt"), "prt=initial;final", "transf=stud");
r.show();
