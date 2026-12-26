// johansen_eigen: calculate eigen values of a johansen procdure
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var y = EricDub.explone(new String[]{"lm1", "ly", "lp", "rnet"});
EricDub.let("grocer_k", 2);
EricDub.let("y", y);
EricDub.run("exo_st=ones(size(y,1),1); exo_lt=[];");
var dy = EricDub.tdiff(y, 1);
EricDub.let("dy", dy);
var exo = EricDub.trimr(EricDub.eval("[mlag(dy,grocer_k),exo_st]"), EricDub.eval("grocer_k+1"), 0);
exo.show();
var lagy = EricDub.trimr(EricDub.eval("[lag(y,1),exo_lt]"), EricDub.eval("grocer_k+1"), 0);
lagy.show();
dy = EricDub.trimr(dy, EricDub.eval("grocer_k+1"), 0);
dy.show();
EricDub.let("lagy", lagy);
EricDub.let("dy", dy);
EricDub.let("exo", exo);
EricDub.run("[flag,a,evec,lr1,lr2,pi]=johansen_eigen(dy,exo,lagy)");
// Example taken from function johansen. Starting from a matrix y of variables in level,
// a matrix of short run exogenous variables exo_st and a matrix of long run exogenous variables exo_lt,
// builds the lagged matrix dy, the matrix of the short run dynamic exo_st and the matrix of
// the long run cointegration space exo_lt and calculates the corresponding cointegration eigenvalues and eigenvectors.
