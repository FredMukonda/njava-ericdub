// plt_cusum: 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

// set the estimation bounds
EricDub.bounds("1964q3", "1985q2");

// test the stability without printing or plotting the results

var r = EricDub.cusumb("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)",
    "const", "noprint");
// now plot the result
EricDub.pltcusum(r, 0.05);
