// varma: estimate a VARMA model using E4 functions the ARMA model has the following form: AR(L)*ARS(L^s) y = MA(L)*MAS(L^s) e [+G(L)X] where L is the lag operator, X is an optional vector of exogenous variable
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");
var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
var results = EricDub.varma(elec_cons, EricDub.EMPTY, EricDub.EMPTY, 0, 0, 0, 12);

// Provides the estimation of a VARMA model without AR part and without exogenous variables (in particular without constant)
// Series are monthly and starting values for the 3 estimated parameters (the first MA parameter, the first
// seasonal MA and the variance of residuals) are all 0.
