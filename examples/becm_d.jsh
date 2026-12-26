// becm_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example of using bvar to estimate a
// vector autoregressive model,taken from

EricDub.load("datajpl");   // load Le Sage matlab data

EricDub.let("nlag", 2);   // number of lags in var-model
EricDub.let("tight", 0.1);
EricDub.let("decay", 1);
EricDub.let("weight", 0.5);   // symmetric weights
// now the example given in Le Sage book (chap 5 p.128-129)
var results = EricDub.becm(EricDub.get("nlag"), EricDub.get("tight"), EricDub.get("weight"), EricDub.get("decay"),
    "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "exo_st=const");

// this is an example of using 1st-order contiguity
// of the states as weights as in LeSage and Pan (1995)
// `Using Spatial Contiguity as Bayesian Prior Information
// in Regional Forecasting Models'' International Regional
// Science Review, Volume 18, no. 1, pp. 33-53, 1995.

EricDub.run("""
w = [1.0  1.0  1.0  0.1  0.1  0.1  0.1  0.1
     1.0  1.0  1.0  1.0  1.0  0.1  0.1  0.1
     1.0  1.0  1.0  0.1  1.0  0.1  1.0  1.0
     0.1  1.0  0.1  1.0  1.0  0.1  0.1  0.1
     0.1  1.0  1.0  1.0  1.0  1.0  0.1  1.0
     0.1  0.1  0.1  0.1  1.0  1.0  0.1  1.0
     0.1  0.1  1.0  0.1  0.1  0.1  1.0  0.1
     0.1  0.1  1.0  0.1  1.0  1.0  0.1  1.0];
""");
// estimate the model
EricDub.let("nlag", 2);   // number of lags in var-model
EricDub.let("tight", 0.1);
EricDub.let("decay", 0.1);
EricDub.let("weight", 0.5);   // symmetric weights

// results = bvar(y,nlag,tight,w,decay);
results.show();
