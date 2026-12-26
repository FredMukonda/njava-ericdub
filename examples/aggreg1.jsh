// aggreg1: Generate a temporal aggregation matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x=grand(44,1,'nor',0,1)");
var X = EricDub.aggreg1(EricDub.get("x"), 4, 0);
X.show();

// Aggregates the series x from quarterly to annual (conversion from frequency 4 to 1) by taking the mean of the quarterly data.
