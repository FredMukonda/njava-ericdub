// jbnorm_var1: Jarque and Bera normality test for a vector
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var y = EricDub.series(EricDub.eval("delts(lm1)"));
y.show();
EricDub.let("y", y);
EricDub.run("[jb,pn,s,k]=jbnorm_var1(y)");
// Useful mainly for programming purpose (since des_stat does much more).
