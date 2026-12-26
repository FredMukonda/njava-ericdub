// chowlin_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of chowlin()
// Temporal disaggregation with indicators.
// Chow-Lin method
// Low-frequency data: Spain's Exports of Goods. 1995 prices

EricDub.load("xesp");

EricDub.run("[y,res] = chowlin('Y','x','ta=-1','typemin=wls');");
EricDub.pltseries(EricDub.get("y"), "styleg=2", "window=1");

EricDub.run("[y,res] = chowlin('Y','x','ta=-1','typemin=llike');");
EricDub.pltseries(EricDub.get("y"), "styleg=2", "window=2");
EricDub.get("y").show();
