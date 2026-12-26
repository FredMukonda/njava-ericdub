// diff_date: Computes the number of observations between 2 dates
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var d = EricDub.diff_date("1995a", "1985a");
d.show();
// gives 10
d = EricDub.diff_date("1987q4", "1985q2");
d.show();
// gives 10 too
d = EricDub.diff_date("72m1", "83m12");
d.show();
// gives  -143
