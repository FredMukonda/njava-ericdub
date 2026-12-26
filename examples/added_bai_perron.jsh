// added_bai_perron: several breaks at unknown dates
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

var r = EricDub.bai_perron(4, 0.15, "delts(lm1)", "delts(lp)", "const");
r.words("break_dates");
r.matrix("beta");        // one row for each regime
