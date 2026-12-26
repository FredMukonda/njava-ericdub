// lastyvol_2_baseprice_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cons");
// calculates the manufacturing consumption at last year prices
var P3M_DIM_7 = EricDub.ann_overlap_2_lastyvol(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_7.show();
var P3M_DIM_0B = EricDub.lastyvol_2_baseprice(P3M_DIM_7, EricDub.get("P3M_DIM_3"), 2014);
P3M_DIM_0B.show();
P3M_DIM_0B.show();
