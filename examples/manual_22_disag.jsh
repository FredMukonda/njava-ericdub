// The commands of chapter 22 of the manual of Grocer (disag)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("""
[y,res] = bfl(Y,0,1,12)
load(GROCERDIR+'/data/xesp.dat'); [y,res] = chowlin('Y','x','ta=-1','typemin=wls')
""");
