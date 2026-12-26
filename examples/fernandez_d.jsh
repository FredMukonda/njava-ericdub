// fernandez_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of fernandez()
// Temporal disaggregation with indicators.
// Fernandez method
// USAGE: fernandez_d

EricDub.load("xesp");

EricDub.run("[y,res] = fernandez(Y,x,'ta=-1');");
EricDub.get("y").show();
