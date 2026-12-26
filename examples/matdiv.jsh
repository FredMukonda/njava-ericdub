// matdiv: mimics gauss operation ./: perform matrix division even if matrices are not of the same dimension, but are row or column compatible
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';y = lag([x1 x2],1,4);z=0.5*ones(7,1);matdiv(y,z)");
// returns:

// !   8.    8.  !
// !   2.    2.  !
// !   2.    4.  !
// !   2.    6.  !
// !   2.    8.  !
// !   2.    10. !
// !   2.    12. !

EricDub.run("x=[ones(7,1) x2]; resid=abs(grand(7,1,'nor',0,1));");
var w = EricDub.matdiv(EricDub.get("x"), EricDub.get("resid"));
w.show();
// Example taken from lad: makes the term by term division of each column of matrix x ((nxk) matrix of exogenous variables) by the (nx1) vector of absolute residuals from the ols regression of y on x.
