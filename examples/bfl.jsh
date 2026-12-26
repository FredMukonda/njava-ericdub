// bfl: Temporal disaggregation using the Boot-Feibes-Lisman method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = bfl(Y,-1,1,12);");
// Example taken from function bfl_d. Provides monthly disaggregation of series Y
// (in bfl_d a vector, but it should also work if Y were a ts)
// using first differences and with the annual data equal of the sum of corresponding monthly data.
