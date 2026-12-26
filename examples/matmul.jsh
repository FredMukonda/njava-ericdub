// matmul: mimics gauss operation .*: perform matrix multiplication even if matrices are not of the same dimension, but are row or column compatible
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x1=ones(7,1);x2=[1:7]';y = lag([x1 x2],1,4);z=0.5*ones(7,1);matmul(y,z)");
// returns:
// !   2.     2.  !
// !    .5     .5 !
// !    .5    1.  !
// !    .5    1.5 !
// !    .5    2.  !
// !    .5    2.5 !
// !    .5    3.  !

EricDub.run("x=[ones(7,1) x2]; w=grand(7,1,'unf',0,1);");
var xstar = EricDub.matmul(EricDub.get("x"), EricDub.eval("sqrt(w)"));
xstar.show();
// Example taken from function robust: makes the term by term multiplication of each column of matrix x ((nxk) matrix of exogenous variables) by the (nx1) vector of weights for the ongoing weighted least squares estimation.
