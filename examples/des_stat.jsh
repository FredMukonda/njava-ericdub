// des_stat: presents basic statistics on a variable
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
var r = EricDub.des_stat("delts(lm1)");
// Example taken from function des_stat_d(). The studied series is delts(log(m1)). Here, default values are used.
EricDub.run("grey=addcolor([0.7 0.7 0.7]) ;");
EricDub.bounds("1964q1", "1988q4");
r = EricDub.des_stat("delts(lm1)", "nbars=10", "color=grey", "wind=4");
// Here, the window is chosen (option 'wind=4'), the color is a grey defined by function addcolor (option 'color=grey'),
// and the histogram is presented in the form of deciles (option 'nbars=10').
