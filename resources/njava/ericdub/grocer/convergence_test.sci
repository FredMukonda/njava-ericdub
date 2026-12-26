function [converged] = convergence_test(fval,previous_fval,threshold)

// PURPOSE: Check convergence of an objective function
// ------------------------------------------------------------------------
// SYNTAX:  converged = convergence_test(fval, previous_fval, threshold);
// ------------------------------------------------------------------------
// OUTPUT: converged = 1 if convergence is achieved, 0 othrewise
// ------------------------------------------------------------------------
// INPUT: fval          --> current value of the objective function
//        previous_fval --> previous value of the objective function
//        threshold     --> OPTIONAL threshold (default 1e-4)
// ------------------------------------------------------------------------
// REFERENCE: Press, W.H. et al (2007) """"Numerical Recipes in C"""".

//% NOTE: We have converged if the slope of the function falls below
// ''threshold'', i.e., |f(t)-f(t-1)|/avg < threshold,
// where avg = (|f(t)|+|f(t-1)|)/2 and ''threshold'' defaults to 1e-4.

// written by:
//  Enrique M. Quilis

// Version 1.0 [May 2019]

[nargout,nargin]=argn(0)
// Setting default for threshold
if nargin < 3 then
  threshold = 0.0001;
end;

// Checking for convergence
converged = 0;
delta_fval = abs(fval-previous_fval);
avg_fval = (abs(fval)+abs(previous_fval)+%eps)/2;

if (delta_fval / avg_fval) < threshold then
  converged = 1;
end;

endfunction
