// The commands of chapter 11 of the manual of Grocer (Johansen)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 2 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("juselius");
EricDub.run("""
dum75q4=dummy(['1973q1';'2003q1'],'1975q4')-0.5*dummy(['1973q1';'2003q1'],...
['1976q1';'1976q2']);
""");
var dum76q4 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1976q4");
var dum83q2 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q2");
var dum83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q1");
EricDub.bounds();
EricDub.let("dum83q1", dum83q1);
EricDub.let("dum76q4", dum76q4);
var rj1 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=trend^1;post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1");
EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=trend^1;post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1", "NBoot=9999");
EricDub.prtjohvec(rj1, 5);
var rj1b = EricDub.johansen_normalize(rj1, new double[][]{{3, 1, 4, 2, 5}});
var r_test_exolt = EricDub.johansen_test_exo_lt(rj1, 2, "trend");
EricDub.run("""
H1=zeros(7,6);
for i=1:5
   H1(i,i)=1;
end
H1(7,6)=1
""");
var rjtest1 = EricDub.johansen_common_beta(rj1, 3, EricDub.get("H1"));
var rjtest1n = EricDub.johansen_normalize(rjtest1, new double[]{3, 1, 4});
var rj2 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1", "noprint");
EricDub.let("b", new double[]{0, 0, 1, 0, 0, 0});
var rjtest7 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));
EricDub.run("""
H1=zeros(6,2);
H1(1,1)=1;
H1(2,1)=-1;
H1(6,2)=1
""");
var rjtest13 = EricDub.johansen_beta_part(rj2, 3, EricDub.get("H1"));
var rjtest21 = EricDub.johansen_test_lr_weakexo(rj2, 3, "dnk_Lm3rC");
var rjtest23 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[1,0,0,0,0]'"));
EricDub.load("datajpl");
var result = EricDub.johansen(9, "illinos", "indiana", "kentucky", "michigan", "ohio", "pennsyvlania", "tennesse",
    "westvirginia", "stat_meth=asym", "exo_st=const");
