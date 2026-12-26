// prtdisag: prints the results of least-squares regression on the file out
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("[y,res] = chowlin('Y','x','ta=-1','typemin=wls','noprint');");
EricDub.prtdisag(EricDub.get("res"), EricDub.eval("%io(2)"));
