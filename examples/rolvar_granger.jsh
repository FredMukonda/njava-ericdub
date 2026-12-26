// rolvar_granger: perform Granger (non-)causality tests for a rolling VAR
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("france_maunf_survey");
EricDub.bounds();
var resrolvar = EricDub.rolvar(6, "endo=fra_past_output;fra_exp_output", "nper=120", "start_firstbound=1990m1",
    "end_firstbound=2004m1");
resrolvar.show();
var resrolgranger = EricDub.rolvar_granger(resrolvar, "fra_exp_output", "fra_past_output");
// Example taken from function rovar_d; provides Granger non-causality test from France expected output balance to France past output balance
// using tlist result resrolvar
