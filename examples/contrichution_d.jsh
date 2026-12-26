// contrichution_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cons");
var cont_P3M_DE = EricDub.contrichution(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DE_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DE.show();
var cont_P3M_DIM = EricDub.contrichution(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DIM_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DIM.show();
EricDub.let("cont_P3M_DE", cont_P3M_DE);
EricDub.let("cont_P3M_DIM", cont_P3M_DIM);
EricDub.prtts("100*growthr(P3M_DI_7CH)", "100*cont_P3M_DE", "100*cont_P3M_DIM");
cont_P3M_DE.show();
