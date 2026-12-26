// theta2arma: Converts a VARMA model to reduced form VARMAX notation. The input arguments corresponding to the model: (I + AR1B + ... +ARpB^p)(I + ARS1B^s + ... + ARSpsB^pss) y(t) = (G0 + G1B + ... + GtB^l) 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1988q4");
var results = EricDub.varma("rnet", new double[][]{{0, 0}}, EricDub.EMPTY, new double[]{0}, EricDub.EMPTY, 0, 1,
    "exo='const'", "Gexo=1", "noprint");
EricDub.let("results", results);
EricDub.run("""
theta=results('coeff'); theta2mat=results('theta2mat'); grocer_e4param=results('e4param'); grocer_E4OPTION=sete4opt('vcond=lyap','var=fac');
[F,A,V,G]=theta2arma(theta,theta2mat)
""");
// Taken from function theta2fr. Since this function is an intermediate calculation in an VARMA estimation, it would be diffcult
// to use it outside this framework.
