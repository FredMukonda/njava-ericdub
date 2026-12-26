// logn_inv: computes inverse cdf (quantile) of the lognormal distribution
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var x = EricDub.logn_inv(new double[][]{{0.1, 0.5, 0.9}}, EricDub.eval("2*ones(1,3)"), EricDub.eval("3*ones(1,3)"));
x.show();
// Provide a (1x3) vector of the cumulative distribution function of a lognormal law with mean log(2) and variance 3 (for the log of the law) at values 0.1, 0.5 and 0.9.
x = EricDub.logn_inv(EricDub.eval("([1:9]')/10"));
x.show();
// Provides a (9x1) vector of the cumulative distribution function of a lognormal law of mean 0 and variance 1 (for the log of the law) at values 0.1, 0.2,...0.9.
