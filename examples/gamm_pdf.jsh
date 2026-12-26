// gamm_pdf: returns the pdf at x of the gamma(a) distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var f = EricDub.gamm_pdf(EricDub.eval("[1:4]"), 2);
f.show();
// Calculates the gamma(2) probability distribution function at values 1, 2, 3 and 4 and store them in a (1x4) vector.
f = EricDub.gamm_pdf(EricDub.eval("[1:4]"), EricDub.eval("2*ones(1,4)"));
f.show();
// Does exactly the same thing.
