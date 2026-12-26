// specvarma: estimate parametric spectral density of VARMA process
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("specgdp");

// get the names of the variables available in the database
var lvar = EricDub.dblist(EricDub.eval("GROCERDIR+'\\data\\specgdp.dat'"));

// transforms by log and first difference
// & center data
EricDub.let("lvar", lvar);
EricDub.run("""
for i = 1:size(lvar,1)
   execstr('dl'+lvar(i)+' = delts(log('+lvar(i)+'))')
   execstr('dl'+lvar(i)+'_m = dl'+lvar(i)+' - mean(dl'+lvar(i)+')')
end
""");
// estimate var(4) model with no constant
var rvar = EricDub.VAR(4, "endo=dlfr_m;dlger_m;dlit_m;dlsp_m", "nocte", "noprint");

// estimates and prints cohesion of var model
// and compute 95% interval confidence band
var rspec = EricDub.specvarma(rvar, "cohes=1", "ic=1");
// Example taken from function specvarma_d. A var model is estimated on
// the variations of logarithm of the French, German, Italian and Spanish GDP.
// The cohesion of these 4 series is plotted ('cohes=1') with the confidence band calculated by the mean of the delta method.
