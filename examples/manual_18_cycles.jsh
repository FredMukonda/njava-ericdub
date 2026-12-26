// The commands of chapter 18 of the manual of Grocer (cycles)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// use the hp filter with the classical value of 1600:
EricDub.load("deugdp");
// use the fixed length Baxter-King filter for business cycle frequencies (6 to 32 quarters) and with length=12:
var deu_gdp_hp = EricDub.hpfilter(EricDub.get("deu_gdp"), 1600);
// use the variable length Baxter-King filter for business cycle frequencies (6 to 32 quarters) and discard
var deu_gdp_bk12 = EricDub.bkfilter(EricDub.get("deu_gdp"), 6, 32, 12, "fixed");
// use the Christiano-Fitzgerald filter for business cycle frequencies (6 to 32 quarters):
var deu_gdp_bkasym = EricDub.bkfilter(EricDub.get("deu_gdp"), 6, 32, 1, "vari");
var deu_gdp_cff = EricDub.cffilter(EricDub.get("deu_gdp"), 6, 32);
EricDub.let("deu_gdp_hp", deu_gdp_hp);
EricDub.let("deu_gdp_bk12", deu_gdp_bk12);
EricDub.let("deu_gdp_bkasym", deu_gdp_bkasym);
EricDub.let("deu_gdp_cff", deu_gdp_cff);
EricDub.pltseries("deu_gdp-deu_gdp_hp", "deu_gdp_bk12", "deu_gdp_bkasym", "deu_gdp_cff",
    "bounds=['1960q2';'2002q4']", "yaxex=0", "title=filters on DEU GDP", "styleg=6");
EricDub.load("ire_gdp");
var hpy1 = EricDub.hpfilter(EricDub.get("IRE_GDP"), 100);
hpy1.show();
var hpy2 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "adf", 1000, 0.05);
hpy2.show();
var hpy3 = EricDub.boosted_HP(EricDub.get("IRE_GDP"), 100, "bic", 1000);
hpy3.show();
EricDub.let("hpy1", hpy1);
EricDub.let("hpy2", hpy2);
EricDub.let("hpy3", hpy3);
EricDub.pltseries("IRE_GDP-hpy1", "IRE_GDP-hpy2", "IRE_GDP-hpy3", "leg=HP;ADF;BIC", "thickn=[3;4;4]");
EricDub.load("pigiron");
EricDub.bounds();
var rbb1 = EricDub.brybos("pigiron");
// set bounds to the maximum:
EricDub.load("pigiron");
// perform the Bry-Boschan procedure:
EricDub.bounds();
rbb1 = EricDub.brybos("log(pigiron)", "proc='bb'");
rbb1 = EricDub.brybos("log(pigiron)", "proc='bb'", "M=30");
EricDub.load("BusinessClimate");
EricDub.bounds("1990m1", "2005m5");
var rbe = EricDub.brybos("clim_be", "proc='bb'");
var rfr = EricDub.brybos("clim_fr", "proc='bb'");
EricDub.bounds();
EricDub.let("rfr", rfr);
EricDub.let("rbe", rbe);
var rba = EricDub.banerji(EricDub.eval("rfr('P')"), EricDub.eval("rfr('T')"), EricDub.eval("rbe('P')"),
    EricDub.eval("rbe('T')"), "lead=4");
EricDub.run("series1=reshape(grand(200,1,'nor',0,1),'1960q1'); series2=series1+reshape(grand(200,1,'nor',0,1),'1960q1');");
var rspec = EricDub.spectral("series1", "series2");
EricDub.load("specgdp");
var lvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/specgdp.dat'"));
EricDub.let("rba", rba);
EricDub.let("rspec", rspec);
EricDub.let("lvar", lvar);
EricDub.let("rbb1", rbb1);
EricDub.run("""
for i = 1:size(lvar,1)
execstr('dl'+lvar(i)+' = delts(log('+lvar(i)+'))')
end
""");
rspec = EricDub.spectral("dlger", "dlfr", "dlit", "dlsp", "trunc=6", "spec=1", "cospe=1");
rspec = EricDub.spectral("dlger", "dlfr", "dlit", "dlsp", "trunc=12", "dcorr=1", "coher=1", "cohes=1", "boot=1",
    "B=200", "sb=8");
EricDub.load("specgdp");
lvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/specgdp.dat'"));
EricDub.let("rspec", rspec);
EricDub.let("lvar", lvar);
EricDub.run("""
for i = 1:size(lvar,1)
   execstr('dl'+lvar(i)+' = delts(log('+lvar(i)+'))')
   execstr('dl'+lvar(i)+'_m = dl'+lvar(i)+' - mean(dl'+lvar(i)+')')
end
""");
var rvar = EricDub.VAR(4, "endo=dlfr_m;dlger_m;dlit_m;dlsp_m", "nocte", "noprint");
rspec = EricDub.specvarma(rvar, "cohes=1", "ic=1");
