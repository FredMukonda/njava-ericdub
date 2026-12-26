// gmm1: Estimate model parameters using GMM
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
var uout = EricDub.gmm1(EricDub.get("y"), EricDub.get("b0"), EricDub.get("gmmopt"), EricDub.get("X"), EricDub.get("X"));
