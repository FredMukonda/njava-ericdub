// tobit: computes Tobit Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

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
var r = EricDub.tobit("yr", "xr");

// Example taken from tobit_d. The endogenous varaible is y, x is a matrix of exogenous variables. Hessian calcualtion method is dfp and maximum
// # of iterations is set to 1000.
