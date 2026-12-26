// def_basets: create the data base of the frequencies and their literal representation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.def_basets(new double[][]{{1, 1}, {2, 1}, {4, 1}, {12, 1}, {1, 10}},
    new String[]{"da", "w", "a", "h", "q", "m", "d"});
// Taken from function def0_basets. This is how the basic fequencies given with grocer can be built. There are 7 frequencies: , daily ("frequency" imposed : 365 1) weekly ("frequency" imposed: 52 1), annual (frequency 1), half-yearly (frequency 2, entered here as the couple 2 1), quarterly (frequency 4, entered here as the couple 4 1), monthly (frequency 12, entered here as the couple 12 1), decadly (frequency 1/10, entered here as the couple 1 10). The corresponding letters are 'da' 'w' 'a' 'h' 'q' 'm' and 'd' .
