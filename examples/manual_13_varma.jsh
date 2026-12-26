// The commands of chapter 13 of the manual of Grocer (varma)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varma_d");
var elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
EricDub.let("elec_cons", elec_cons);
var resacf = EricDub.acf("elec_cons", "m=30");
resacf = EricDub.pacf("elec_cons", "m=30");
EricDub.load("varma_d");
elec_cons = EricDub.transdif(EricDub.get("seriesa"), 0, 1, 1, 12);
var results = EricDub.varma(elec_cons, EricDub.EMPTY, EricDub.EMPTY, 0, 0, 0, 12);
results = EricDub.varma(elec_cons, EricDub.EMPTY, EricDub.EMPTY, -0.7, -0.8, 0.003, 12, "init=own");
EricDub.load("varma_d");
var z1 = EricDub.transdif(EricDub.eval("mink(:,3)"), 1, 1);
EricDub.run("z2 = mink(:,2)-mean(mink(:,2));");
EricDub.let("z1", z1);
EricDub.run("""
muskrat=z1
mink=z2(2:62)
""");
EricDub.let("phi1", new String[][]{{"0", "=0"}, {"=0", "0"}});
EricDub.let("phi2", new String[][]{{"0", "=0"}, {"=0", "0"}});
EricDub.let("phi3", new String[][]{{"0", "=0"}, {"=0", "=0"}});
EricDub.let("phi4", new String[][]{{"0", "=0"}, {"=0", "=0"}});
EricDub.let("theta", new double[][]{{0, 0}, {0, 0}});
EricDub.let("sigma", new double[][]{{0, 0}, {0, 0}});
var result = EricDub.varma(new String[][]{{"muskrat", "mink"}}, EricDub.eval("[phi1,phi2,phi3,phi4]"), EricDub.EMPTY,
    EricDub.get("theta"), EricDub.EMPTY, EricDub.get("sigma"), 1);
