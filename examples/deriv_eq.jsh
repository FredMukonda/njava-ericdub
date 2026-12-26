// deriv_eq: provide the derivative of a function with respect to a variable x
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("eq", "a*x^2+b*sin(0.5*x)");
var an_eq = EricDub.analyse_eq(EricDub.get("eq"));
EricDub.let("an_eq", an_eq);
EricDub.run("[eqd,reseq_d]=deriv_eq(an_eq,'x');");
EricDub.get("eqd").show();
var eqd2 = EricDub.deriv_eq(EricDub.get("reseq_d"), "x");
eqd2.show();
