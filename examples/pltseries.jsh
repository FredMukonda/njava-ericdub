// pltseries: plots series... (scilab function plot2d, but with some scilab parameters fixed and new possibilities, such as ts)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.pltseries("delts(lm1)", "delts(lp)");
// the simplest use of pltseries: only the series (here ts) are entered.

EricDub.pltseries("ly+lp-lm1", "rnet", "title=money velocity and interest rate", "yaxis=[1 2 ]",
    "legend=[money velocity (lhs);interest rate (rhs)", "color=[2 6]", "styleg=3", "window=3",
    "bounds=['1968q1';'1985q4']");
// a complex use: the user chooses her legend, title, colors, style and ts bounds. The legend is drawn
// in the lower left-hand corner. The first series is represented along the lhs x scale and the second one along the rhs
// y axis.
