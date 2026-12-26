// gmmDiagW: : Plots GMM weighting matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("W", new double[][]{{2, 0.5}, {0.5, 1}});
EricDub.let("i", 1);
// checks that the weighting matrix can be inverted: prints a warning if not
EricDub.gmmDiagW(EricDub.get("W"), EricDub.get("i"));
EricDub.gmmDiagW(new double[][]{{1, 1}, {1, 1}}, EricDub.get("i"));
