// automatic_signed: automatic selection of a model by least-squares regressions as in Hendry and Krozlig, while imposing the sign of selected coefficients
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("conjfra");
EricDub.bounds("1991q3", "2008q2", "2009q3", "2011q2");
EricDub.let("tests", "test=predfailin(0.9),doornhans,arlm(4),hetero_sq");
EricDub.let("listx", new String[][]{{"serv_paou_m1", "serv_paou_m1-lagts(serv_paou_m1)",
    "serv_exou_m1-serv_paou_m1", "serv_exou_m1-lagts(serv_exou_m1)", "man_paou_m1",
    "man_paou_m1-lagts(man_paou_m3)", "man_exou_m1-lagts(man_paou_m3)", "man_exou_m1-lagts(man_exou_m3)",
    "bat_paou_m1", "bat_paou_m1-lagts(bat_paou_m3)", "bat_exou_m1-lagts(bat_paou_m3)",
    "bat_exou_m1-lagts(bat_exou_m3)", "ret_paou_m1", "ret_paou_m1-lagts(ret_paou_m1)",
    "ret_glor_m1-lagts(ret_paou_m3)", "ret_glor_m1-lagts(ret_glor_m3)", "france_climcr_m1",
    "france_climcr_m1-lagts(france_climcr_m3)"}});
EricDub.run("""
signx=ones(size(listx,2),1)
[r1,rf1]=automatic_signed('growthr(fra_gdp)',listx,signx,'comp=const','strategy=liberal',tests)
""");
// Example taken from function automatic_signed_d. Sign of all free coefficients are imposed positive. quantile(x,[0.025 ; 0.5 ; 0.975])
