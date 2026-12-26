// rolvar_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("france_maunf_survey");
EricDub.bounds();
var resrolvar = EricDub.rolvar(6, "endo=fra_past_output;fra_exp_output", "nper=120", "start_firstbound=1990m1",
    "end_firstbound=2004m1");
resrolvar.show();
var resrolgranger = EricDub.rolvar_granger(resrolvar, "fra_exp_output", "fra_past_output");
var resirf = EricDub.rolirf(resrolvar, 20);
resirf.show();
EricDub.let("resirf", resirf);
EricDub.run("pltrolirf_3d(resirf,2,1,1:12:169,1:21)");
resrolvar.show();
