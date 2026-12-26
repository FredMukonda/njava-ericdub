// ms_var_oos: run out-of-sample an estaimated Markov-switching VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");

EricDub.bounds("1967m4", "2002m12");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);   // variances are switching
EricDub.let("var_opt", 3);   // heteroskedastik var-cov matrix

var r = EricDub.ms_var("const", 3, "100*(log(us_revu)-lagts(2,log(us_revu)))", EricDub.get("nb_states"),
    EricDub.get("switch_var"), EricDub.get("var_opt"), "prt=initial;final", "transf=stud");

EricDub.bounds("2002m12", "2004m3");
var roos = EricDub.ms_var_oos(r, "100*(log(us_revu)-lagts(2,log(us_revu)))");
// the ms_var result stored in tlist r is run on the (out-of-) sample '2002m12' to '2004m3'
