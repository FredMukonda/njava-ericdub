// gmmLin_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo program for GMM estimation of a linear model
// and performs tests of coefficient restrictions

System.out.println("Demo program for GMM estimation of a  linear model");
System.out.println("The model is y = X*b with b=[0;1;-1]");
System.out.println("We will generate some data, estimate by OLS (using White SE), then");
System.out.println("estimate by GMM and compare.");

EricDub.run("""
lines(0);
X = [ones(1000,1) grand(1000,1,'nor',0,1) grand(1000,1,'nor',0,1)];
""");
EricDub.let("b", new double[]{0, 1, -1});
EricDub.run("""
e = grand(1000,1,'nor',0,1);
y = X*b + e;
""");
var olsout = EricDub.hwhite(EricDub.get("y"), EricDub.get("X"));

System.out.println(" Now we define a tlist variable to tell GMM what to do.");
EricDub.run("""
gmmopt = tlist(['gmm';'momt';'jake';'prt';'gmmit';'S']);
gmmopt('prt')=1;
gmmopt('gmmit') = 1;
gmmopt('S')='W';
gmmopt('momt')='gmmLinM';
gmmopt('jake')='gmmLinJ';
""");
System.out.println("gmmopt is");
System.out.println();
EricDub.run("disp(gmmopt);");
System.out.println("We need some starting values b0=zeros(3,1)");
EricDub.run("b0=zeros(3,1);");
// halt();write(%io(2),'Strike a key to continue','(a)');

var uout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X'", "ivar='X'", "parm0=b0");

EricDub.run("halt();write(%io(2),'Strike a key to continue','(a)');");
System.out.println("We will know perform some tests of parameter restriction");
System.out.println("  we want to test if b3=0");
System.out.println();
EricDub.let("br", new double[]{0, 0});
EricDub.let("bu", new double[]{0, 0, 0});
EricDub.run("gmmopt('prt')=0;");
System.out.println("We will start with the D-test");
System.out.println("We estimate the constrained model on the prior W");
System.out.println("W0 = uout('W');  gmmopt('W0') = 'Win';");
System.out.println("rout=gmm('y',gmmopt,'exo='X(:,2:3)'','ivar=''X'','Win=W0','parm0=[0;0]');");
System.out.println("then we perfom the test:");
System.out.println("rd = gmmDtest(uout,rout,1)");
System.out.println();
var W0 = uout.get("W");
EricDub.let("W0", W0);
EricDub.run("""
gmmopt(1)($+1) = 'W0';
gmmopt('W0') = 'Win';
""");
var rout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X(:,2:3)'", "ivar='X'", "parm0=br", "Win=W0", "noprint");
var rd = EricDub.gmmDtest(uout, rout, 1);

EricDub.run("halt();write(%io(2),'Strike A Key to Continue','(a)');");
System.out.println("Wald test using unconstrained estimates");
System.out.println("R = [1 0 0]; r = 0;");
System.out.println("rw=gmmWald(uout,R,r);");
System.out.println();
EricDub.let("R", new double[][]{{1, 0, 0}});
EricDub.let("r", 0);
var rw = EricDub.gmmWald(uout, EricDub.get("R"), EricDub.get("r"));

System.out.println("check if the non-linear Wald gives the same results");
System.out.println("the constraint is written R=['p1'] with p1 the first parameter");
System.out.println();
EricDub.let("R", "p1");
rw = EricDub.gmmNlWald(uout, EricDub.get("R"));

EricDub.run("halt();write(%io(2),'Strike A Key to Continue','(a)');");
System.out.println("LM test using the unconstrained objective function at the constrained estimate");
System.out.println();
EricDub.run("gmmopt('W0')='Z';");
rout = EricDub.gmm("y", EricDub.get("gmmopt"), "exo='X(:,2:3)'", "ivar='X'", "parm0=br", "noprint");
var rlm = EricDub.gmmLM(uout, rout, new double[][]{{0, 1, 1}}, 1);
