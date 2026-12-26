function [raic,rbic]=facml_test1(Z, max_iter, delta)

// PURPOSE: 
// ------------------------------------------------------------
// INPUT:
// * Z= a (T x k) real matrix 
// * max_iter= Maximum # of iterations for the maximum 
//  likelihood estimation
// * max_iter= Maximum # of iterations for the maximum 
//  likelihood estimation
// ------------------------------------------------------------
// OUTPUT:
// * raic = the tlist estimation result from a factor estimation
//   chosen with the aic criterion
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by
// Enrique M. Quilis


k=size(Z,2)
lik = zeros(k-1,1);
aic = lik;
bic = lik;

aic_min=%inf
bic_min=%inf

// Collecting log likelihood across number of factors
for r=1:k-1
   rex = factor_ml(Z,r,max_iter,delta);
   lik(r) = rex.loglik($);
   aic(r) = rex.aic;
   bic(r) = rex.bic;
   if aic(r) < aic_min then
      raic=rex
      aic_min=aic(r)
      nb_aic=r
   end
   if bic(r) < bic_min then
      rbic=rex
      bic_min=bic(r)
      nb_bic=r
   end
end
    
scf()
subplot(1,2,1)
pltseries0(lik,[],'Likelihood profile',1:k-1,-1)

subplot(2,2,2)
pltseries0(aic,[],'AIC',1:k-1,-1)
[AICmin,ind]=min(aic)
write(%io(2),'selected # of factors selected by aic criterion is: '+string(nb_aic))

subplot(2,2,4)
pltseries0(bic,[],'BIC',1:k-1,-1)
write(%io(2),'selected # of factors selected by bic criterion is: '+string(nb_bic))

endfunction
