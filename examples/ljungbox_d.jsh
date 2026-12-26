// ljungbox_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of function ljungbox

EricDub.load("bdhenderic");
var res1 = EricDub.ljungbox("delts(lm1)", 6);

System.out.println("Press a key to see an example with the results of a varma estimation");
EricDub.run("""
halt();
r=varma_d4()
""");
var res2 = EricDub.ljungbox(EricDub.get("r"), 10);
res1.show();
