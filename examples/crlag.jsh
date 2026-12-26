// crlag: circular lag function
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var y = EricDub.crlag(EricDub.eval("[1:5]"));
y.show();
// returns: y=[5 1 2 3 4]
