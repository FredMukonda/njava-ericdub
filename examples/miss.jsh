// miss: function that mimics gauss function miss: converts to NA prespecified values in a matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';v = miss([x1 x2],7)");
// returns:
// v  =
// !   1.    1. !
// !   1.    2. !
// !   1.    3. !
// !   1.    4. !
// !   1.    5. !
// !   1.    6. !
// !   1.  %Nan !
