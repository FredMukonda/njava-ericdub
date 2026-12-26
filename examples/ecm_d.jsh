// ecm_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demonstrate the use of ecm()
// function to estimate an error correction model
// usage: ecm_d()

EricDub.load("datajpl");

EricDub.let("nlag", 2);
var result = EricDub.ecm(EricDub.get("nlag"),
    "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia]", "exo_st=const");
result.show();
