// overlay: The same as the portable troll function overlay Creates a timeseries by overlaying several timeseries
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.reshape(EricDub.eval("1:11"), "10a");
var y = EricDub.reshape(EricDub.eval("[9:2:27]"), "19a");
var z = EricDub.reshape(EricDub.eval("[0:1.1:37.4]"), "1a");
z.show();
// u1 is defined over the time span '10a'-'28a', equal to x over the time span '10a'-'20a', equal to y over the time span '21a-28a'
var u1 = EricDub.overlay(x, y);
u1.show();
// u2 is defined over the time span '1a'-'35a', equal to z over the time span '1a-9a', equal to x over the time span '10a'-'20a', equal to z over the time span '21a-35a'.
var u2 = EricDub.overlay(x, z);
u2.show();
// u3 is u2
var u3 = EricDub.overlay(x, z, y);
u3.show();
// u4 is z
var u4 = EricDub.overlay(z, y);
u4.show();
