// prtdiebmar: prints the results of the Diebold-Mariano statistics
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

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

EricDub.bounds("1992q2", "2003q4");   // select an appropriate sample period
// performs Diebold & Mariono test
EricDub.let("y_bench", y_bench);
EricDub.let("y_indic", y_indic);
var rdb = EricDub.diebmar("delts(log(y))", "y_bench", "y_indic", "smallc=1", "trunc=4", "noprint");

EricDub.prtdiebmar(rdb, EricDub.eval("%io(2)"));

// Prints on screen the tlist result coming from a univariate regression.
