// johansen_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 1 minute.
EricDub.clear();   // an empty workspace

EricDub.bounds();

EricDub.load("juselius");

System.out.println("************");
System.out.println("fig 3.3 p.41");
System.out.println("************");
System.out.println();
EricDub.pltseries("dnk_Lm3n-dnk_Lpy", "window=1");
EricDub.pltseries("dnk_Lyr", "window=2");
EricDub.pltseries("dnk_Rb", "window=3");
EricDub.pltseries("dnk_Rm", "window=4");
EricDub.pltseries("dnk_DLpy", "window=5");

EricDub.run("""
q1=seasdummy(['1973q1';'2003q1'],1)-0.25
q2=seasdummy(['1973q1';'2003q1'],2)-0.25
q3=seasdummy(['1973q1';'2003q1'],3)-0.25
""");
System.out.println("************");
System.out.println("Table 4.1 p.60");
System.out.println("************");
System.out.println();
EricDub.VAR(2, "endo=dnk_Lm3n-dnk_Lpy;dnk_Lyr;dnk_DLpy;dnk_Rm;dnk_Rb", "exo=q1;q2;q3");

// create dummies used for regression p.111-112
var post83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, new String[]{"1983q1", "2003q1"});
EricDub.run("dum75q4=dummy(['1973q1';'2003q1'],'1975q4')-0.5*dummy(['1973q1';'2003q1'],['1976q1';'1976q2']);");
var dum76q4 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1976q4");
var dum83q2 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q2");
var dum83q1 = EricDub.dummy(new String[]{"1973q1", "2003q1"}, "1983q1");

System.out.println("************");
System.out.println("fig 6.3 p.109");
System.out.println("************");
System.out.println();
EricDub.pltseries("dnk_Lm3n-dnk_Lpy", "dnk_Lm3rC");

System.out.println("************");
System.out.println("table 6.3 p.112");
System.out.println("************");
System.out.println();
EricDub.let("dum83q1", dum83q1);
EricDub.let("dum83q2", dum83q2);
EricDub.let("post83q1", post83q1);
EricDub.let("dum76q4", dum76q4);
EricDub.VAR(1, "endo=delts(dnk_Lm3rC);delts(dnk_Lyr);delts(dnk_DLpy);delts(dnk_Rm);delts(dnk_Rb)",
    "exo=lagts(dnk_Lm3rC);lagts(dnk_Lyr);lagts(dnk_DLpy);lagts(dnk_Rm);lagts(dnk_Rb);lagts(post83q1);trend^1;dum75q4;dum76q4;dum83q1;dum83q2");

System.out.println("************");
System.out.println("table 8.1 p. 144");
System.out.println("************");
System.out.println();
var rj1 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=trend^1;post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1");

// display the cointegration vectors
EricDub.prtjohvec(rj1, 5);

System.out.println("************");
System.out.println("normalize cointegration vectors as done in table 7.1 p. 123");
System.out.println("************");
System.out.println();
var rj1b = EricDub.johansen_normalize(rj1, new double[][]{{3, 1, 4, 2, 5}});

System.out.println("************");
System.out.println("test not in the book: tests of the inclusion of the trend in the");
System.out.println("cointegration vectors");
System.out.println("************");
System.out.println();
var r_test_exolt = EricDub.johansen_test_exo_lt(rj1, 2, "trend");

System.out.println("************");
System.out.println(" tests p.181");
System.out.println("************");
System.out.println();
// caution: the order of the trend and the dummy are not the same
// H1
System.out.println("hypothesis H1");
System.out.println("************");
System.out.println();
EricDub.run("""
H1=zeros(7,6);
for i=1:5
   H1(i,i)=1;
end
H1(7,6)=1
""");
var rjtest1 = EricDub.johansen_common_beta(rj1, 3, EricDub.get("H1"));
// normalize the cointegrating vectors as in Juselius
var rjtest1n = EricDub.johansen_normalize(rjtest1, new double[]{3, 1, 4});
// print the -now normalized- first 3 cintegrating vectors
// prtjohvec(rjtest1n,3)

// H2
System.out.println();
System.out.println("hypothesis H2");
System.out.println("************");
System.out.println();
EricDub.run("""
H2=zeros(7,6)
for i=1:6
   H2(i,i)=1
end
""");
var rjtest2 = EricDub.johansen_common_beta(rj1, 3, EricDub.get("H2"));
// normalize the cointegrating vectors as in Juselius
var rjtest2n = EricDub.johansen_normalize(rjtest2, new double[]{3, 1, 4});
// print the -now normalized- first 3 cointegrating vectors
// prtjohvec(rjtest2n,3)

System.out.println("************");
System.out.println("table 10.3 p.188");
System.out.println("************");
System.out.println();

System.out.println("first remove the trend from the cointegrating relation");
var rj2 = EricDub.johansen(1, "dnk_Lm3rC", "dnk_Lyr", "dnk_DLpy", "dnk_Rm", "dnk_Rb", "exo_lt=post(1983q1)",
    "exo_st=const;dum75q4;dum76q4;dum83q1");
System.out.println();
System.out.println("hypothesis H7");
System.out.println("************");
System.out.println();
EricDub.let("b", new double[]{0, 0, 1, 0, 0, 0});
var rjtest7 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));

System.out.println();
System.out.println("hypothesis H8");
System.out.println("************");
System.out.println();
EricDub.let("b", new double[]{0, 0, 0, 1, 0, 0});
var rjtest8 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));
// H9 p.188
EricDub.let("b", new double[]{0, 0, 0, 0, 1, 0});
var rjtest9 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));

System.out.println();
System.out.println("hypothesis H10");
System.out.println("************");
System.out.println();
EricDub.let("b", new double[]{0, 0, 1, -1, 0, 0});
var rjtest10 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));

System.out.println();
System.out.println("hypothesis H11");
System.out.println("************");
System.out.println();
EricDub.let("b", new double[]{0, 0, 1, 0, -1, 0});
var rjtest11 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));

System.out.println();
System.out.println("hypothesis H12");
System.out.println("************");
System.out.println();
EricDub.let("b", new double[]{0, 0, 0, 1, -1, 0});
var rjtest12 = EricDub.johansen_known_beta(rj2, 3, EricDub.get("b"));

System.out.println();
System.out.println("hypothesis H13");
System.out.println("************");
System.out.println();
EricDub.run("""
H1=zeros(6,2);
H1(1,1)=1;
H1(2,1)=-1;
H1(6,2)=1
""");
var rjtest13 = EricDub.johansen_beta_part(rj2, 3, EricDub.get("H1"));

System.out.println();
System.out.println("hypothesis H17");
System.out.println("************");
System.out.println();
EricDub.run("""
H1=zeros(6,3)
H1(2,1)=1
H1(3,2)=1
H1(6,3)=1
""");
var rjtest17 = EricDub.johansen_beta_part(rj2, 3, EricDub.get("H1"));

System.out.println();
System.out.println("hypothesis H22");
System.out.println("************");
System.out.println();
EricDub.run("""
H1=zeros(6,2)
H1(3,1)=1
H1(4,1)=-1
H1(6,2)=1
""");
var rjtest22 = EricDub.johansen_beta_part(rj2, 3, EricDub.get("H1"));

System.out.println();
System.out.println("table 11.1 p.197 - case of the monney demand with 3 cointegration relations");
System.out.println("************");
System.out.println();
var rjtest23 = EricDub.johansen_test_lr_weakexo(rj2, 3, "dnk_Lm3rC");

System.out.println();
System.out.println("test of pages 196-197 that y and Rb are both weakly exogenous");
System.out.println("************");
System.out.println();
var rjtest24 = EricDub.johansen_test_lr_weakexo(rj2, 3, new String[][]{{"dnk_Lyr", "dnk_Rb"}});

System.out.println();
System.out.println("test of pages 202: case of mr");
System.out.println("************");
System.out.println();
var rjtest25 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[1,0,0,0,0]'"));

System.out.println();
System.out.println("test of pages 202: case of Lyr");
System.out.println("************");
System.out.println();
var rjtest26 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[0,1,0,0,0]'"));

System.out.println();
System.out.println("test of pages 202: case of DLpy");
System.out.println("************");
System.out.println();
var rjtest27 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[0,0,1,0,0]'"));

System.out.println();
System.out.println("test of pages 202: case of Rm");
System.out.println("************");
System.out.println();
var rjtest28 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[0,0,0,1,0]'"));

System.out.println();
System.out.println("test of pages 202: case of Rb");
System.out.println("************");
System.out.println();
var rjtest29 = EricDub.johansen_known_alpha(rj2, 3, EricDub.eval("[0,0,0,0,1]'"));
