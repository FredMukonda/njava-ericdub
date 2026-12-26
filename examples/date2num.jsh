// date2num: return the numerical representation of a date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var d = EricDub.date2num("1985q4");
d.show();
// returns the numerical representation of the quarterly date '1985q4'

d = EricDub.date2num("2002a");
d.show();
// returns the numerical representation of the yearly date '2002a'.

d = EricDub.date2num("97m12");
d.show();
// returns the numerical representation of the monthly date '97m12'.

d = EricDub.date2num("2002/03/15", "w");
d.show();
// returns the numerical representation of the daily date '2000/03/15'.
