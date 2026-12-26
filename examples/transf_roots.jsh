// transf_roots: reverses roots lower than 1 in a L polynom and calculates the correction to apply to the variance of residuals
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("[AR,corrv_ar]=transf_roots([-2.4 0.8])");
// Reverses the roots of 1-2.4*L+0.8*L^2 that are lower than 1 (here it is 0.5). Provides:
// corrv_ar  =
// 0.25
// AR  =
// - 0.9    0.2
