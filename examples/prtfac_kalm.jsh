// prtfac_kalm: prints the results of dynamic factor estimation provided by the Kalman filter
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 4 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");
EricDub.bounds("1976m3", "1997m3");

var r = EricDub.fac_kalman(new String[]{"pp", "fp", "gob", "fob", "in", "gpp"}, EricDub.eval("string([0.9;0])"), "0",
    List.of("0.1", "0.1", "0.1", "0.1", "0.1", "0.1"), "noprint");

EricDub.prtfac_kalm(r, EricDub.eval("%io(2)"));

// Prints on screen the tlist result coming from a dynamic factor analysis performed by the Kalman filter.
