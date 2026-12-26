// tdis_pdf: returns the pdf at x of the t(n) distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.tdis_pdf(EricDub.eval("2+(([(-5):5]')/10)"), 56);
x.show();
x = EricDub.tdis_pdf(EricDub.eval("2*ones(5,1)"), new double[]{10, 100, 1000, 10000, 100000});
x.show();
