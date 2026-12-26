// pltseries_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// an example using pltts

var t = EricDub.reshape(EricDub.eval("exp([1:100]/50)"), "1a");
t.show();
// the most simple
EricDub.let("t", t);
EricDub.pltseries("t");
// the same except for the window #
EricDub.pltseries("t", "window=2", "title=t", "bounds=['1a';'100a']");
// with different options
EricDub.pltseries("t", "window=3", "title=my ts", "bounds=['1a';'40a']");
