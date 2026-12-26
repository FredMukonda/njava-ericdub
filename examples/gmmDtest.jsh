// gmmDtest: performs D test of model comparison for efficient GMM as proposed by Newey & West (1987)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("X = [ones(1000,1) grand(1000,1,'nor',0,1) grand(1000,1,'nor',0,1)];");
EricDub.let("b", new double[]{0, 1, -1});
EricDub.run("""
e = grand(1000,1,'nor',0,1);
y = X*b + e;

gmmopt = tlist(['gmm';'momt';'jake';'prt';'gmmit';'S']);
gmmopt('prt')=1;
gmmopt('gmmit') = 1;
gmmopt('S')='W';
gmmopt('momt')='gmmLinM';
gmmopt('jake')='gmmLinJ';

b0=zeros(3,1);
""");
var uout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X'", "ivar='X'", "parm0=b0");
var W0 = uout.get("W");
EricDub.let("W0", W0);
var rout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X(:,2:3)'", "ivar='X'", "parm0=[0;0]", "Win=W0", "noprint");
var rd = EricDub.gmmDtest(uout, rout, 1);

// Examples taken from gmmLin_d() : the first parameter is set to 0
// and the model is reestimated with the prior weighting matrix,
// then the test is performed.
