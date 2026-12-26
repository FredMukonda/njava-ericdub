// exploeqs: retrieve from the equations the list of endogenous, exogenous and instruments for a Two-Stage or Three-Stage Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("grun");
EricDub.run("ige=grun(:,1); fge=grun(:,2); cge=grun(:,3); igm=grun(:,7); fgm=grun(:,8); cgm=grun(:,9);");
// variables of a system of two equations, with an instrument
EricDub.let("namez", new String[]{"igm", "ige", "fgm", "cgm", "fge", "cge"});
var z = EricDub.explone(EricDub.get("namez"));
EricDub.let("z", z);
EricDub.run("[xall,lx1,ly1,endoeq,nameinst,lindx1,lindy1]=exploeqs(2,list(['fgm';'cgm'],['fge';'cge']),['igm';'ige'],z,namez)");
