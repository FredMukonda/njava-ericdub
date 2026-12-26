// explone: explode several variables into matrices, names and define corresponding bounds
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("[y,namey,prests,b]=explone(list('lm1','lp',ly),['1964q1' ; '1988q4'],'endogenous')");
// results in (100 x 3) y matrix (not reported here) and the following results for the other variables:
// b  =
// !1964q1  !
// !        !
// !1988q4  !

// prests  =
// T
// namey  =
// !lm1         !
// !            !
// !lp          !
// !            !
// !endogenous  !
