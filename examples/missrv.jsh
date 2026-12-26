// missrv: function that mimics gauss function missrv: converts NA to prespecified values in a matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x1(2)=%nan;x1(5)=%nan;z=missrv(x1,5)");
// returns:
// z  =
// !     1.  !
// !     5.  !
// !     1.  !
// !     1.  !
// !     5.  !
// !     1.  !
// !     1.  !
