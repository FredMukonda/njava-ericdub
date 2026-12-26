// growthr: Computes ts(t)/ts(t-lag_gr)-1
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("pigiron");
var gx = EricDub.growthr(EricDub.get("pigiron"));
gx.show();
// growth rate of the monthly series pigiron used for the Bry-Bosachna demo
var ga = EricDub.growthr(EricDub.get("pigiron"), 12);
ga.show();
// year on year growth rate of the monthly series pigiron.
