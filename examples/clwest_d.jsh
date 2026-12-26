// clwest_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: out-of-sample forecasting and Clark-West test
// for french industrial production by the mean of business survey

EricDub.load("industrial");

// LABEL OF THE DATA
// y 						= french manufacturing production
// ypast 				=	industrial survey, past trend of production
// yfut 	 			=	industrial survey, futur trend of production
// MODELS TO COMPARE
// . short horizon : delts(log(y)) = al*lagts(ypast) + a2*delts(lagts(yfut))
// . long horizon  : delts(4,log(y))= al*lagts(4,ypast) + a2*delts(lagts(4,yfut))
// WITH "benchmark model" :  Random walk on delts(log(y))

System.out.println(" SHORT HORIZON MODEL");
EricDub.bounds("1979q1", "2003q4");
// out-of-sample foreacasts
var rs = EricDub.rolreg("delts(log(y))", "lagts(ypast)", "delts(lagts(yfut))", "cte", "dates=['1991q4' '2003q4']",
    "hstep=1");

var y_short = rs.get("yfor");

EricDub.bounds("1992q1", "2003q4");   // select an appropriate sample period
EricDub.let("y_short", y_short);
var rscl = EricDub.clwest("delts(log(y))", "y_short", "bench='mdh'");

System.out.println(" LONG HORIZON MODEL");
EricDub.bounds("1980q1", "2003q4");
// out-of-sample foreacasts
var rl = EricDub.rolreg("delts(4,log(y))", "lagts(4,ypast)", "delts(lagts(4,yfut))", "cte", "dates=['1992q1' '2003q4']",
    "hstep=4");
var y_long = rl.get("yfor");

EricDub.bounds("1993q1", "2003q4");   // select an appropriate sample period
EricDub.let("y_long", y_long);
var rlcl = EricDub.clwest("delts(log(y))", "y_long", "overlap=4", "bench='mdh'");

System.out.println(" SHORT HORIZON NESTED MODELS");
EricDub.bounds("1979q1", "2003q4");
var rs2 = EricDub.rolreg("delts(log(y))", "delts(lagts(yfut))", "cte", "dates=['1991q4' '2003q4']", "hstep=1");
var y_short2 = rs2.get("yfor");

EricDub.bounds("1992q1", "2003q4");   // select an appropriate sample period
EricDub.let("y_short2", y_short2);
rscl = EricDub.clwest("delts(log(y))", "y_short2", "y_short", "bench='nm'");
