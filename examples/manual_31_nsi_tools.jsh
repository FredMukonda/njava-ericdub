// The commands of chapter 31 of the manual of Grocer (nsi tools)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("global GROCERDIR;load(GROCERDIR+'/data/fra_cpi.dat')");
var cpi_q = EricDub.carryover(EricDub.eval("fra_cpi"), "q");
cpi_q.show();
var cpi_a = EricDub.carryover(EricDub.eval("fra_cpi"), "a");
cpi_a.show();
EricDub.load("fra_cpi");
var fra_cpi_f = EricDub.chained_Laspeyres(new String[][]{{"fra_cpi_unprocfood", "fra_cpi_procfood"}},
    new String[][]{{"fra_cpi_w_unprocfood", "fra_cpi_w_procfood"}}, 2015);
fra_cpi_f.show();
EricDub.let("fra_cpi_f", fra_cpi_f);
EricDub.pltseries("fra_cpi_food", "fra_cpi_f", "title=official and rebuilt Food CPI");
EricDub.load("fra_cons");
var P3M_DIM_7 = EricDub.ann_overlap_2_lastyvol(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_7.show();
var P3M_DIM_7CH2 = EricDub.lastyvol_2_ann_overlap(P3M_DIM_7, EricDub.get("P3M_DIM_3"), 2014);
P3M_DIM_7CH2.show();
EricDub.let("P3M_DIM_7CH2", P3M_DIM_7CH2);
EricDub.run("disp(P3M_DIM_7CH2/P3M_DIM_7CH)");
EricDub.load("fra_cons");
var P3M_DIM_0 = EricDub.ann_overlap_2_baseprice(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DIM_3"));
P3M_DIM_0.show();
var P3M_DIM_0B = EricDub.lastyvol_2_baseprice(P3M_DIM_7, EricDub.get("P3M_DIM_3"), 2014);
P3M_DIM_0B.show();
EricDub.load("fra_cons");
var ind_cons = EricDub.add_ann_overlap(List.of(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DIM_7CH")),
    List.of(EricDub.get("P3M_DE_3"), EricDub.get("P3M_DIM_3")), 2014);
ind_cons.show();
EricDub.let("ind_cons", ind_cons);
EricDub.run("disp(ind_cons/P3M_DI_7CH)");
var cont_P3M_DE = EricDub.contrichution(EricDub.get("P3M_DE_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DE_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DE.show();
var cont_P3M_DIM = EricDub.contrichution(EricDub.get("P3M_DIM_7CH"), EricDub.get("P3M_DI_7CH"), EricDub.get("P3M_DIM_3"),
    EricDub.get("P3M_DI_3"));
cont_P3M_DIM.show();
