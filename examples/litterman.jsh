// litterman: Temporal disaggregation using the Litterman method (high level function with vectors, matrices or ts and the possibilty of default parmaters)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = litterman('Y','x','ta=-1','typemin=wls');");
// Example taken from function litterman_d. Provides quarterly disaggregation
// of (22 x 1) matrix Y (representing annual Spanih exportations) with (88 x 1) matrix x.
// Annual series are built by summing quarterly series (ta=-1); the order of aggregation is determined by the function;
// the minimisation applies to weighted least squares ('typemin=wls').
