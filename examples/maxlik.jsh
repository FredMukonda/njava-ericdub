// maxlik: maximize a (log likelihood) function
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[y,namey,x]=explouniv('delts(lm1-lp)',list('delts(lp)','rnet','lagts(1,lm1-lp-ly)','cte'))");
// minus the log-likelihood of a regression, as a function of its coefficients and of the log of the variance
EricDub.run("deff('f=mylike(b,y,x)','n=size(y,1); k=size(x,2); e=y-x*b(1:k); f=0.5*(n*log(2*%pi)+n*b(k+1)+e''*e/exp(b(k+1)))')");
var oresult = EricDub.maxlik(EricDub.get("mylike"), EricDub.eval("[zeros(4,1);-6]"), EricDub.get("y"), EricDub.get("x"));
EricDub.let("oresult", oresult);
EricDub.run("oresult(2)");
// compare with ordinary least squares
EricDub.run("ols1(y,x)('beta')");
