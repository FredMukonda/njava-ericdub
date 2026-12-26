// sur: provide Zellner Seemingly Unrelated Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("grun");
// grunfeld investment data
// see page 650, Green 1997

EricDub.run("""
ige  = grun(:,1); // general electric
fge = grun(:,2);
cge = grun(:,3);

iwest  = grun(:,4); // westinghouse
fwest = grun(:,5);
cwest = grun(:,6);

igm  = grun(:,7); // general motors
fgm = grun(:,8);
cgm = grun(:,9);

ich  = grun(:,10); // chrysler
fch = grun(:,11);
cch = grun(:,12);

iuss  = grun(:,13); // us steel
fuss = grun(:,14);
cuss = grun(:,15);
""");
EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.let("eq4", "iwest=a10*fwest+a11*cwest+a12");
EricDub.let("eq5", "iuss=a13*fuss+a14*cuss+a15");

EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.let("eq4", "iwest=a10*fwest+a11*cwest+a12");
EricDub.let("eq5", "iuss=a13*fuss+a14*cuss+a15");
var r = EricDub.sur(EricDub.get("eq1"), EricDub.get("eq2"), EricDub.get("eq3"), EricDub.get("eq4"), EricDub.get("eq5"));
// Example taken from function sur_d. Here coefficients names are a1 to a15 and are not given as input of the function.
// # of iterations is set to default. Results are printed.
EricDub.sur("igm=c1*fgm+c2*cgm+c3", "ich=c1*fch+c4*cch+c5", "ige=c6*fge+c7*cge+c8",
    EricDub.eval("'namecoef='+joinstr('c',string([1:8]),',')"), "itmax=20", "noprint");
// Example 2 makes use of options on itmax and on the name of the coefficients.
// Note that the coefficient c1 is imposed to be the same in equations 1 and 2.
