// The commands of chapter 24 of the manual of Grocer (bma)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("crime");
var rbma = EricDub.bma_g("log(crime)", 30000, "log(m)", "so", "log(ed)", "log(po1)", "log(po2)", "log(lf)", "log(mf)",
    "log(pop)", "log(nw)", "log(u1)", "log(u2)", "log(gdp)", "log(ineq)", "log(prob)", "log(time)",
    "burnin=10000", "mcmc='mc3'");
EricDub.run("global GROCERDIR ;                 load(GROCERDIR+'/data/fra_bs_sept25.dat')");
EricDub.let("bal", new String[]{"surv_bat_exp_out_c", "surv_bat_past_out_c", "surv_ind_exp_out_c",
    "surv_ind_past_out_c", "surv_ret_glob_ord_c", "surv_ret_past_out_c", "surv_serv_exp_out_c",
    "surv_serv_past_out_c"});
EricDub.let("rbma", rbma);
EricDub.run("""
execstr(bal+'_m2 =m2q('+bal+',2)')
execstr('del_'+bal+'_m2 =m2q('+bal+',2)-m2q('+bal+',1)')
execstr('del3_'+bal+'_m2 =delts('+bal+'_m2)')
""");
EricDub.bma_g_signed("100*growthr(PIB_7CH)", EricDub.eval("[ones(24,1)]"), 30000,
    EricDub.eval("[bal+'_m2';('del_'+bal)+'_m2';('del3_'+bal)+'_m2']"), "burnin=10000", "mcmc='mc3'");
EricDub.bma_g("100*growthr(PIB_7CH)", 30000,
    EricDub.eval("[bal+'_m2';('del_'+bal)+'_m2';('del3_'+bal)+'_m2']"), "burnin=10000", "mcmc='mc3'");
EricDub.load("us_modinf");
EricDub.run("""
lGDPDEFL=100*log(GDPDEFL)
lPCECC96=100*log(PCECC96)
lPRFI=100*log(PRFI)
lGDPC96=100*log(GDPC96)
lHOUST=log(HOUST)
""");
EricDub.bounds("1960q3", "2008q2");
var resdma = EricDub.DMA("delts(lGDPDEFL)", new String[]{"const", "delts(lagts(lGDPDEFL))", "delts(lagts(2,lGDPDEFL))"},
    new String[]{"lagts(UNRATE)", "delts(lagts(lPCECC96))", "delts(lagts(lPRFI))", "delts(lagts(lGDPC96))", "lagts(lHOUST)"},
    0.99, 0.99);
resdma.show();
EricDub.let("resdma", resdma);
EricDub.run("""
pltdma_expnbvar(resdma)
pltdma_probvar(resdma,'all')
prtdma_bestmodel(resdma,['1988q2';'1993q2';'1998q2';'2003q2';'2008q2'],%io(2))
""");
EricDub.res2ts(resdma, "global forecast").show();
var f1 = EricDub.statfore(resdma, "2007q4", "2008q2");
f1.show();
f1 = EricDub.statfore(resdma, new String[]{"2007q4", "2008q2"});
f1.show();
EricDub.let("f1", f1);
EricDub.delts(EricDub.eval("overlay(f1,subper(lGDPDEFL,'2007q3','2007q3'))")).show();
