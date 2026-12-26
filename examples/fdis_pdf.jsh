// fdis_pdf: returns pdf at x of the F(a,b) distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.fdis_pdf(new double[][]{{2.1, 3.4, 5.1}}, 2, 52);
x.show();

// Returns the vector of probabilities that a Fisher(2,52) is greater than 2.1, 3.4 and 5.1 respectively.
