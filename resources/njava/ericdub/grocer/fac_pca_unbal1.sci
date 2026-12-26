function res = fac_pca_unbal1(Z,meth)

// PURPOSE: Principal component Factor estimation on an
// unbalanced panel
// ------------------------------------------------------------
// INPUT: 
// * Z = a (nobs x k) matrix, collecting the variables 
// * meth  = 'stan' if the user wants to perform the
//   analysis on standardized variables
// ------------------------------------------------------------
// OUTPUT: 
// res = a results tlist, with:
// - res('meth') = 'Factor estimation on an unbalanced panel'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('extrapolated y') = the original panel, with missing
//   values estimated using longitudinal common factor, by
//   means of OLS
// - res('loadings') =  a (k x 1) vector, collecting the 
//   factor loadings
// - res('factors') = a (n x 1) vector collecting the
//   longitudinal common factor
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique
// M. Quilis


// Data dimension
[n, k] = size(Z);

// Selecting longitudinal panel
rex = common_sample(Z);
ZL = rex.ZL;

// Estimating common factor and loadings
resL = fac_pca1(ZL, 1, 1,'no',meth);
f = resL('factors');
L = resL('loadings');

// Estimating "loadings" for unbalanced subpanel using OLS
k_noL = length(rex.index_noL);
bet = zeros(k_noL,1);

for j=1:k_noL
    aux = rex.index_noL(j);
    t1 = rex.t_ini(aux);
    t2 = rex.t_end(aux);
    bet(j) = ols0(studentize(Z(t1:t2,j)), studentize(f(t1:t2)));
end

// Estimating missing values to "balance" the unbalanced subpanel
Zaux = zeros(n,k);
for j=1:k_noL
   aux = rex.index_noL(j);
   t1 = rex.t_ini(aux);
   t2 = rex.t_end(aux);
   if (t1 > 1) then
      Zaux(1:t1,aux) = bet(j) * f(1:t1);
   end
   if (t2 < n) then
      Zaux(t2:$,aux) = bet(j) * f(t2:$);
   end
end

// Forming filled panel
Zfilled = Zaux + rex.Z0;

// Combined loading matrix
Lfilled = zeros(k,1);
Lfilled(rex.index_L) = L;
Lfilled(rex.index_noL) = bet;

// Loading structure
res=tlist(['results';'meth';'y';'standardization';'extrapolated y';'loadings';'factors'], 'Factor estimation on an unbalanced panel',Z,meth,Zfilled,Lfilled,f);

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
