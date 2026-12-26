// auto_test: from the specifications list given by the user, build the function which performs these specification tests and their corresponding names
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// creates a function that performs the Breusch and Pagan test with 1 to 6 lags,
// the Jarque and Bera normality test, the Chow stability test with a break at 80%
// of the sample and the matrix of corresponding names.
EricDub.run("""
auto_names=tlist(['names';'jbnorm';'chowtest';'arlm'],'Jarque & Bera','Chow','AR');
[test_func,names]=auto_test(auto_names,'arlm(6),jbnorm,chowtest(0.8)',100,5,test_spec0)
""");
EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const",
    "noprint");
EricDub.let("r", r);
EricDub.run("[val,p]=test_func(r)");
