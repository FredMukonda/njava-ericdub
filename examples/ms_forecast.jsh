// ms_forecast: forecast with a MSVAR model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("anas");
EricDub.bounds("1984m2", "2003m1");
var r = EricDub.ms_mean(new String[]{"delts(log(construc))", "delts(log(ipi))", "delts(log(helpwanted))", "delts(log(revu))"},
    3, 1, 1, "transf=stud", "datation=datation_bb");
var rf = EricDub.ms_forecast(r, 10);
var f = EricDub.ms_forecast(r, "2003m11");
rf = EricDub.ms_forecast(r, new String[]{"2003m2", "2003m11"});
// All these examples provide a forecast from 2003m2 to 2003m11 of the ms-mean example
// provided in function ms_mean (second example is also in function ms_mean_d).
