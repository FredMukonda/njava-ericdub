// added_zivot_andrews: unit root test with one break
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");

var a = EricDub.zivot_andrews("level", -1, "rnet");      // -1: lags by the AIC
var b = EricDub.zivot_andrews("trend", -1, "rnet");
var c = EricDub.zivot_andrews("both", -1, "rnet");
c.text("break_date");
