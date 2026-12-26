// olsarma: perform the estimation of an ols model with arma errors
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("y=cumsum(grand(60,1,'nor',0,1)); x=ones(60,1); x1=grand(60,1,'nor',0,1); x2=grand(60,1,'nor',0,1); x3=ones(60,1);");
var r = EricDub.olsarma(new double[][]{{0, 0}}, 0, "y", "x");
r = EricDub.olsarma(new String[][]{{"=0.5", "0"}}, "-0.9<0.9", "y", "x1", "x2", "x3");

// Example 1 estimates the model y=x*b+U where U follows an ARMA(2,1) model.
// Example 2 performs the regression of y on x1, x2, x3 with errors following an ARMA(2,1) model, the first AR coefficient constrained to 0.5 and the MA coefficient constrained to lie between -0.9 and 0.9.
