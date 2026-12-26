// lastyvol_2_ann_overlap_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cons");
// calculates the manufacturing consumption at last year prices
var P3M_DIM_7 = EricDub.ann_overlap_2_lastyvol(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_7.show();
var P3M_DIM_7CH2 = EricDub.lastyvol_2_ann_overlap(P3M_DIM_7, EricDub.get("P3M_DIM_3"), 2014);
P3M_DIM_7CH2.show();
System.out.println("ratio of the rebuilt chained priced manufacturing consumption to the original one");
EricDub.let("P3M_DIM_7CH2", P3M_DIM_7CH2);
EricDub.run("disp(P3M_DIM_7CH2/P3M_DIM_7CH)");
P3M_DIM_7CH2.show();
