// nls: non linear least-squares regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("smpt");
var r = EricDub.nls("smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)");
// provide the estimation of the equation 'smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)'
// over the period 1980-1999 (note that since there are 2 lags in the equation, the bounds are adjusted
// to withdraw the first 2 years of smptr), starting with random values (note the double quotes
// before and the triple quotes after normal).

r = EricDub.nls("smptr/lagts(smptr)-1=b1+b2*(lagts(smptr)/lagts(2,smptr)-1-b1)", "coef=[b1;b2]");
// the same as above, except that the names of the coefficients are not numbered 'a', so must be declared

r = EricDub.nls("smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)", "init=rand(2,1),'normal'");
// the same as above, except that the names of the coefficients are not numbered 'a', so must be declared

EricDub.bounds("1980a", "1999a");
r = EricDub.nls("smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)");
// same as before except that the bounds are explicitely defined

r = EricDub.nls("smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)", "init=[0.5;0.5]", "maxit=1000");
// same as before except that starting values are set to [0.5 ;0.5] and that the maximum # of iterations is set to 1000.

EricDub.let("r", r);
EricDub.run("s=series(smptr) ; s0=s(3:22) ; s1=s(2:21) ; s2=s(1:20) ;r=nls('s0./s1-1=a1+a2*(s1./s2-1-a1)')");
// same as before except that it uses the vector representation of the ts (trickier, but quicker).
