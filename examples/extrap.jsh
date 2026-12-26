// extrap: extrapolate the first time series by the growth rate of the following ones over the future of each preceding time series
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.reshape(EricDub.eval("1:11"), "10a");
var y = EricDub.reshape(EricDub.eval("exp([0:0.01:0.09])"), "19a");
var z = EricDub.reshape(EricDub.eval("exp([0:0.01:0.34])"), "1a");
var a = EricDub.extrap(x, y);
a.show();
// a is a ts defined over the time span '10a'-'28a', equal to x over the time span '10a'-'20a', y*value(x/y,'20a') over the time span '21a'-'28a'.
var b = EricDub.extrap(x, y, z);
b.show();
// b is a ts defined over the time span '10a'-'35a', equal to x over the time span '10a'-'35a', y*value(x/y,'20a') over the time span '21a'-'28a', z*value(y/z,'25a')* value(x/y,'20a') over the time span '29a'-'35a'.
var c = EricDub.extrap(x, z);
c.show();
// c is a ts defined over the time span '10a'-'35a', equal to x over the time span '10a'-'20a', y*value(x/y,'20a') over the time span '21a'-'35a'.
