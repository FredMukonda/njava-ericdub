// gmmS: Calculates the spectral density matrix S in GMM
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
b=[0;1;-1]; Y=y; Z=X;
gmmopt=tlist(['gmm';'momt';'jake';'S';'Seval'],'gmmLinM','gmmLinJ','W',0);
gmmopt(1)($+1)='i'; gmmopt('i')=2; gmmopt(1)($+1)='north'; gmmopt('north')=3; gmmopt(1)($+1)='Strim'; gmmopt('Strim')=0; gmmopt(1)($+1)='W0'; gmmopt('W0')='I';
""");
var S = EricDub.gmmS(EricDub.get("b"), EricDub.get("gmmopt"), EricDub.get("Y"), EricDub.get("X"), EricDub.get("Z"));
// Example taken from gmm1:
