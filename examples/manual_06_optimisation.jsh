// The commands of chapter 6 of the manual of Grocer (optimisation)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 2 minutes.
EricDub.clear();   // an empty workspace

// data of the Nist problem 'Misra1'
EricDub.let("y", new double[]{10.07, 14.73, 17.94, 23.93, 29.61, 35.18, 40.02, 44.82, 50.76, 55.05, 61.01, 66.4,
    75.47, 81.78});
EricDub.let("x", new double[]{77.6, 114.9, 141.1, 190.8, 239.9, 289, 332.8, 378.4, 434.8, 477.3, 536.8, 593.1,
    689.1, 760});
EricDub.run("""
function valf=f(b)
   valf=sum((y-b(1)*(1-exp(-b(2)*x))).^2)
endfunction
function [valf,valg,ind]=fg(b,ind)
   valf=sum((y-b(1)*(1-exp(-b(2)*x))).^2)
   valg=2*[-(1-exp(-b(2)*x)) , -b(1).*x.*exp(-b(2)*x)]'*(y-b(1)*(1-exp(-b(2)*x)));
endfunction
""");
EricDub.let("b0", new double[]{250, 5.0E-4});
EricDub.optimg(EricDub.eval("f"), EricDub.eval("fg"), EricDub.get("b0"));
EricDub.run("""
[valf,b1,valg]=optimg(f,fg,[500.;0.0001 ])
[valf,b1,valg]=optimg(f,fg,[500.;0.0001],',''ar'',1000,1000,sqrt(%eps),%eps')
[valf,b1,valg]=optimg(f,fg,[500.;0.0001],',''ar'',1000,1000,sqrt(%eps),%eps',',%eps,100')
[valf,b1,valg]=optimg(f,fg,[500.;0.0001],',''ar'',1000,1000,sqrt(%eps),%eps',',%eps,100',sqrt(%eps))
""");
EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
EricDub.let("nb_states", 3);
EricDub.let("switch_var", 1);   // variances are not switching
EricDub.let("var_opt", 1);   // heteroskedastik var-cov matrix
var r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "datation=datation_bb");
r.get("grad").show();
r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    EricDub.get("nb_states"), EricDub.get("switch_var"), EricDub.get("var_opt"), "transf=stud",
    "datation=datation_bb", "opt_convg=0");
