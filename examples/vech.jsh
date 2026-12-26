// vech: create a column vector by stacking columns of x on and below the diagonal
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.vech(EricDub.eval("[1,0.5;0.5,2]'")).show();
// returns:
// !   1.  !
// !    .5 !
// !   2.  !
