// xpnd1: mimics gauss function xpnd
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("v=1:5;mat=v'*v;vh=vech_gauss(mat);matr=xpnd1(vh,5);matr-mat");
// mat is a (5 x 5) symmetric matrix. vh is the corresponding (15 x 1) vectorisation. You can check that mat and matr are the same.
