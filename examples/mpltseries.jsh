// mpltseries: Mutliple graphs on one window
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.mpltseries("lm1", "ly", "lp", "rnet", "title=[lm1;ly;lp;rnet]", "noleg",
    "main_title=Hendry-Ericsson database", "font_title=2", "font_main_title=4");
// Example 1 shows how to plot several time series on the same page with a head title and a title on each graphs
EricDub.load("DataFex");
EricDub.run("for c=['ze' 'jp' 'uk' 'us'] do execstr(c+'pic = delts(12,log('+c+'cpic))'); end");
var tsmat_pi = EricDub.ts2tsmat("zepic", "jppic", "ukpic", "uspic");
var tsmat_r = EricDub.ts2tsmat("zermmkt", "jprmmkt", "ukrmmkt", "usrmmkt");
tsmat_r.show();
EricDub.mpltseries(tsmat_r, tsmat_pi, "nseries=2", "ncol=2", "yaxis=[1,2]", "window=1",
    "main_title=Inflation and monetary policy", "title=[Euro area;Japan;UK;US]",
    "main_legend=[interest rate (3 month, lhs) ;inflation (rhs)]", "font_main_title=4", "font_title=3",
    "font_legend=2");
// This is a more complex use. The user converts the time series into tsmat format
// and graph for a set of countries the inflation and the short term interest rate (option 'nseries=2')
// with a dual scale ('yaxis=[1,2]', one could have also used yaxis=[1,1,1,1,2,2,2,2]).
// The graph page contains 2 columns, a head title, a graph title and a head legend.
// Fonts are respectively set to 4, 3 and 2.
// The same graph could also have been generated wuthout any use of tsmat
// by simply replacing the two tsmat by the name of the corresponding ts.
