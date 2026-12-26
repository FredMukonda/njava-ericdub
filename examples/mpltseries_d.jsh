// mpltseries_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");

EricDub.mpltseries("lm1", "ly", "lp", "rnet", "window=0", "title=[lm1;ly;lp;rnet]", "noleg",
    "main_title=Hendry-Ericsson database", "font_title=3", "font_main_title=4", "font_axis=3",
    "color=[1,2,5,7]", "bounds=['1968q1';'1985q4']");

System.out.println("press any key to continue");
EricDub.run("halt();");
EricDub.load("DataFex");

// Countries labels:
// - ze: Eurozone         - jp: japan        - ca: Canada
// - uk: United-Kingdom   - sw: Switserland   - us: United-States
EricDub.let("lco", new String[]{"ze", "jp", "uk", "us"});   // names of countries

// compute core inflation and takes log of exchange rates
EricDub.run("""
for i=1:size(lco,1)
    execstr(lco(i)+'pic = delts(12,log('+lco(i)+'cpic))')
end
""");
var tsmat_pi = EricDub.ts2tsmat("zepic", "jppic", "ukpic", "uspic");
tsmat_pi.show();
var tsmat_r = EricDub.ts2tsmat("zermmkt", "jprmmkt", "ukrmmkt", "usrmmkt");
tsmat_r.show();

EricDub.mpltseries(tsmat_r, tsmat_pi, "order=-1", "nseries=2", "ncol=2", "yaxis=[1,2]", "window=1",
    "main_title=Inflation and monetary policy", "title=[Euro area;Japan;UK;US]",
    "main_legend=[interest rate (3 month, lhs) ;inflation (rhs)]", "font_main_title=4", "font_title=3",
    "font_legend=3");

System.out.println("The same graph could have been generated without a tsmat");
System.out.println("You just need to replace the 2 tsmat by the name of the TS");

EricDub.mpltseries("zermmkt", "jprmmkt", "ukrmmkt", "usrmmkt", "zepic", "jppic", "ukpic", "uspic", "order=-1",
    "nseries=2", "ncol=2", "yaxis=[1,2]", "window=1", "main_title=Inflation and monetary policy",
    "title=[Euro area;Japan;UK;US]", "main_legend=[interest rate (3 month, lhs) ;inflation (rhs)]",
    "font_main_title=4", "font_title=3", "font_legend=3");
