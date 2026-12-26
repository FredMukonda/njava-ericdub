// johansen: perform Johansen cointegration tests
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("juselius");
// create dummies used for regression p.111-112
var post83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, new String[]{"1983q1", "2003q1"});
EricDub.run("dum75q4=dummy(['1973q1';'2003q1'],'1975q4')-0.5*dummy(['1973q1';'2003q1'],['1976q1';'1976q2']);");
var dum76q4 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1976q4");
var dum83q2 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q2");
var dum83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q1");

EricDub.let("dum83q1", dum83q1);
EricDub.let("dum76q4", dum76q4);
var rj1 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=trend^1;post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1");
// Example taken from function johansen_d(). The number of lags in the VAR is set to 1.
// The endogenous variables are 'dnk_Lm3rC','dnk_Lyr','dnk_DLpy','dnk_Rm','dnk_Rb'.
// There are 2 exogenous variables in the cointegration space: a trend and a dummy (post(1983q1).
// There are 4 exogenous variables in the short run dynamic: a constant and 3 dummies.

EricDub.load("datajpl");
var result = EricDub.johansen(9, "illinos", "indiana", "kentucky", "michigan", "ohio", "pennsyvlania", "tennesse",
    "westvirginia", "stat_meth=asym", "exo_st=const");
// Example with asymptotic critical tables, allowing to recover James Le Sage (http://www.spatial-econometrics.com/html/mbook.pdf) example.
