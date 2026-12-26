// diebmar_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: out-of-sample forecasting and Diebold-Mariano test
// for french industrial production by the mean of business survey
// demo proposed by E. Michaux
// http://grocer.toolbox.free.fr/grocer.html

EricDub.load("industrial");

// LABEL OF THE DATA
// y 						= french manufacturing production
// ypast 				=	industrial survey, past trend of production
// yfut 	 			=	industrial survey, futur trend of production
// MODELS TO COMPARE
// selected model by automatic function over the period 1979q1 - 2002q4
// delts(log(y)) = al*ypast + a2*delts(yfut) "indicators model"
// "benchmark model" :  AR(2) on delts(log(y))

EricDub.bounds("1979q1", "2003q4");
var ri = EricDub.rolreg("delts(log(y))", "ypast", "delts(yfut)", "cte", "dates=['1992q1','2003q4']", "hstep=1");
var rb = EricDub.rolreg("delts(log(y))", "delts(lagts(log(y)))", "delts(lagts(2,log(y)))", "cte",
    "dates=['1992q1','2003q4']", "hstep=1");
EricDub.bounds();

var y_indic = ri.get("yfor");
var y_bench = rb.get("yfor");

// plot the forecasts
EricDub.let("y_indic", y_indic);
EricDub.let("y_bench", y_bench);
EricDub.pltseries("delts(log(y))", "y_indic", "y_bench", "styleg=1", "bounds=['1992q2' '2003q4']",
    "legend=[Production QoQ;Forecasts with indicators model;Forecasts with benchmark model]");

EricDub.bounds("1992q2", "2003q4");   // select an appropriate sample period
var rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=1", "trunc=4");   // performs Diebold & Mariono test
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=1");   // performs Diebold & Mariono test
rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic");   // performs Diebold & Mariono test
