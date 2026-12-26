// norm_rnd: random multivariate vector based on var-cov matrix sig
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.norm_rnd(new double[][]{{1, 0.5}, {0.5, 2}}, 1000);
x.show();
