// trend: produce a vector equal to a time-trend with exponentiation p exponentiation p
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var ext = EricDub.trend(2, 10);
ext.show();
// returns
// !   1.   !
// !   4.   !
// !   9.   !
// !   16.  !
// !   25.  !
// !   36.  !
// !   49.  !
// !   64.  !
// !   81.  !
// !   100. !
