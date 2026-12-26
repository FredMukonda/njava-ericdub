// The commands of chapter 28 of the manual of Grocer (gauss2sci)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("mputl(['/* least squares, written in Gauss */';'proc (2) = mylsq(y,x);';'local b,e;';'b = invpd(x''x)*(x''y);';'e = y - x*b;';'retp(b,e''e);';'endp;'],TMPDIR+'/mylsq.src');");
EricDub.gauss2sci(EricDub.eval("TMPDIR+'/mylsq.src'"), EricDub.eval("TMPDIR"));
EricDub.run("""
mgetl(TMPDIR+'/mylsq.sci')
exec(TMPDIR+'/mylsq.sci',-1)
x=[ones(30,1) grand(30,1,'nor',0,1)]; y=x*[1;2]+grand(30,1,'nor',0,0.1);
[b,s]=mylsq(y,x)
""");
EricDub.let("_Qreg_algr", 1);   // Interior-point method
EricDub.let("_Qreg_PrintIters", 0);   // Do not print the iterations
EricDub.let("__output", 2);   // Print the statistics
EricDub.load("qreg_d");
var france_clim_t = EricDub.m2q(EricDub.eval("((france_clim_c+lagts(france_clim_c))+lagts(2,france_clim_c))/3"), 2);
france_clim_t.show();
EricDub.let("france_clim_t", france_clim_t);
var rq = EricDub.qreg("growthr(FRA_GDP)", new double[]{0.05, 0.5, 0.95, 0.75}, "const", "france_clim_t",
    "delts(france_clim_t)");
