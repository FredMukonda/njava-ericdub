// mainf: Infinite Moving average representation of an ARMA process, supposed to be written: (1-ar(L))xt = ma(L) ut
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var m = EricDub.mainf(new double[][]{{0.5, 0.2}}, new double[][]{{1, -0.3, -0.4}}, 200);
m.show();
// Calculates the 200 first terms of the Infinite Moving AverageRepresentation of the ARMA process :
// (1-0.5*L-0.2*L^2) xt= (1-0.3*L-0.4*L^2) et

m = EricDub.mainf(new double[][]{{0.5, 0.2}}, new double[][]{{1, -0.3, -0.4}});
m.show();

// calculates the 200 first terms of the Infinite Moving Average Representation of the same ARMA process.
