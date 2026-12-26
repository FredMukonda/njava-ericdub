// dummy: create a dummy variable equal to 1 over a sub-period, 0 over the rest of the period
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var d79m4 = EricDub.dummy(new String[]{"1970m1", "2007m12"}, "1979m4");
d79m4.show();
// creates a dummy variable on the period going from the 1st month of 1970 until the the last month of 2007, equal to 1 in the 4th month of 1979 and 0 elsewhere.
var d = EricDub.dummy(new String[]{"1970q1", "2007q4"}, new String[]{"1980q1", "1989q2"});
d.show();
// creates a dummy variable on the period going from the 1st quarter of 1970 until the the last quarter of 2007, equal to 1 from the first quarter of 1980 until the second quarter of 1989.
