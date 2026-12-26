// pltms_yyhat: plots the original and adjusted endogenous variables from a Markov Swiching (ms) regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");

EricDub.bounds("1967m4", "2004m2");

EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);   // variances are switching
EricDub.let("var_opt", 3);   // unrestricted var-cov matrix

var res = EricDub.ms_reg("100*(log(us_revu)-lagts(2,log(us_revu)))",
    new String[]{"100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))", "100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))", "100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))"},
    "cte", EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "noprint");

// now plot the y and y adjusted
EricDub.pltms_yyhat(res);
