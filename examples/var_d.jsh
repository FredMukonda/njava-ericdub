// var_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example of using var to estimate a
// vector autoregressive model,taken from
// "Introduction to multiple time series analysis"
// by Helmut Lutkepohl (chapter 3)

// importexcel('c:/scilab-2.6/scied/grocer/varsci/lutk1.csv',";",'c:/scilab2.5/scied/varsci/lutk1.dat')

EricDub.load("lutk1");

EricDub.bounds("1960q4", "1978q4");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
// a calculation with orthogonized residuals and asymptotic confidence band
var resirf = EricDub.irf(results, 10, "mres=chol1", "meth=asym");
EricDub.pltirf1(resirf);
System.out.println("Press a key to continue");
EricDub.run("halt();");
// a calculation with original resiudals and Monte-Carlo confidence band
resirf = EricDub.irf(results, 10, "mres=original", "meth=bootstrap", "niter=1000");
EricDub.pltirf1(resirf);
System.out.println("Press a key to continue");
EricDub.run("halt();");
// a calculation with 1-sigma orthogonalized residuals and Monte-Carlo confidence band
resirf = EricDub.irf(results, 10, "mres=chol2", "meth=bootstrap", "niter=1000");
EricDub.pltirf1(resirf);
results.show();
