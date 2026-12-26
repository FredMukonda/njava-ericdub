// da2q: transforms daily data into monthly ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("tsd");
// tsd is a daily ts from 95/01/02 to 96/02/16 with all week-end values lacking
var tsq = EricDub.da2q(EricDub.get("tsd"), 0);
tsq.show();
// you obtain a quarterly time series from 2002q2 to 2007q2 with only NA values

tsq = EricDub.da2q(EricDub.get("tsd"), 0, "dropna");
tsq.show();
// you obtain a quarterly time series from 2002q2 to 2007q2 with values equal for each quarter to the mean of all non NA daily values in the quarter

tsq = EricDub.da2q(EricDub.get("tsd"), 1);
tsq.show();
// you obtain a quarterly time series from 2002q2 to 2007q3 with values equal to the values of each first day in the quarter, which can be eventually NA

tsq = EricDub.da2q(EricDub.get("tsd"), 1, "dropna");
tsq.show();
// you obtain a quarterly time series from 2002q2 to 2007q3 with values equal to the values of each first day in the quarter ('dropna' does not change anything on this case)

var sq = EricDub.da2q(EricDub.get("tsd"), 91);
sq.show();
// you obtain a quarterly time series from 2002q2 to 2007q2 with values equal to the values of each last day in the quarter

tsq = EricDub.da2q(EricDub.get("tsd"), 91, "dropna");
tsq.show();
// you obtain a quarterly time series from 2002q2 to 2007q2 with values equal to last non NA value in the quarter
