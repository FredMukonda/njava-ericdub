// lag: Generates lags and leads from a data matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var y = EricDub.lag(EricDub.eval("[1:8]'"), 2);
y.show();

// returns :
// !   0. !
// !   0. !
// !   1. !
// !   2. !
// !   3. !
// !   4. !
// !   5. !
// !   6. !

EricDub.let("y", y);
EricDub.run("x1=ones(7,1);x2=[1:7]';y = lag([x1 x2],1,4)");
// returns
// !   4.    4. !
// !   1.    1. !
// !   1.    2. !
// !   1.    3. !
// !   1.    4. !
// !   1.    5. !
// !   1.    6. !
