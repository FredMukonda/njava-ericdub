// The commands of chapter 9 of the manual of Grocer (tests)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var rd = EricDub.des_stat("delts(lm1)");
rd = EricDub.des_stat(EricDub.eval("delts(lm1)"));
rd = EricDub.des_stat("delts(lm1)", "noprint");
EricDub.let("rd", rd);
EricDub.run("prt_des_stat(rd);");
rd = EricDub.des_stat("delts(lm1)", "color=5");
rd = EricDub.des_stat("delts(lm1)", "nbars=10");
rd = EricDub.des_stat("delts(lm1)", "bounds=['1965q1';'1988q4']");
EricDub.run("x=[ones(20,1) [1:20]']; y=x*[1;2]+grand(20,1,'nor',0,1); y(20)=60;");
var result = EricDub.dfbeta("y", "x");
// estimation of equation #6
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
EricDub.jbnorm(rols);
EricDub.doornhans(rols);
EricDub.arlm(rols, 4);
EricDub.archz(rols, 4);
EricDub.hetero_sq(rols);
EricDub.white(rols);
EricDub.reset(rols, 2);
EricDub.load("Fra_GDP");
EricDub.bounds();
var rgdp = EricDub.ols("delts(log(Fra_GDP))", "const", "delts(lagts(log(Fra_GDP)))", "delts(lagts(3,log(Fra_GDP)))");
var rap = EricDub.AndPlob(rgdp, 0.15, 0.85);
EricDub.run("r=hendryericsson();reliability(r,[0.3 0.6 0.4 0.7])");
EricDub.load("BusinessSurvey");
rd = EricDub.dchange("delts(pp)", "lagts(3,delts(fp))");
EricDub.load("industrial");
EricDub.bounds("1979q1", "2003q4");
var ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "cte", "dates=['1992q1','2003q4']", "hstep=1");
var rb = EricDub.rolreg("delts(log(y))", "delts(lagts(log(y)))", "delts(lagts(2,log(y)))", "const",
    "dates=['1992q1','2003q4']", "hstep=1");
EricDub.bounds();
var y_indic = ri.get("yfor");
var y_bench = rb.get("yfor");
EricDub.bounds("2000q1", "2003q4");
EricDub.let("y_bench", y_bench);
EricDub.let("y_indic", y_indic);
var rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic");
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=%t");
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=%t", "trunc=4");
EricDub.load("industrial");
EricDub.bounds("1979q1", "2003q4");
var rs = EricDub.rolreg("delts(log(y))", "lagts(ypast)", "delts(lagts(yfut))", "const", "dates=['1992q1' '2003q4']",
    "hstep=1");
var y_short = rs.get("yfor");
EricDub.bounds("1992q2", "2003q4");
EricDub.let("y_short", y_short);
var rscl = EricDub.clwest("delts(log(y))", "y_short", "bench='mdh'");
