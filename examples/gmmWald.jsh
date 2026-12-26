// gmmWald: performs linear Wald test for GMM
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
EricDub.let("R", new double[][]{{1, 0, 0}});
EricDub.let("r", 0);
var rw = EricDub.gmmWald(uout, EricDub.get("R"), EricDub.get("r"));
// Example taken from gmmLin_d(): test if the first parameter is null
