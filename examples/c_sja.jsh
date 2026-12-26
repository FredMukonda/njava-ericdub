// c_sja: find critical values for Johansen maximum eigenvalue statistic
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var s = EricDub.c_sja(4, 1);
s.show();
// provides Johansen maximum eigenvalue statistic with 4 zero eignevalues and a time trend in the VAR
