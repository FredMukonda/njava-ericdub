// brybos: compute Bry-Boshan or Harding and Pagan turning points dating rules
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("pigiron");
var rbb1 = EricDub.brybos("log(pigiron)", "proc='bb'");

// Provides the Bry-Boschan dating procedure on the Pig-Iron series taken from Fig 1. (p. 27)
// in Mark. W. Watson (1993), "Business Cycle Durations and Postwar Stabilization of the U.S. Economy",
// American Economic Review, Vol. 84, 1, pp. 24-46 (see demo function bbq_d).
