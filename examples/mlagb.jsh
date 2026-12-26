// mlagb: generates a matrix of n lags from a matrix (or vector) containing a set of vectors (For use in var routines)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';y = mlagb([x1 x2],2,4)");
// returns:

// !   4.    4.    4.    4. !
// !   1.    1.    4.    4. !
// !   1.    2.    1.    1. !
// !   1.    3.    1.    2. !
// !   1.    4.    1.    3. !
// !   1.    5.    1.    4. !
// !   1.    6.    1.    5. !

EricDub.let("nlag", 2);
var xlag = EricDub.mlagb(EricDub.get("y"), EricDub.get("nlag"));
// Example taken from function var1: takes all lags from 1 to nlag of endogenous variables in the var to form the matrix of regressors.
