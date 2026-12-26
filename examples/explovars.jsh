// explovars: from a list of series retrieve their names or give them names if they don't have (when an element is not string), store the ts in a list, store the values of the vectors and matrices in a unique matri
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[namei,listtsi,grocer_veci,indtsi,indveci,indctei,ni,listtsmati,indtsmati]=explovars(list('delts(lm1)','rnet','const'),'exogenous')");
