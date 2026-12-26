// dummy_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// demo of function dummy
// Copyright: Eric Dubois 2007
// http://grocer.toolbox.free.fr/grocer.html

// dummy on a lone date

var dum1 = EricDub.dummy(new String[][]{{"1970q1", "1979q4"}}, "1973q4");
dum1.show();
// dummy on a dates range
var dum2 = EricDub.dummy(new String[][]{{"1970q1", "1979q4"}}, new String[][]{{"1971q1", "1972q2"}});
dum2.show();
dum1.show();
