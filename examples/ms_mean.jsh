// ms_mean: estimate a Markvov Switching (MS) mean-variance model by the maximum likelihood method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
EricDub.let("nb_states", 3);
EricDub.let("switch_var", 1);
EricDub.let("var_opt", 1);
var r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "datation=datation_bb");
// This example is taken from function ms_mean_d.
// The endogenous variables are 'delts(log(construc))', 'delts(log(ipi))', 'delts(log(helpwanted))' and 'delts(log(revu))'.
// There are 3 states, the variances are not switching (switch_var=1) and the var-cov matrix is heteroskedastic (var_opt=1).
// Two optional arguments have been given: 'transf= stud' which means that variables are studentuzed before estimation
// and 'datation=datation_bb' which means that the an priori datation (provided by Benoit Bellone) is given.
