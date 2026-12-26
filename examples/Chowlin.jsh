// Chowlin: Temporal disaggregation using the Chow-Lin method (high level function with vectors, matrices or ts and the possibility of default parmaters)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = chowlin('Y','x','ta=-1','typemin=wls')");
// Example taken from function chowlin_d. Provides monthly disaggregation of series Y
// (in chowlin_d a vector, but it should also work if y were a ts)
// through weighted least squares maximisation and with the annual data equal to the sum of corresponding monthly data.
