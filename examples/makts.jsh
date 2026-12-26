// makts: Calculates a 2 sided k-period centered moving average
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.reshape(EricDub.eval("grand(200,1,'nor',0,1)"), "1945q1");
var xma = EricDub.makts(x, 12);
xma.show();
