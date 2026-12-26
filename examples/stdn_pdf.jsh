// stdn_pdf: computes the standard normal probability density for each component of x with mean=0, variance=1
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.stdn_pdf(EricDub.eval("[1,2,3,6]'"));
x.show();
