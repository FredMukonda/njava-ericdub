// beta_pdf: pdf of the beta(a,b) distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x=[0.1:0.1:0.9]'");
var y = EricDub.beta_pdf(EricDub.get("x"), 10, 5);
y.show();
