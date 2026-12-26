// The commands of chapter 21 of the manual of Grocer (panelur)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("gdpan_oecd");
var listvar = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/gdpan_oecd.dat'"));
listvar.show();
EricDub.let("listvar", listvar);
var res = EricDub.Levin_Lin(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0", "bandwidth=C", "kernel=B");
EricDub.let("res", res);
EricDub.run("execstr(listvar+'_lgdp=log('+listvar+')'); panel_oecdgdp=paneldb(listvar,'_lgdp');");
res = EricDub.Levin_Lin(EricDub.get("panel_oecdgdp"), "pmax=4", "t_order=0", "bandwidth=C", "kernel=B",
    "namevar=_lgdp");
res = EricDub.Levin_Lin(EricDub.eval("('log('+listvar)+')'"), "lagorders=[2                    ;ones(24,1)]",
    "t_order=0", "bandwidth=C", "kernel=B");
res = EricDub.IPS(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res = EricDub.Maddala_Wu(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res = EricDub.BNG_ur(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "kmax=5", "t_order=0", "criteria=IC2");
res = EricDub.Moon_Perron(EricDub.eval("('log('+listvar)+')'"), "kmax=5", "t_order=0", "kernel=qs", "bandwidth=n",
    "criteria=BIC3");
res = EricDub.Choi(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res = EricDub.Pesaran(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
res = EricDub.Chang_IV(EricDub.eval("('log('+listvar)+')'"), "pmax=4", "t_order=0");
