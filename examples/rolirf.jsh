// rolirf: Calculates Impulse Response Function for rolling VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("france_maunf_survey");
EricDub.bounds();
var resrolvar = EricDub.rolvar(6, "endo=fra_past_output;fra_exp_output", "nper=120", "start_firstbound=1990m1",
    "end_firstbound=2004m1");
resrolvar.show();
var resirf = EricDub.rolirf(resrolvar, 20);
resirf.show();
// Example taken from function rovar_d; after estimating rolling VAR estimates with France past output balance and France expected output balance
// with estimations starting in 1990m1 for 120 periods, then in 1990m2 for 120 periods ... until 2004m1 for 120 periods
// and 6 lags, calculates the corresponding IRFs until the 20th period
