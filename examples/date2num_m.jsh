// date2num_m: retrieve from a matrix of dates in string format their numerical representation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var v = EricDub.date2num_m(new String[][]{{"1a", "2a", "3a", "4a"}});
v.show();
// gives the vector [1:4]

v = EricDub.date2num_m(EricDub.eval("string([1:4])+'a'"));
v.show();
// gives the vector [1:4]; Note

v = EricDub.date2num_m(new String[]{"1975q1", "1985q2"});
v.show();
// gives the (2x1) vector [7901; 7942]
