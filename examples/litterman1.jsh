// litterman1: Temporal disaggregation using the Litterman method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xesp");
EricDub.run("""
opt=tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],...
',''ar'',1e4,1e4',',''b'',-0.99,0.99',',2*%eps,1000',1e-5)
[y,res] = litterman1(Y,x,-1,4,1e-5,'wls','optimg',opt);
""");
// With Y and x taken from the database GROCERDIR+'/data/xesp.dat',
// provides quarterly disaggregation of (22 x 1) matrix Y (representing annual Spanih exportations) with (88 x 1) matrix x.
// Annual series are built by summing quarterly series (3rd arg. set to -1);
// the order of aggregation is 4 (4th arg. set to 4);
// the increment used for the numerical derivation is 1e-5 (5th arg. set to 1e-5)
// and the estimation method is weigthed least squares (6th arg. set to 'wls').
// Optimization function is Grocer 'optimg' with parameters entered in tlist opt.
