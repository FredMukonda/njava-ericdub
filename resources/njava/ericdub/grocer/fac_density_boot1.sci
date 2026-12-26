function res = fac_density_boot1(Z,meth,n_samples)

// PURPOSE: Factor density estimation using cross-section
// bootstrap
// ------------------------------------------------------------
// INPUT: 
// * Z = a (nobs x k) matrix, collecting the variables 
// * meth  = 'stan' if the user wants to perform the
//   analysis on standardized variables
// * n_samples = an integer, the number of resamples
// ------------------------------------------------------------
// OUTPUT:  
// res = a results tlist, with:
// - res('meth') = 'factor density via bootstrapping'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('# of draws') = an integer, the # of draws
// - res('factors') = a (nobs x nb_draws) matrix, the factor
//   density
// - res('factors percentiles') = a (nobs x 5) matrix, the
//   percentiles (2.5, 25, 50, 75 and 97.5)
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique
// M. Quilis


// Data dimension
[n,k] = size(Z);

// Pre-allocation
Fb = zeros(n,n_samples);

for draw=1:n_samples
  // Bootstrapping
   index = grand(k,1,'uin',1,k);
   Zb = Z(:,index);
   // Factor estimation
   resb = fac_pca1(Zb,1,1,'no',meth);
   Fb(:,draw)=resb('factors')
end;

// -----------------------------------------------------------------------
// Selected percetiles
F_per=quantile(Fb',0.01*[2.5,25,50,75,97.5]')

// -----------------------------------------------------------------------
// Loading structure
res=tlist(['results';'meth';'y';'standardization';'# of draws'; 'factors';'factors percentiles'], 'Factor density estimation via bootstrapping',Z,meth=='stan',n_samples,Fb,F_per);

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
