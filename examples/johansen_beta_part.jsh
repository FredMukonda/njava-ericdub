// johansen_beta_part: in the Johansen procedure, impose and test restrictions on the cointegration relations (beta coefficients)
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
var rj2 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1");

EricDub.run("""
H1=zeros(6,2);
H1(1,1)=1;
H1(2,1)=-1;
H1(6,2)=1;
""");
var rjtest13 = EricDub.johansen_beta_part(rj2, 3, EricDub.get("H1"));
// Example taken from function johansen_d(). The first argument is the name of the result tlist
// stemming from a johansen estimation on Danish data.
// The number of cointegration relations is set to 3.
// The matrix that realizes the transformation from the free parameters to the constrained ones is H1.
