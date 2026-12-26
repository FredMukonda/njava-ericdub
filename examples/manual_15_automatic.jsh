// The commands of chapter 15 of the manual of Grocer (automatic)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.bounds("1964q1", "1989q2");
EricDub.load("bdhenderic");
EricDub.run("myautocor=arlm0");
var r3 = EricDub.automatic("lm1", "lagts(lm1)", "lagts(2,lm1)", "lagts(3,lm1)", "lagts(4,lm1)", "lp", "lagts(1,lp)",
    "lagts(2,lp)", "lagts(3,lp)", "lagts(4,lp)", "ly", "lagts(1,ly)", "lagts(2,ly)", "lagts(3,ly)",
    "lagts(4,ly)", "rnet", "lagts(1,rnet)", "lagts(2,rnet)", "lagts(3,rnet)", "lagts(4,rnet)", "const",
    "prt=initial,final,st2_mod,test_final",
    "test=predfailin(0.51),predfailin(0.862),doornhans,myautocor(5),hetero_sq", "alpha=0.06", "gam=0.10",
    "eta=0.02*ones(5,1)", "descent=10", "depth=4", "newnames(myautocor,autocorrelation)", "crit=aic");
EricDub.bounds("1964q3", "1989q2");
EricDub.load("bdhenderic");
var res_b1 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lagts(lp))", "lagts(rnet)",
    "delts(lagts(lm1-lp))", "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))",
    "delts(ly)", "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))",
    "delts(delts(lp))", "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "cte", "prt=final,test_final",
    "test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq", "saturate");
EricDub.let("r3", r3);
EricDub.let("res_b1", res_b1);
EricDub.run("""
for i=1:40;
execstr('z'+string(i)+'=reshape(grand(100,1,''nor'',0,1),''1964q3'')');
end;
""");
var res_b2 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lagts(lp))", "lagts(rnet)",
    "delts(lagts(lm1-lp))", "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))",
    "delts(ly)", "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))",
    "delts(delts(lp))", "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "z1", "z2", "z3", "z4", "z5", "z6", "z7", "z8", "z9",
    "z10", "z11", "z12", "z13", "z14", "z15", "z16", "z17", "z18", "z19", "z20", "z21", "z22", "z23", "z24",
    "z25", "z26", "z27", "z28", "z29", "z30", "z31", "z32", "z33", "z34", "z35", "z36", "z37", "z38", "z39",
    "z40", "cte", "prt=final,test_final", "test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq");
var res_b3 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lagts(lp))", "lagts(rnet)",
    "delts(lagts(lm1-lp))", "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))",
    "delts(ly)", "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))",
    "delts(delts(lp))", "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "cte", "prt=final,test_final",
    "test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq", "block search", "block_nmax=13");
EricDub.run("""
res=block_search('delts(lm1-lp)','lagts(lm1-lp-ly)','delts(lagts(lp))',...
'lagts(rnet)','delts(lagts(lm1-lp))',...
'delts(lagts(2,lm1-lp))','delts(lagts(3,lm1-lp))','delts(lagts(4,lm1-lp))',...
'delts(ly)','delts(lagts(1,ly))','delts(lagts(2,ly))','delts(lagts(3,ly))',...
'delts(lagts(4,ly))','delts(delts(lp))','delts(delts(lagts(1,lp)))',...
'delts(delts(lagts(2,lp)))','delts(delts(lagts(3,lp)))','delts(delts(lagts(4,lp)))',...
'delts(rnet)','delts(lagts(1,rnet))','delts(lagts(2,rnet))','delts(lagts(3,rnet))',...
'delts(lagts(4,rnet))','z1','z2','z3','z4','z5','z6','z7','z8','z9',...
'z10','z11','z12','z13','z14','z15','z16','z17','z18','z19',...
'z20','z21','z22','z23','z24','z25','z26','z27','z28','z29',...
'z30','z31','z32','z33','z34','z35','z36','z37','z38','z39','z40',...
'cte','prt=final,test_final','test=predfailin(0.5),predfailin(0.9),doornhans,arlm(5),hetero_sq')
""");
EricDub.let("res_b3", res_b3);
EricDub.run("prt_ols(res_b3('final model'))");
EricDub.reset(EricDub.eval("res_b3('final model')"), 2);
res_b2.get("stage B expansion indexes # 1").show();
EricDub.let("res_b2", res_b2);
EricDub.prtauto(EricDub.eval("res_b2('stage A reduction results')"), "prt=final;st1_mod");
EricDub.bounds("1964q1", "1989q2");
EricDub.load("bdhenderic");
var r4 = EricDub.automatic("lm1", "estim=nwest", "lagts(lm1)", "lagts(2,lm1)", "lagts(3,lm1)", "lagts(4,lm1)", "lp",
    "lagts(1,lp)", "lagts(2,lp)", "lagts(3,lp)", "lagts(4,lp)", "ly", "lagts(1,ly)", "lagts(2,ly)",
    "lagts(3,ly)", "lagts(4,ly)", "rnet", "lagts(1,rnet)", "lagts(2,rnet)", "lagts(3,rnet)", "lagts(4,rnet)",
    "const");
EricDub.bounds();
EricDub.load("probit_d");
EricDub.run("""
z1=grand(32,1,'nor',0,1)
z2=grand(32,1,'nor',0,1)
z3=grand(32,1,'nor',0,1)
z4=grand(32,1,'nor',0,1)
z5=grand(32,1,'nor',0,1)
z6=grand(32,1,'nor',0,1)
""");
var r = EricDub.automatic("grade", "const", "psi", "tuce", "gpa", "z1", "z2", "z3", "z4", "z5", "z6", "estim=probit");
EricDub.load("varauto_d");
var gr_PIB = EricDub.growthr(EricDub.get("PIB_7CH"));
gr_PIB.show();
var gr_P3 = EricDub.growthr(EricDub.get("P3_D_7CH"));
gr_P3.show();
var gr_P51 = EricDub.growthr(EricDub.get("P51_D_7CH"));
gr_P51.show();
var gr_P7 = EricDub.growthr(EricDub.get("P7_D_7CH"));
gr_P7.show();
var i1 = EricDub.date2num("2007q1");
var i2 = EricDub.date2num("2011q2");
EricDub.let("i1", i1);
EricDub.let("i2", i2);
EricDub.run("""
err1=zeros(i2-i1+1,4);
err2=err1;
rmse=zeros(2,4);
""");
EricDub.let("gr_PIB", gr_PIB);
EricDub.let("gr_P3", gr_P3);
EricDub.let("gr_P7", gr_P7);
EricDub.let("gr_P51", gr_P51);
EricDub.run("""
for i=i1:i2;
  bounds('1977q1',num2date(i,4));
  rvar1=VAR(2,'endo=gr_PIB;gr_P3;gr_P51;gr_P7');
  rfvar1=varf(rvar1,num2date(i+4,4));
  fore1=rfvar1('prev_gr_PIB');
  err1(i-i1+1,:)=series(gr_PIB-fore1)';
  rautov=automatic(2,'estim=var','endo=gr_PIB;gr_P3;gr_P51;gr_P7');
  rvar2=autovar2var(rautov,'final model');
  rfvar2=varf(rvar2,num2date(i+4,4));
  fore2=rfvar2('prev_gr_PIB');
  err2(i-i1+1,:)=series(gr_PIB-fore2)';
end;
rmse(1,1)=sqrt(mean0(err1(:,1)^2));
rmse(1,2)=sqrt(mean0(err1(:,2)^2));
rmse(1,3)=sqrt(mean0(err1(:,3)^2));
rmse(1,4)=sqrt(mean0(err1(:,4)^2));
rmse(2,1)=sqrt(mean0(err2(:,1)^2));
rmse(2,2)=sqrt(mean0(err2(:,2)^2));
rmse(2,3)=sqrt(mean0(err2(:,3)^2));
rmse(2,4)=sqrt(mean0(err2(:,4)^2));
""");
EricDub.let("mat2prt1_1", new String[]{"horizon", "standard VAR", "VAR automatically estimated"});
EricDub.run("""
mat2prt1_2='Q'+string(1:4);
mat2prt=[mat2prt1_1 [mat2prt1_2 ;string(rmse)]];
""");
EricDub.printmat(EricDub.get("mat2prt"), EricDub.eval("%io(2)"));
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
EricDub.automatic("growthr(fra_gdp)", EricDub.get("listx"), "comp=const", "strategy=liberal",
    EricDub.get("tests"));
EricDub.run("""
signx=ones(size(listx,2),1)
[r1,rf1]=automatic_signed('growthr(fra_gdp)',listx,signx,'comp=const',...
'strategy=liberal',tests)
""");
