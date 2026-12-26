// explosys: from a series of equations retrieve the matrix of exogenous variables, taking into acount the constraints (if any) imposed on the coefficients; the equations must be linear in the coefficients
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

for i=1:15 do execstr('a'+string(i)+'=1'); end
""");
EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.let("eq4", "iwest=a10*fwest+a11*cwest+a12");
EricDub.let("eq5", "iuss=a13*fuss+a14*cuss+a15");

EricDub.run("""
[x,y,grocer_boundsvarb,grocer_prests,listcoef,namey,ncoefeqs]=explosys('a'+string([1:15]'),['+' ; '-' ; '*' ; '/' ; ')'],...
                                                              ['=' ; '+' ; '(' ; '-' ; '*'],%f,%f,eq1,eq2,eq3,eq4,eq5)
""");
// This example is adapted from function sur_d, applying the sur method to Greene textbook example.
