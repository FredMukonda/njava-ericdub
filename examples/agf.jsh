// agf: evaluate autocovariance generating function for AR & MA at point w
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("w", 0.5);
var ac = EricDub.agf(EricDub.get("w"), new double[][]{{0.1, 0.2}}, new double[][]{{0.43, 0.21}});
ac.show();
