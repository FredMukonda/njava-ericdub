// ologit: compute multivariate ordered logit regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gunther");
var res = EricDub.ologit("rrating", new String[][]{{"asset", "equ", "growth", "loa", "metro", "prl"}});
// Example taken from ologit_d, provides the ordered multivariate logit regression
// of variable 'rrating' (ratings of credit institutions)
// on variables 'ass' (logarithm of assets), 'equ' (equity to assets ratio),
// growth (GDP growth rate of the state where the bank is operating),
// 'loa' (loans to assets ratio), 'metro' (1 if metropolitan statistic area)
// and 'prl' (no performing loans to total loans ratio),
// all variables taken from a database provided by J. Gunther (Gunther J. (1999):
// "Between a rock and a hard place: the CRA-safety and soundness pinch",
// Federal Reserve Bank of Dallas, Economic and Financial Review, Second Quarter 1999).
