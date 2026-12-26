// olst1: ols with t-distributed errors
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
b = ones(5,1);
xmat = rand(100,4,'n');
exo = [ones(100,1),xmat];
""");
// generate t-distributed errors

EricDub.run("""
evec = tdis_rnd(100,2)*.5;
endo = exo*b+evec;
""");
// do robust t-distributed errors regression:
var lresult = EricDub.olst1(EricDub.get("endo"), EricDub.get("exo"), 1.0E-4, 1000);
