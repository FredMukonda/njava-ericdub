// da2m: transforms daily data into monthly ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("tsd");
// tsd is a daily ts from 95/01/02 to 96/02/16 with all week-end values lacking
var tsm = EricDub.da2m(EricDub.get("tsd"), 0);
tsm.show();
// you obtain a monthly series from 2002m3 to 2007m7 with only NA values

tsm = EricDub.da2m(EricDub.get("tsd"), 0, "dropna");
tsm.show();
// you obtain a monthly series from 2002m3 to 2007m7 with values equal for each month to the mean of all non NA daily values in the month

tsm = EricDub.da2m(EricDub.get("tsd"), 1);
tsm.show();
// you obtain a monthly series from 2002m3 to 2007m8 with values equal to the values of each first day in the month, which can be eventually NA

var sm = EricDub.da2m(EricDub.get("tsd"), 1, "dropna");
sm.show();
// you obtain a monthly series from 2002m3 to 2007m8 with values equal to the values of each first day in the month ('dropna' does not change anything on this case)

tsm = EricDub.da2m(EricDub.get("tsd"), 31);
tsm.show();
// you obtain a monthly series from 2002m2 to 2007m7 with values equal to the values of each last day in the month

tsm = EricDub.da2m(EricDub.get("tsd"), 31, "dropna");
tsm.show();
// you obtain a monthly series from 2002m2 to 2007m7 with values equal to last non NA value in the month
