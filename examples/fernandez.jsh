// fernandez: Temporal disaggregation using the Fernandez method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = fernandez(Y,x,'ta=-1');");
// Example taken from function fernandez_d.
// Provides quarterly disaggregation of (22 x 1) matrix Y (representing annual Spanih exportations)
// with (88x1) matrix x.
// Annual series are built by summing quarterly series (ta=-1);
// the order of aggregation is determined by the function.
