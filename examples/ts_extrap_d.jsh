// ts_extrap_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load annual French GDP series from 1949 to 2010
EricDub.load("Fra_GDP");
// extrapolate the ts until year 2015 with values that start from the 2010 value (1775.9922)
// and grow at a 1% rate
var GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "level", EricDub.eval("1775.9922*cumprod(1.01*ones(5,1))"));
GDP_new.show();
// check the result running growthr(GDP_new)
EricDub.let("GDP_new", GDP_new);
EricDub.run("disp(growthr(GDP_new))");
// extrapolate the ts a at predefined growth rates (check the result by running: growthr(GDP_new))
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "growth rate", new double[]{1.02, 1.01, 1.015, 1.015, 1.02});
GDP_new.show();
// extrapolate the ts adding 15 at each date (check the result by running: delts(GDP_new))
EricDub.let("GDP_new", GDP_new);
EricDub.run("disp(growthr(GDP_new))");
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "delta rate", EricDub.eval("15*ones(5,1)"));
GDP_new.show();
EricDub.let("GDP_new", GDP_new);
EricDub.run("disp(delts(GDP_new))");
// load the Irish GDP from 1981 to 2016 and extrapolate Fench GDP until year
// with the Irish GDP growth rate (ok it does not make much sense on economic grounds!)
EricDub.load("ire_gdp");
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "series", EricDub.get("IRE_GDP"));
GDP_new.show();
// check the result by running: growthr(GDP_new)-growthr(IRE_GDP))
EricDub.let("GDP_new", GDP_new);
EricDub.run("disp(growthr(GDP_new)-growthr(IRE_GDP))");
