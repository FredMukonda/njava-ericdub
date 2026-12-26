// fac_kalman_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 4 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");
EricDub.bounds("1976m3", "1997m3");

var r = EricDub.fac_kalman(new String[]{"pp", "fp", "gob", "fob", "in", "gpp"}, EricDub.eval("string([0.9;0])"), "0",
    List.of("0.1", "0.1", "0.1", "0.1", "0.1", "0.1"));
r.show();
