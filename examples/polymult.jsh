// polymult: function that mimics gauss function polymult polymult = Scilab function convol ! (but with greater precision)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.polymult(new double[][]{{1, 2, 1}}, new double[][]{{1, -2}}).show();
// returns
// ans  =
// !   1.    0.  - 3.  - 2. !
