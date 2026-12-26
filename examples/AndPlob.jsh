// AndPlob: perform the Andrews and Andrews and Ploberger stability tests, with asymptotic and bootstrapped p-values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Fra_GDP");
var rpib = EricDub.ols("delts(log(Fra_GDP))", "const", "delts(lagts(log(Fra_GDP)))", "delts(lagts(3,log(Fra_GDP)))");
var rap = EricDub.AndPlob(rpib, 0.15, 0.85);
// Provides the Andrews and Ploberger tests on French GDP from 1949 to 2010.
