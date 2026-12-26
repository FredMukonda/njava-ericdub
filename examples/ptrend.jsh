// ptrend: produce an explanatory variables matrix containing a polynomial time-trend
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var ext = EricDub.ptrend(2, 10);
ext.show();
// retruns
// ext =
// !   1.    1.     1.   !
// !   1.    2.     4.   !
// !   1.    3.     9.   !
// !   1.    4.     16.  !
// !   1.    5.     25.  !
// !   1.    6.     36.  !
// !   1.    7.     49.  !
// !   1.    8.     64.  !
// !   1.    9.     81.  !
// !   1.    10.    100. !

EricDub.load("bdhenderic");
var r = EricDub.ols("lm1", "ptrend(1,length(series(lm1)))");
// regress lm1 on a constant an a trend
