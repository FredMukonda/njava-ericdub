// invpd: A dummy function to mimic Gauss invpd simply returns the inverse, with no checking for positive definiteness
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x=grand(20,3,'nor',0,1); x=x'*x;");
var Y = EricDub.invpd(EricDub.get("x"));
Y.show();
EricDub.let("Y", Y);
EricDub.run("Y*x");
