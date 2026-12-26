// spectral_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// performes spectral analysis of QoQ growth rate
// of French (fr), German (ger), Italian (it) and Spanish (spa) PPP GDP

EricDub.load("specgdp");

// get the name of variable avaible in the database
var lvar = EricDub.dblist(EricDub.eval("GROCERDIR+'\\data\\specgdp.dat'"));

// transforms by log and first difference
EricDub.let("lvar", lvar);
EricDub.run("""
for i = 1:size(lvar,1)
	execstr('dl'+lvar(i)+' = delts(log('+lvar(i)+'))')
end
""");
EricDub.let("wger", 0.33);   // germany weight in euro zone GDP
EricDub.let("wfr", 0.24);   // same for France, Italy and spain
EricDub.let("wit", 0.16);
EricDub.let("wsp", 0.11);
EricDub.run("wt = wfr+wger+wit+wsp ;");
EricDub.bounds();
// estimates and prints spectral density of each gdp with a truncation window of 6
var rspec = EricDub.spectral("dlger", "dlfr", "dlit", "dlsp", "trunc=6", "spec=1", "cospe=1");
System.out.println("Press a key to continue");
EricDub.run("halt();");
EricDub.bounds("1970q1", "2003q3");
rspec = EricDub.spectral("dlger", "dlfr", "dlit", "trunc=12", "dcorr=1", "coher=1", "cohes=1", "boot=1", "B=200",
    "sb=8");
