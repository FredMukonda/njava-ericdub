// findcoef: in an equation where the coefficients are given by default (car1,...,carn) find the last coefficient in this equation and infer the names of the coefficients
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.findcoef("a1+a2*x1+(a3-a2)*x2+(a4-a3)*a5b", "a").show();
// returns ['a1';'a2';'a3';'a4']. The main usage is in econometric functions where the user must give the text of an equation (nls, twosls, threesls,...).
