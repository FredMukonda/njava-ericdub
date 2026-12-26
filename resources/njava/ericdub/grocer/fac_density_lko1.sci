function [res] = fac_density_lko1(Z,meth,nb_draws,tau)

// PURPOSE: Factor density resampling using the leave k-out
// method (rejection prob.=tau)
// ------------------------------------------------------------
// INPUT:
// * Z = a (nobs x k) matrix, collecting the variables 
// * meth  = 'stan' if the user wants to perform the
//   analysis on standardized variables
// * nb_draws = an integer, number of resamples
// * tau = Rejection probability (OPTIONAL: default=0.1)
// ------------------------------------------------------------
// OUTPUT:  
// res = a results tlist, with:
// - res('meth') = 'factor density via leave k-out resampling'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('# of draws') = an integer, the # of draws
// - res('rejection prob.') = a real, the rejection
//   probability
// - res('factors') = a (nobs x nb_draws) matrix, the factor
//   density
// - res('factors percentiles') = a (nobs x 5) matrix, the
//   percentiles (2.5, 25, 50, 75 and 97.5)
// - res('k out resampling') =  a (nobs x nb_draws) matrix, the
//    number of variables kept at each draw
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique
// M. Quilis

[nargout,nargin]=argn(0)
// Default rejection probability
if nargin==3 then
  tau = 0.1;
end;

// 1f model
r = 1;

// Minimum number of series to perform factor analysis
m = 2;

// Data dimension
[n,k] = size(Z);

// Pre-allocation
Fb = zeros(n,nb_draws);
k_lko = zeros(nb_draws,1);

// -----------------------------------------------------------------------
// Leave k-out resampling
for b=1:nb_draws
  epsilon = rand(1,k);
  index = epsilon > tau;
  nb = sum(index);
  if nb >= m then
      index = index .*(1:k);
      Zb = Z(:,index ~=0);
      // Factor estimation
      resb = fac_pca1(Zb,1,1,'no',meth)
      Fb(:,b)=resb('factors')
      k_lko(b)=nb
   end;
end;

// -----------------------------------------------------------------------
// Selected percetiles
F_per=quantile(Fb',0.01*[2.5,25,50,75,97.5]')

// -----------------------------------------------------------------------
// Loading structure
res=tlist(['results';'meth';'y';'standardization';'# of draws'; 'rejection prob.';'factors';'factors percentiles';'k out resampling'], 'factor density via leave k-out resampling',Z,meth=='stan',nb_draws,...
tau,Fb,F_per,k_lko)

endfunction
// Modified for EricDub, NJava project, December 2026: the function had not the name of its file
