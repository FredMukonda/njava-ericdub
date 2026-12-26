// The commands of chapter 8 of the manual of Grocer (single)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var myresults = EricDub.ols("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "const");
var b = myresults.get("beta");
b.show();
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.olspec("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)",
    "const");
rols = EricDub.ols_cons("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1))", "delts(lagts(1,lp))",
    "delts(lagts(1,ly))", "rnet", "lagts(1,lm1-lp-ly)", "const", "R=[0 1 1 0 0 0 0 ; 0 1 0 1 0 0 0]",
    "r=[0;0]");
EricDub.load("industrial");
EricDub.bounds();
var ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "const", "dates=['1992q1' '2003q4']", "hstep=4",
    "mul=0", "recu");
var fct = ri.get("yfor");
fct = ri.get("beta");
EricDub.load("bdhenderic");
EricDub.bounds("1963q4", "1989q2");
var r = EricDub.ols("lm1-lp", "ly", "delts(lp)", "rnet", "lagts(lm1-lp)", "lagts(2,lm1-lp)", "lagts(rnet)",
    "saturate(0.01)");
EricDub.run("global GROCERDIR; load(GROCERDIR+'/data/strongx.dat')");
r = EricDub.gls(EricDub.eval("diag(sd .^ 2)"), "crossx", "energy", "const");
// set the estimation bounds
EricDub.run("global GROCERDIR; load(GROCERDIR+'/data/bdhenderic.dat') ;");
EricDub.bounds("1964q3", "1989q2");
var rolsc = EricDub.olsc("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");
var rolsar1 = EricDub.olsar1("delts(lm1-lp)", "delts(lp)", "rnet", "lagts(1,lm1-lp-ly)", "cte");
EricDub.let("n", 300);
EricDub.run("""
x=grand(n,3,'nor',0,1);
u=0.2*grand(n+4,1,'nor',0,1);
v=[u(1:3) ; zeros(n,1)];
for j=1:n
   v(j+3)=0.5*v(j+2)+0.2*v(j+1)+u(j+4)-0.4*u(j+3);
end
y=x*[1;1;1]+v(4:$);
""");
r = EricDub.olsarma(new double[][]{{0, 0}}, 0, "y", "x");
var rc = EricDub.olsarma(new double[][]{{0, 0}}, "=0.4", "y", "x");
var rc2 = EricDub.olsarma(new String[][]{{"-0.2<0.2", "-0.2<0.2"}}, "-0.3<", "y", "x");
EricDub.run("""
x1 = rand(200,1,'n');
x2 = rand(200,1,'n');
iota = ones(200,1);
y1 = zeros(200,1);
y2 = zeros(200,1);
""");
// create simultaneously determined variables y1,y2
EricDub.run("""
evec = rand(200,1,'n');
y1 = iota+x1+evec;
y2 = iota+y1+x2+evec;
""");
EricDub.bounds();
var result2 = EricDub.iv("y2", "endo=y1", "exo=iota;x2", "ivar=iota;x1;x2");
EricDub.load("smpt");
EricDub.bounds();
EricDub.let("b", b);
r = EricDub.nls("smptr/lagts(smptr)-1=a+b*(lagts(smptr)/lagts(2,smptr)-1-a)", "coef=a;b", "init=[0;0.5]");
EricDub.load("qreg_d");
var france_clim_t = EricDub.m2q(EricDub.eval("((france_clim_c+lagts(france_clim_c))+lagts(2,france_clim_c))/3"), 2);
france_clim_t.show();
EricDub.let("france_clim_t", france_clim_t);
EricDub.run("france_clim_nl=delts(france_clim_t)*abs(delts(france_clim_t))");
var rqreg = EricDub.qreg("growthr(FRA_GDP)", new double[]{0.05, 0.95}, "const", "france_clim_t", "france_clim_nl",
    "algo=linpro");
rols = EricDub.ols("growthr(FRA_GDP)", "const", "france_clim_t", "france_clim_nl");
var GDP_f = EricDub.res2ts(rols, "yhat");
GDP_f.show();
var GDP = rqreg.get("y");
var x = rqreg.get("x");
var bet = rqreg.get("beta");
var bound = rqreg.get("bounds");
EricDub.let("bet", bet);
EricDub.let("x", x);
EricDub.let("bound", bound);
var lower = EricDub.reshape(EricDub.eval("x*bet(:,1)"), EricDub.eval("bound(1)"));
lower.show();
var upper = EricDub.reshape(EricDub.eval("x*bet(:,2)"), EricDub.eval("bound(1)"));
upper.show();
GDP = EricDub.reshape(GDP, EricDub.eval("bound(1)"));
GDP.show();
EricDub.let("GDP", GDP);
EricDub.let("GDP_f", GDP_f);
EricDub.let("lower", lower);
EricDub.let("upper", upper);
EricDub.pltseries("GDP", "GDP_f", "lower", "upper", "color=[1;6;2;2]",
    "title=growth rate of GDP: observed, forecasted and 5% confidence band",
    "legend=GDP;forecasted;5% lower band;95% upper band");
