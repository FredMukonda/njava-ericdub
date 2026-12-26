// lastyvol_2_baseprice: the price of previous year from series expressed in volume at a base year
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cons");
// calculates the manufacturing consumption at last year prices
var P3M_DIM_7 = EricDub.ann_overlap_2_lastyvol(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_7.show();
// calculates last year prices of the manufacturing consumption
var P3M_DIM_0 = EricDub.lastyvol_2_baseprice(P3M_DIM_7, EricDub.get("P3M_DIM_3"), 2014);
P3M_DIM_0.show();
