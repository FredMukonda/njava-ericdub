// logn_pdf: pdf of the lognormal distribution for each component of x with mean m, variance v
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.logn_pdf(new double[][]{{0.2, 0.5, 1.5}}, EricDub.eval("2*ones(1,3)"), EricDub.eval("3*ones(1,3)"));
x.show();
// Provides a (1x3) vector of the probability distribution function of a lognormal law
// with mean log(2) and variance 3 (for the log of the law) at values 0.2, 0.5 and 1.5.
x = EricDub.logn_pdf(EricDub.eval("[1:5]'"));
x.show();
// Provides a (5x1) vector of the probability distribution function of a lognormal law
// of mean 0 and variance 1 (for the log of the law) at values 1, 2, 3, 4 and 5.
