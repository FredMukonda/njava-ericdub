// prtjohvec: prints the results of the first nbr cointegration vectors
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("juselius");
EricDub.bounds();
EricDub.run("dum75q4=dummy(['1973q1';'2003q1'],'1975q4')-0.5*dummy(['1973q1';'2003q1'],['1976q1';'1976q2']);");
var dum76q4 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1976q4");
var dum83q2 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q2");
var dum83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q1");
EricDub.let("dum83q1", dum83q1);
EricDub.let("dum76q4", dum76q4);
var rj1 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=trend^1;post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1", "noprint");

// print all cointegration vectors
EricDub.prtjohvec(rj1, 5);

// now normalize the vectors and print the first 3 ones
var rj1b = EricDub.johansen_normalize(rj1, new double[][]{{3, 1, 4, 2, 5}});
EricDub.prtjohvec(rj1b, 3);
