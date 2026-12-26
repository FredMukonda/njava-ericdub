// fac_pca1: Static factor analysis with the selection of the number of factors according to Bai-Ng information criteria
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");
var y = EricDub.explone(new String[][]{{"pp", "fp", "gpp", "gob", "fob", "in"}});
y.show();
var r = EricDub.fac_pca1(y, EricDub.eval("1:2"), 2, "no", "stan");
r.show();
// With French business survey variables, on standardized variables (option 'stan'),
// calculates the first 2 factors, stores all results for these 2 factors.
// The # of factors being imposed by the user, the Bai-Ng option is set to 'no'.
