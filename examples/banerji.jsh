// banerji: Randomization test to evaluate the leading profile of a series against another one Test the null H0: leads are not significant
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessClimate");

// performs Bry-Boschan turning points dating procedure
EricDub.bounds("1990m1", "2005m5");
var rbe = EricDub.brybos("clim_be", "proc='bb'");
var rfr = EricDub.brybos("clim_fr", "proc='bb'");
EricDub.bounds();

// French business climate is the reference series
var Pr = rfr.get("P");
var Tr = rfr.get("T");
var Pt = rbe.get("P");
var Tt = rbe.get("T");

// banerji with 4 month lead
var rba = EricDub.banerji(Pr, Tr, Pt, Tt, "lead=4");
// This Example is taken from banerji_d(): after having performed the bry-boschan turing points dating procedure,
// the function tests the leading profile of belgium business climate over french one since the 90's.
