// svar_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// provides a demon for function svar
// date are taken from Breitung J, Br uggemann R, and L utkepohl H (2004),
// Structural vector autoregressive modeling and  impulse responses,
// Applied Time Series Econometrics, Cambridge University Press

EricDub.load("breitung_et_al");
var var_breit = EricDub.VAR(4, "endo=ly;lm;ir");

EricDub.let("Def_A0", new String[]{"A(2,1)=param(1)", "A(3,1)=param(2)", "A(3,2)=param(3)"});
EricDub.let("Def_B0", new String[]{"B(1,1)=param(4)", "B(2,2)=param(5)", "B(3,3)=param(6)"});
var rsvar1 = EricDub.svar(var_breit, EricDub.get("Def_A0"), EricDub.get("Def_B0"));

EricDub.let("Def_A0", new String[]{"A(2,1)=param(1)", "A(2,3)=param(2)", "A(3,1)=param(3)"});
EricDub.let("Def_B0", new String[]{"B(1,1)=param(4)", "B(2,2)=param(5)", "B(3,3)=param(6)"});
var rsvar2 = EricDub.svar(var_breit, EricDub.get("Def_A0"), EricDub.get("Def_B0"));

EricDub.let("Def_A0", new String[]{"A(2,3)=param(1)", "A(3,1)=param(2)"});
EricDub.let("Def_B0", new String[]{"B(1,1)=param(3)", "B(2,2)=param(4)", "B(3,3)=param(5)"});
var rsvar3 = EricDub.svar(var_breit, EricDub.get("Def_A0"), EricDub.get("Def_B0"));
