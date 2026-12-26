// ms_reg: estimate a Markvov Switching (MS) regression model by the maximum likelihood method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 2 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("us_revu");
EricDub.bounds("1967m4", "2004m2");
EricDub.let("nb_states", 2);
EricDub.let("switch_var", 2);
EricDub.let("var_opt", 3);
var r = EricDub.ms_reg("100*(log(us_revu)-lagts(2,log(us_revu)))",
    new String[]{"100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))", "100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))", "100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))"},
    "const", EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "prt=initial;final");
// This example is taken from function ms_reg_d.
// The endogenous variable is '100*(log(us_revu)-lagts(2,log(us_revu)))'.
// The non switching exogenous variables are '100*(lagts(1,log(us_revu))-lagts(3,log(us_revu)))',
// '100*(lagts(2,log(us_revu))-lagts(4,log(us_revu)))' and '100*(lagts(3,log(us_revu))-lagts(5,log(us_revu)))'.
// The switching exogenous variables is here the constant. There are 2 states, the variances are switching (switch_var=2) and the var-cov matrix is unrestricted(var_opt=3). Two optional arguments have been given: 'transf= stud' which means that variables are studentuzed before estimation and 'prt=initial;final' which means that sarting values and final results are both printed.

EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
r = EricDub.ms_reg(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    List.of("diff", "lagts(delts(log(construc)))", "lagts(delts(log(ipi)))", "lagts(delts(log(helpwanted)))", "lagts(delts(log(revu)))"),
    "const", 2, 2, 1);
// This example takes the 4 variables from the 'anas' database,
// and estimates a MS model where all variables, once differentiated, follow an AR(1)+constant.
// The non switching variables are the autoregressive parts of the AR.
// Since they are obviously different for each endogenous variable,
// 2nd argument is a list with first element the keyword 'diff',
// For each regression, the constant is supposed to switch.
// Since it is the same variable for each regression, 3rd argument in the function is simply 'const'.
// The # of states is set to 2 (4th argument), the variances are supposed to swicth
// (5th is set to 2, the number of states), the variance matrix is heteroskedstik.

EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
r = EricDub.ms_reg(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    List.of("diff", "lagts(delts(log(construc)))", "lagts(delts(log(ipi)))", EricDub.EMPTY, "lagts(delts(log(revu)))"),
    List.of("diff", "const", "const", new String[]{"const", "lagts(delts(log(helpwanted)))"}, "const"), 2, 2,
    1);
// This example is the same as second one, except for the autoregressive coefficient
// for variable 'delts(log(helpwanted))' which is now supposed to switch from one state to another:
// this imposes to define the third argument as a list, starting with the keyword 'diff'
// and with the exogenous variables for each regression entered as 2nd to 5th element of the list.
