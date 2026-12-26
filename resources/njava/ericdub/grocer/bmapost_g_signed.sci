function lpost = bmapost_g_signed(y,x,vin,g,signs)
 
// PURPOSE: evaluates log marginal posterior of OLS bma model
// (OLS Bayesian model averaging) with sign restrictions
//-----------------------------------------------------------
// INPUTS:
// . y 		= dependent variable vector (nobs x 1)
// . x	 	= explanatory variables matrix (nobs x k)
// . vin = a 1xk vector of columns to use from x
// . g 		= g-prior
// . signs = a vector of size(k x 1), collecting the sign 
//   restictions:
//   - 1 if the coefficient of the corresponding variable
//     should be positive
//   - 1 if the coefficient of the corresponding variable
//     should be negative
//   0 if the coefficient of the corresponding variable
//     should not be restricted
//-----------------------------------------------------------
// RETURNS: lpost = log marginal posterior, a scalar
//                  containing the log marginal
//-----------------------------------------------------------
// Fernandez,Carmen, Eduardo Ley, and Mark F. J. Steel, (2001)
// "Benchmark priors for bayesian model averaging",
// Journal of Econometrics, Volume 100, number 2, pp. 381-427.
// ----------------------------------------------------------
// Copyright E. Michaux (2004)
// http://grocer.toolbox.free.fr/grocer.html
 
[nobs,nvar] = size(x)
 
e=ones(nobs,1)/nobs
ys = y-(e .*. (e'*y))
	
gpond=g/(1+g)

xi = x(:,vin)   
xt = [e , (xi - (e .*. (e'*xi)))]
signs1=[0 ; signs(vin)]
[xpxi,xpxixp]=invxpx(xt)
b=xpxixp*y
wrong_signs=find((signs1 .* b) < 0)
if isempty(wrong_signs) then
   res = y - xt*b
   lpost = 0.5*nvar*log(gpond)-0.5*(nobs-1)*log((1-gpond)*(res'*res)+gpond*(ys'*ys))
   
else
   // calculate the Student t ignoring the variance of residuals
   // since we are only interested in ranging them  
   lpost=-%inf
end

endfunction
