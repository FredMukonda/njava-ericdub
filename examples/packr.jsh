// packr: function that mimics gauss function packr: deletes the rows of a matrix that contain any missing values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("v=[ones(7,1) [1:7]'] ;v(3,2)=%nan;w= packr(v)");
// returns:
// w  =
// !   1.    1. !
// !   1.    2. !
// !   1.    4. !
// !   1.    5. !
// !   1.    6. !
// !   1.    7. !
