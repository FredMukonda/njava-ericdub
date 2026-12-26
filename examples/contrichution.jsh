// contrichution: calculates the contribution to an aggregate of a variable, both expressed in volume at the chained prices of the previous year, using the formula deviced by the French quarterly national accountants
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the quarterly data on French consumption published in Februray 2022 by Insee
EricDub.load("fra_cons");
// calculates the contribution of energy consumption to consumption of industrial products
var cont_P3M_DE = EricDub.contrichution(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DE_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DE.show();
// calculates the contribution of manufacturing consumption to consumption of industrial products
var cont_P3M_DIM = EricDub.contrichution(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DIM_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DIM.show();
// shows the growth rate of consumption of industrial products, the contribution of energy consumption
// and the contribution of manufacturing consumption (all in %)
EricDub.let("cont_P3M_DE", cont_P3M_DE);
EricDub.let("cont_P3M_DIM", cont_P3M_DIM);
EricDub.prtts("100*growthr(P3M_DI_7CH)", "100*cont_P3M_DE", "100*cont_P3M_DIM");
