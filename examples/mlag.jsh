// mlag: generate a matrix of n lags from a matrix (or vector) containing a set of vectors (For use in var routines)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';y = mlag([x1 x2],2,4)");
// returns:
// !   4.    4.    4.    4. !
// !   1.    4.    1.    4. !
// !   1.    1.    2.    1. !
// !   1.    1.    3.    2. !
// !   1.    1.    4.    3. !
// !   1.    1.    5.    4. !
// !   1.    1.    6.    5. !

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const",
    "noprint");
EricDub.let("nobse", 30);
EricDub.let("rols", rols);
var elag = EricDub.mlag(EricDub.eval("rols('resid')"), EricDub.eval("nobse/6"));
// Example taken from function var1: takes the residuals from a regression and stores all lags from 1 to nobse/6 to prepare the calculation of the Box-Pierce statistics.
