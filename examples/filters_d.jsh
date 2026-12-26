// filters_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("deugdp");
EricDub.bounds();
var deu_gdp_hp = EricDub.hpfilter(EricDub.get("deu_gdp"), 1600);
deu_gdp_hp.show();
var deu_gdp_bk12 = EricDub.bkfilter(EricDub.get("deu_gdp"), 6, 32, 12, "fixed");
deu_gdp_bk12.show();
var deu_gdp_bkasym = EricDub.bkfilter(EricDub.get("deu_gdp"), 6, 32, 1, "vari");
deu_gdp_bkasym.show();
var deu_gdp_cff = EricDub.cffilter(EricDub.get("deu_gdp"), 6, 32);
deu_gdp_cff.show();
EricDub.let("deu_gdp_bkasym", deu_gdp_bkasym);
EricDub.prtts("deu_gdp_bkasym");
// prtts('deu_gdp','deu_gdp-pibrfa_hp','deu_gdp_bk12','deu_gdp_bkasym','deu_gdp_cff')
// bounds('1960q2','2002q4')
EricDub.let("deu_gdp_hp", deu_gdp_hp);
EricDub.let("deu_gdp_bk12", deu_gdp_bk12);
EricDub.let("deu_gdp_cff", deu_gdp_cff);
EricDub.pltseries("deu_gdp-deu_gdp_hp", "deu_gdp_bk12", "deu_gdp_bkasym", "deu_gdp_cff",
    "bounds=['1960q2';'2002q4']", "yaxex=0", "title=filters on DEU GDP", "styleg=6");
