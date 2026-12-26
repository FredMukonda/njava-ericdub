// sur_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using sur(),
// seemingly unrelated regression estimation
// with and without iteration on the error var-cov matrix
// USAGE: sur_d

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
// (order follows that in Green, 1997)

EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.let("eq4", "iwest=a10*fwest+a11*cwest+a12");
EricDub.let("eq5", "iuss=a13*fuss+a14*cuss+a15");

EricDub.bounds();
var r = EricDub.sur(EricDub.get("eq1"), EricDub.get("eq2"), EricDub.get("eq3"), EricDub.get("eq4"), EricDub.get("eq5"));

System.out.println("if you want to see an example with unequal numbers of observations, type a key");
System.out.println("else, click on abort in the menu");
EricDub.run("halt()");
EricDub.load("suruneq_d");

EricDub.bounds("1a", "32a");
var rsur = EricDub.sur("vkbus=a1*pob+a2*pibloc+a3*bus", "vkpar=a4*pob+a5*pibloc+a6*par", "vktax=a7*pob+a8*pibloc+a9*tax",
    "vkcam=a10*pob+a11*pibloc+a12*cam", "vkcom=a13*pob+a14*pibloc+a15*com", "vkmot=a16*pob+a17*pibloc+a18*mot",
    "unequal");
r.show();
