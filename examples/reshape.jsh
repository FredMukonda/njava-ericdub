// reshape: create a time series from a vector of values and a beginning date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// creates an annual ts, from the year 1 to the year 24, with values 21 to 44.
var x = EricDub.reshape(EricDub.eval("[21:44]"), "1a");
x.show();
// creates a quarterly ts, from the first quarter of 1985 to the last quarter of 2000, with values 1 to 24
x = EricDub.reshape(EricDub.eval("[1:24]'"), "1985q1");
x.show();
// creates a daily ts, from 1985/12/01 to 1986/11/30, with random normal values
x = EricDub.reshape(EricDub.eval("grand(365,1,'nor',0,1)"), "1985/12/01");
x.show();
// creates a weekly ts, from the first week of december 1985 to the third week of november 1992, with random normal values
x = EricDub.reshape(EricDub.eval("grand(365,1,'nor',0,1)"), "1985/12/01", "w");
x.show();

// Note that the data are given as a row vector in example 1 and a column vector in example 2: it doesn't matter, provided that you don't give a matrix with more than one dimension.
