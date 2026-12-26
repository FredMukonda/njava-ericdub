// vech_gauss: mimics gauss function vech, that a creates a column vector by stacking columns of x on and below the diagonal. Note that the conventions are not the same as for grocer function vech
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("v=1:5;mat=v'*v;vh=vech_gauss(mat)");
// mat is a (5 x 5) symmetric matrix. vh is the corresponding (15 x 1) vectorisation.
