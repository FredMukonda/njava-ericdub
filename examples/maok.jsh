// maok: Calculates a 1 sided k-period moving average
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x= grand(200,1,'nor',0,1);");
var xma = EricDub.maok(EricDub.get("x"), 12);
xma.show();
