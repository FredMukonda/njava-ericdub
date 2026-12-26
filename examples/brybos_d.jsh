// brybos_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// Performs Bry-Boschan datation of Pig-Iron serie
// Fig 1. (p. 27) in Mark. W. Watson (1993),
// "Business Cycle Durations and Postwar Stabilization of the U.S. Economy"
// American Economic Review, Vol. 84, n.1, pp. 24-46

EricDub.load("pigiron");

EricDub.bounds();
EricDub.run("lpigiron = log(pigiron);");
var rbb1 = EricDub.brybos("lpigiron", "proc='bb'");   // performs Bry-Boschan complete procedure
System.out.println("press any key to continue");
EricDub.run("halt();");
var rbb2 = EricDub.brybos("lpigiron", "proc='hp'", "spenc=1");   // performs harding-pagan dating procedure
rbb1.show();
