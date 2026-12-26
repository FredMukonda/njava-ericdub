// hpfilter: Hodrick Prescott filter
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("Fra_GDP");
var Xf = EricDub.hpfilter("Fra_GDP", 1600);
Xf.show();
// This example provides the traditional Hodrick-Prescott filtering of a the French quarterly GDP with parameter lambda=1600.
