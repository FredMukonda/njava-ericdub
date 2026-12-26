// spectral: compute the cospectrum, phase spectrum, coherency, dynamic correlation and cohesion of N time series
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// get the name of variable avaible in the database
EricDub.load("specgdp");
var lvar = EricDub.dblist(EricDub.eval("GROCERDIR+'\\data\\specgdp.dat'"));

// transforms by log and first difference
EricDub.let("lvar", lvar);
EricDub.run("""
for i = 1:size(lvar,1)
	execstr('dl'+lvar(i)+' = delts(log('+lvar(i)+'))')
end
""");
// estimates and prints spectral density of each gdp with a truncation window of 6
var rspec = EricDub.spectral("dlger", "dlfr", "dlit", "dlsp", "trunc=6", "spec=1", "cospe=1");

// Example taken from spectral_d():  performs spectral analysis of QoQ growth rate of French (fr), German (ger), Italian (it) and Spanish (spa) PPP GDP.
