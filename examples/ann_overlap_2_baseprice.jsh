// ann_overlap_2_baseprice: calculates the price of previous year from series expressed in volume at the chained prices of the previous year
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the quarterly data on French consumption published in Februray 2022 by Insee
EricDub.load("fra_cons");
// calculate the previuops year price of manufacturing consumption
var P3M_DIM_0 = EricDub.ann_overlap_2_baseprice(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_0.show();
