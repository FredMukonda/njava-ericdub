// ts2vec: transforms the values of a timeseries into the vector of its value
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");   // load Hendry and Ericsson database
// returns the value of ly over the 70's
var s = EricDub.ts2vec(EricDub.get("ly"), "1970q1", "1979q4");
s.show();
// returns again the value of ly over the 70's
s = EricDub.ts2vec(EricDub.get("ly"), new String[][]{{"1970q1", "1979q4"}});
s.show();
// returns the value of lp over the 70's except for the first 2 quarters of 1971
s = EricDub.ts2vec(EricDub.get("lp"), "1970q1", "1970q4", "1971q3", "1979q4");
s.show();
// returns again the value of lp over the 70's except for the first 2 quarters of 1971
s = EricDub.ts2vec(EricDub.get("lp"), new String[][]{{"1970q1", "1970q4", "1971q3", "1979q4"}});
s.show();
