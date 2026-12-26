// tobit_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example using tobit()
// prt()
// Tobit (censored) regression
// USAGE: tobit_d

// generate uncensored data
// generate uncensored data

EricDub.run("""
xr = grand(200,5,'nor',0,1);
bet = ones(5,1);
yr = xr*bet+rand(200,1,'n');
""");
// now censor the data
EricDub.run("""
for i = 1:200
  if yr(i,1)<0 then
    yr(i,1) = 0;
  end
end
""");
// an example which provide only the results without
// printing them
var r = EricDub.tobit("yr", "xr", "noprint");

// an example with y and x between quotes: the endogenous
// variable is printed as y and the exogenous ones as
// x_1,x_2,x_3,x_4,x_5
// options hess and maxit are also given
// reults are not kept
EricDub.tobit("yr", "xr", "hess=dfp", "maxit=1000");
r.show();
