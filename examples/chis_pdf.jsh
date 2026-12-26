// chis_pdf: returns the pdf at x of the chisquared(n) distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var y = EricDub.chis_pdf(EricDub.eval("[1:4]"), 2);
y.show();
// Provides the (1x4) vectors of probabilities that a chi-square is greater than 1, 2, 3 and 4 respectively.
y = EricDub.chis_pdf(EricDub.eval("[1:4]"), EricDub.eval("2*ones(1,4)"));
y.show();
// Do exactly the same thing
