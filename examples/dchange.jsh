// dchange: compute test of accuracy of forecast of direction of change
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");

// performs first differences
var dpp = EricDub.delts(EricDub.get("pp"));
var dpf = EricDub.delts(EricDub.get("fp"));
EricDub.bounds();
EricDub.let("dpp", dpp);
EricDub.let("dpf", dpf);
var rd = EricDub.dchange("dpp", "lagts(3,dpf)");
// Example taken from function dchange(): tests in french business survey if changes in
// "level of future own production" are a good predictor of that of "level of past own production".
