// banerji_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// test the leading profile of belgium business climate
// over french one since the 90's

EricDub.load("BusinessClimate");

// performs bry-boschan turning points dating procedure
EricDub.bounds("1990m1", "2005m5");
var rbe = EricDub.brybos("clim_be", "proc='bb'");
var rfr = EricDub.brybos("clim_fr", "proc='bb'");
EricDub.bounds();

// French business climate is the reference serie
var Pr = rfr.get("P");
var Tr = rfr.get("T");
var Pt = rbe.get("P");
var Tt = rbe.get("T");

// banerji with 4 month lead
var rba = EricDub.banerji(Pr, Tr, Pt, Tt, "lead=4");
rba.show();
