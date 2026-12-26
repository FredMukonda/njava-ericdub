// arma_dv: Computes the partial derivatives of the matrices in reduced form of a VARMAX model with respect to i-th parameter of the theta vector
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1988q4");
var results = EricDub.varma("rnet", new double[][]{{0, 0}}, EricDub.EMPTY, new double[]{0}, EricDub.EMPTY, 0, 1,
    "exo='const'", "Gexo=1", "noprint");
EricDub.let("results", results);
EricDub.run("theta=results('coeff'); theta2mat=results('theta2mat'); grocer_e4param=results('e4param'); grocer_E4OPTION=sete4opt('vcond=lyap','var=fac'); di=1;");
// derivatives of the matrices of the model with respect to the first parameter

EricDub.run("[F,dF,A,dA,V,dV,G,dG] = arma_dv(theta,theta2mat,di);");
// Examples taken from function fr_dv(); this is an intermedaite in the calculation of the derivative of
// the information matrix with respect to the parameters (see function imod())
