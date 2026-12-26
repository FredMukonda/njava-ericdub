// shiftr: mimics gauss shiftr function
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("A = matrix([1:15],3,5);B=shiftr(A,[2 3 -2],0)");
// returns:
// B  =
// !   0.    0.     1.     4.    7. !
// !   0.    0.     0.     2.    5. !
// !   9.    12.    15.    0.    0. !
