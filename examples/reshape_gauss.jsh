// reshape_gauss: function that mimics gauss function reshape
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("A = 1:4;B=reshape_gauss(A,3,5)");
// returns:
// B  =
// !   1.    2.    3.    4.    1. !
// !   2.    3.    4.    1.    2. !
// !   3.    4.    1.    2.    3. !
