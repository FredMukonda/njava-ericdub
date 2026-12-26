// The commands of chapter 25 of the manual of Grocer (gmm)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("X = [ones(1000,1) grand(1000,1,'nor',0,1) grand(1000,1,'nor',0,1)];");
EricDub.let("b", new double[]{0, 1, -1});
EricDub.run("""
e = grand(1000,1,'nor',0,1);
y = X*b + e;
gmmopt = tlist(['gmm';'momt';'jake';'prt';'gmmit';'S']);
gmmopt('prt')=1;
gmmopt('gmmit')=1;
gmmopt('S')='W';
gmmopt('momt')='gmmLinM';
gmmopt('jake')='gmmLinJ';
b0=zeros(3,1);
""");
var uout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X'", "ivar='X'", "parm0=b0");
var olsout = EricDub.hwhite(EricDub.get("y"), EricDub.get("X"));
var W0 = uout.get("W");
EricDub.let("W0", W0);
EricDub.run("""
gmmopt(1)($+1) = 'W0';
gmmopt('W0') = 'Win';
""");
var rout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X(:,2:3)'", "ivar='X'", "parm0=[0;0]", "Win=W0", "noprint");
var rd = EricDub.gmmDtest(uout, rout, 1);
EricDub.let("R", new double[][]{{1, 0, 0}});
EricDub.let("r", 0);
var rw = EricDub.gmmWald(uout, EricDub.get("R"), EricDub.get("r"));
EricDub.let("R", "p1");
rw = EricDub.gmmNlWald(uout, EricDub.get("R"));
EricDub.run("gmmopt('W0')='Z';");
rout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X(:,2:3)'", "ivar='X'", "parm0=[0;0]", "noprint");
var rlm = EricDub.gmmLM(uout, rout, new double[][]{{0, 1, 1}}, 1);
