// ms_reg_oos: run out-of-sample an estimated Markov-switching regression model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");
EricDub.bounds("1967m4", "2002m12");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);   // variances are switching
EricDub.let("var_opt", 3);   // unrestricted var-cov matrix

var r = EricDub.ms_reg("100*(log(us_revu)-lagts(2,log(us_revu)))",
    new String[]{"100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))", "100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))", "100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))"},
    "cte", EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "prt=initial;final");

EricDub.bounds("2002m12", "2004m3");
var roos = EricDub.ms_reg_oos(r, "100*(log(us_revu)-lagts(2,log(us_revu)))",
    new String[]{"100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))", "100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))", "100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))"},
    "cte");
// the ms_reg result stored in tlist r is run on the (out-of-) sample '2002m12' to '2004m3'
