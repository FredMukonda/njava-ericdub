// dchange_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// performs Pesaran and Timmermann test on French business survey
// answers :
// . pp   = level of past own production
// . fp   = level of futur own production
// test if change in "fp" are a good predictors of change in "pp" 3 month laters

EricDub.load("BusinessSurvey");

// performs first differences
var dpp = EricDub.delts(EricDub.get("pp"));
var dpf = EricDub.delts(EricDub.get("fp"));
EricDub.bounds();
EricDub.let("dpp", dpp);
EricDub.let("dpf", dpf);
var rd = EricDub.dchange("dpp", "lagts(3,dpf)");
rd.show();
