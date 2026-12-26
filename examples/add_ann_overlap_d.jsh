// add_ann_overlap_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cons");
var ind_cons = EricDub.add_ann_overlap(List.of(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DIM_7CH")),
    List.of(EricDub.get("P3M_DE_3"), EricDub.get("P3M_DIM_3")), 2014);
ind_cons.show();
System.out.println("ratio of the original to rebuilt series of households' consumption of industrial products:");
EricDub.let("ind_cons", ind_cons);
EricDub.run("disp(ind_cons/P3M_DI_7CH)");
