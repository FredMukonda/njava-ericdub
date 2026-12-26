// syslist: explode a list of equations into the lists of variables, coefficients, their index in each equation, value of endogenous variables, name of exogenous variables and, if necessary, updates the bounds
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("grun");
EricDub.run("""
for i=1:9 do execstr('a'+string(i)+'=1'); end
ige=grun(:,1); fge=grun(:,2); cge=grun(:,3); igm=grun(:,7); fgm=grun(:,8); cgm=grun(:,9); ich=grun(:,10); fch=grun(:,11); cch=grun(:,12);
un=ones(20,1);
""");
EricDub.let("eq1", "igm=a1*fgm+a2*cgm+a3");
EricDub.let("eq2", "ich=a4*fch+a5*cch+a6");
EricDub.let("eq3", "ige=a7*fge+a8*cge+a9");
EricDub.run("[lx,listcoef,ncoefeqs,xx,namexos,boundsvarb]=syslist(list(eq1,eq2,eq3),'a'+string([1:9]'),[])");
