// add_an_overlap: 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the quarterly data on French consumption published in Februray 2022 by Insee
EricDub.load("fra_cons");
// build the consumption in industrial products from the one in manufacturing and energy
var ind_cons = EricDub.add_ann_overlap(List.of(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DIM_7CH")),
    List.of(EricDub.get("P3M_DE_3"), EricDub.get("P3M_DIM_3")), 2014);
ind_cons.show();
// build the ratio of the original to rebuilt series of housholds'' consumption of industrial products
// (note: there can be slight discrepancies because Insee uses non seasonlly adjusted annual weights
// but only published seasonnaly adjusted series)
System.out.println("ratio of the original to rebuilt series of housholds' consumption of industrial products:");
EricDub.let("ind_cons", ind_cons);
EricDub.run("disp(ind_cons/P3M_DI_7CH)");
