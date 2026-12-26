// The commands of chapter 2 of the manual of Grocer (overview groc)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("hendryericsson()");
EricDub.load("cousa");
EricDub.run("conso=con;");
EricDub.ols("conso", "inc", "cte");
EricDub.let("A", new double[][]{{1, 2}, {3, 4}});
EricDub.let("B", new double[][]{{5, 6}, {7, 8}});
EricDub.run("""
A*B
X=[ones(50,1) grand(50,1,'nor',0,1)]; Y=X*[1;2]+grand(50,1,'nor',0,1);
""");
EricDub.ols(EricDub.get("Y"), EricDub.get("X"));
EricDub.run("x=grand(50,1,'nor',0,1); z=grand(50,1,'nor',0,1); y=1+x-z+grand(50,1,'nor',0,1);");
EricDub.ols(EricDub.get("y"), EricDub.get("x"), EricDub.get("z"));
EricDub.ols("y", "x", "z");
EricDub.ols("y", "x", EricDub.get("z"));
var myresults = EricDub.ols("y", "x", "z");
myresults = EricDub.ols("y", "x", "z", "noprint");
EricDub.let("a", 0);
EricDub.prtuniv(myresults);
EricDub.run("mkdir(GROCERDIR+'\\temp')");
EricDub.impexc2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.csv'"), ";",
    EricDub.eval("GROCERDIR+'/temp/bdhenderic.dat'"));
EricDub.run("load(GROCERDIR+'/temp/bdhenderic.dat')");
EricDub.dblist(EricDub.eval("GROCERDIR+'/temp/bdhenderic.dat'")).show();
EricDub.prtts("ly+lp-lm1", "rnet");
var lagm1 = EricDub.lagts(EricDub.eval("exp(lm1)"));
EricDub.pltseries("ly+lp-lm1", "rnet", "yaxis=[1; 2]");
EricDub.kpss("lm1", 1);
var r1 = EricDub.automatic("delts(lm1-lp)", "lagts(lm1-lp-ly)", "delts(lp)", "rnet", "delts(lagts(lm1-lp))",
    "delts(lagts(2,lm1-lp))", "delts(lagts(3,lm1-lp))", "delts(lagts(4,lm1-lp))", "delts(ly)",
    "delts(lagts(1,ly))", "delts(lagts(2,ly))", "delts(lagts(3,ly))", "delts(lagts(4,ly))", "delts(delts(lp))",
    "delts(delts(lagts(1,lp)))", "delts(delts(lagts(2,lp)))", "delts(delts(lagts(3,lp)))",
    "delts(delts(lagts(4,lp)))", "delts(rnet)", "delts(lagts(1,rnet))", "delts(lagts(2,rnet))",
    "delts(lagts(3,rnet))", "delts(lagts(4,rnet))", "const", "prt=final,test_final");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
EricDub.hetero_sq(rols);
var rjoh = EricDub.johansen(2, "exo_lt=trend^1", "exo_st=const", "lm1", "ly", "lp", "rnet");
EricDub.let("rjoh", rjoh);
var recm_he = EricDub.ecm(2, "endo=lm1;ly;lp;rnet", "jres=rjoh", "nbr=1");
EricDub.varf(recm_he, "1992q4");
