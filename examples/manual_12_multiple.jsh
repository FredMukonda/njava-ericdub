// The commands of chapter 12 of the manual of Grocer (multiple)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 8 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("grun");
EricDub.run("""
ige = grun(:,1);
fge = grun(:,2);
""");
// general electric
EricDub.run("""
cge = grun(:,3);
iwest = grun(:,4)
fwest = grun(:,5);
cwest = grun(:,6);
igm = grun(:,7);
fgm = grun(:,8);
""");
// general motors
EricDub.run("""
cgm = grun(:,9);
ich = grun(:,10);
fch = grun(:,11);
""");
// chrysler
EricDub.run("""
cch = grun(:,12);
iuss = grun(:,13);
fuss = grun(:,14);
""");
// us steel
EricDub.run("cuss = grun(:,15);");
EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3;");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.let("eq4", "iwest=a10*fwest+a11*cwest+a12");
EricDub.let("eq5", "iuss=a13*fuss+a14*cuss+a15");
EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
var r = EricDub.sur(EricDub.get("eq1"), EricDub.get("eq2"), EricDub.get("eq3"), EricDub.get("eq4"), EricDub.get("eq5"));
EricDub.load("suruneq_d");
EricDub.bounds("1a", "32a");
// perform estimation with the option 'unequal' to indicate that the numbers of observations are
var rsur = EricDub.sur("vkbus=a1*pob+a2*pibloc+a3*bus", "vkpar=a4*pob+a5*pibloc+a6*par", "vktax=a7*pob+a8*pibloc+a9*tax",
    "vkcam=a10*pob+a11*pibloc+a12*cam", "vkcom=a13*pob+a14*pibloc+a15*com", "vkmot=a16*pob+a17*pibloc+a18*mot",
    "unequal");
EricDub.run("""
x1=grand(100,1,'nor',0,1); x2=grand(100,1,'nor',0,1);
e1=grand(100,1,'nor',0,1); e2=grand(100,1,'nor',0,1);
y1=1+2*x1+e1; y2=3+0.5*(y1-x2)+0.7*x2+e2+0.3*e1;
""");
var rt = EricDub.twosls("y1=a+b*x1", "y2=d+e*(y1-x2)+f*x2", "coef=a;b;d;e;f");
EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
EricDub.run("z=grand(73,1,'nor',0,1); temps=[1:73]';");
var results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))", "exo=z,temps");
EricDub.load("lutk1");
EricDub.bounds("1960q4", "1978q4");
results = EricDub.VAR(2, "endo=delts(log(rfa_inv));delts(log(rfa_inc));delts(log(rfa_cons))");
EricDub.irf(results, 10);
EricDub.load("breitung_et_al");
EricDub.bounds();
var var_breit = EricDub.VAR(4, "endo=ly;lm;ir");
EricDub.let("Def_A0", new String[]{"A(2,1)=param(1)", "A(2,3)=param(2)", "A(3,1)=param(3)"});
EricDub.let("Def_B0", new String[]{"B(1,1)=param(4)", "B(2,2)=param(5)", "B(3,3)=param(6)"});
var rsvar = EricDub.svar(var_breit, EricDub.get("Def_A0"), EricDub.get("Def_B0"));
EricDub.let("Def_A0", new String[]{"A(2,3)=param(1)", "A(3,1)=param(2)"});
EricDub.let("Def_B0", new String[]{"B(1,1)=param(3)", "B(2,2)=param(4)", "B(3,3)=param(5)"});
rsvar = EricDub.svar(var_breit, EricDub.get("Def_A0"), EricDub.get("Def_B0"));
EricDub.load("datajpl");
EricDub.bounds();
results = EricDub.bvar(2, 0.1, 0.5, 1, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia");
EricDub.load("datajpl");
EricDub.bounds();
EricDub.ecm(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "plevel=0.05",
    "exo_st=const");
EricDub.load("datajpl");
EricDub.ecm(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia",
    "exo_st=const", "nbr=2");
EricDub.load("datajpl");
var resjoh = EricDub.johansen(2, "illinos", "indiana", "kentucky", "michigan", "ohio", "pennsyvlania", "tennesse",
    "westvirginia", "exo_st=const");
EricDub.let("resjoh", resjoh);
EricDub.ecm(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "jres=resjoh",
    "plevel=0.05");
EricDub.ecm(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia",
    "exo_st=const", "stat_meth=asym", "st2lt");
EricDub.run("""
u=grand(250,1,'nor',0,1);
v=grand(250,3,'nor',0,1);
f=zeros(251,1);
y1=zeros(251,1);
y2=zeros(251,1);
y3=zeros(251,1);
for i=2:250
   f(i+1)=0.9*f(i)+u(i);
   y1(i+1)=-0.2*y1(i-1)+0.7*y1(i)+0.1*y2(i)+0.1*y3(i)+0.02*f(i+1)+0.01*v(i,1);
   y2(i+1)=-0.3*y2(i-1)+0.4*y1(i)+0.4*y2(i)+0.015*f(i+1)+0.01*v(i,2);
   y3(i+1)=-0.2*y3(i-1)+0.4*y1(i)+0.4*y3(i)+0.025*f(i+1)+0.01*v(i,3);
end
""");
var y1 = EricDub.reshape(EricDub.eval("y1(52:251)"), "2500q1");
var y2 = EricDub.reshape(EricDub.eval("y2(52:251)"), "2500q1");
var y3 = EricDub.reshape(EricDub.eval("y3(52:251)"), "2500q1");
EricDub.let("y1", y1);
EricDub.let("y2", y2);
EricDub.let("y3", y3);
var res = EricDub.varwithfac(2, new String[]{"y1", "y2", "y3"}, "0.9", EricDub.EMPTY, "optfunc=optim");
EricDub.load("datajpl");
var illinos = EricDub.reshape(EricDub.get("illinos"), "1982m1");
illinos.show();
var indiana = EricDub.reshape(EricDub.get("indiana"), "1982m1");
indiana.show();
var kentucky = EricDub.reshape(EricDub.get("kentucky"), "1982m1");
kentucky.show();
var michigan = EricDub.reshape(EricDub.get("michigan"), "1982m1");
michigan.show();
var ohio = EricDub.reshape(EricDub.get("ohio"), "1982m1");
ohio.show();
var pennsyvlania = EricDub.reshape(EricDub.get("pennsyvlania"), "1982m1");
pennsyvlania.show();
var tennesse = EricDub.reshape(EricDub.get("tennesse"), "1982m1");
tennesse.show();
var westvirginia = EricDub.reshape(EricDub.get("westvirginia"), "1982m1");
westvirginia.show();
EricDub.bounds("1982m7", "1994m12");
EricDub.let("tennesse", tennesse);
EricDub.let("michigan", michigan);
EricDub.let("ohio", ohio);
EricDub.let("pennsyvlania", pennsyvlania);
EricDub.let("illinos", illinos);
EricDub.let("westvirginia", westvirginia);
EricDub.let("kentucky", kentucky);
EricDub.let("indiana", indiana);
var varjls = EricDub.VAR(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "noprint");
var rf = EricDub.varf(varjls, "1995m12");
EricDub.load("primiceri");
EricDub.let("nlag", 2);
EricDub.bounds("1953q3", "1963q2");
var prior = EricDub.tvpvar_prior0(EricDub.get("nlag"), 4, 4, 0.01, 0.01, 0.1,
    new String[]{"Inflation", "Unemployment", "rate_3m"});
prior.show();
EricDub.run("""
path=TMPDIR+'/temp'
mkdir(path) // create the corresponding folder
""");
EricDub.bounds("1963q3", "2001q3");
res = EricDub.Hetero_TVP_VAR(2, new String[]{"Inflation", "Unemployment", "rate_3m"}, 10000, 2000, prior,
    EricDub.get("path"), 2000);
res.show();
EricDub.tvpvar_diagnos(res, "Bt");
EricDub.tvpvar_diagnos_hyperp(res, 20);
EricDub.Hetero_TVP_VAR_stdresid(res, EricDub.eval("1:3"), 0.32);
EricDub.let("res", res);
EricDub.run("[irf_med,irf_mean,irf_low,irf_up]=Hetero_TVP_VAR_irf(res,['1975q1';'1981q3';'1996q1'],20,0.32)");
