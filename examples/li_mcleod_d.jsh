// li_mcleod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of function li_mcleod

EricDub.load("bdhenderic");
var res1 = EricDub.li_mcleod("delts(lm1)", 6);

EricDub.run("""
disp('Press a key to see an example with the results of a varma estimation')	;
halt();
r=varma_d4()
""");
var res2 = EricDub.li_mcleod(EricDub.get("r"), 10);
res1.show();
