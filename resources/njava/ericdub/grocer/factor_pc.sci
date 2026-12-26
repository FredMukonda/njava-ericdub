function [res] = factor_pc(Z,r,%type)


// PURPOSE: Static factor model. Estimation: Principal Component (PC)
// ---------------------------------------------------------------------
// SYNTAX:  res = factor_pc(Z,r,type);
// ---------------------------------------------------------------------
// OUTPUT: res: a structure...
//           meth = ''Principal Component''
//           n       ----> Number of observations
//           k       ----> Number of variables
//           r       ----> Number of common factors
//           d       ----> Eigenvalues kx1
//           mu      ---> Mean of Z kx1
//           sZ      ---> Std. dev. of of Z kx1
//           L       ----> Loading matrix kxr
//           Phi     ----> VCV of specific factors kxk kxk
//           comm    ----> Communalities kx1
//           F       ----> Common factors time series nxr
//           U       ----> Idiosyncratic factors time series nxk
//           scores  ----> Scoring matrix rxk
//           Fb      ----> Common factors t.s. nxr (Bayesian)
//           Ub      ----> Idiosyncratic factors t.s. nxk (Bayesian)
//           scoresb ----> Scoring matrix rxk (Bayesian)
// ---------------------------------------------------------------------
// INPUT: Z     = nxk time series matrix, columnwise
//        r     = 1x1 number of common factors: r<k
//        type : 1x1 type of association matrix
//          0 -> covariances (VCV matrix)
//          1 -> correlations
// ---------------------------------------------------------------------
// LIBRARY: sorteig, standardize
// ---------------------------------------------------------------------
// SEE ALSO: factor_ml, cseig, decomp_comm, fa_prt, fa_plt
// ---------------------------------------------------------------------

// written by:
//  Enrique M. Quilis

// Version 2.1 [April 2019]

// ---------------------------------------------------------------------
// Data dimension and checking
[n,k] = size(Z);

// Check
if r > k then
  error("*** NUMBER OF COMMON FACTORS GREATER THAN NUMBER OF VARIABLES ***");
end;

//% ---------------------------------------------------------------------
// Association matrix
select %type
  case 0 then
    G = cov(Z);
    mu = mean(Z,"m")';    // !! L.53: La fonction Matlab std n'est pas encore convertie, la séquence d'appel originale est utilisée.
    sZ = mtlb_t(std(Z));
    Zs = standardize(Z,1,0);
  case 1 then
    // !! L.56: La fonction Matlab corrcoef n'est pas encore convertie, la séquence d'appel originale est utilisée.
    G = corrcoef(Z);
    mu = zeros(k,1);    sZ = ones(k,1);
    // !! L.58: La fonction inconnue standardize n'est pas convertie, la séquence d'appel originale est utilisée.
    Zs = standardize(Z,1,1);
end;

//% ---------------------------------------------------------------------
// Eigen-analysis
[M,d] = sorteig(G);

//% ---------------------------------------------------------------------
// Estimation of loading matrix L: normalized eigenvectors

// Normalizing matrix: sqrt of eigenvalues
AUX = ones(k,1) .*. sqrt(mtlb_e(d,mtlb_imp(1,r)))';
L = AUX .*M(:,mtlb_imp(1,r));

// VCV matrix of specific factors
Phi = diag(diag(mtlb_s(G,L*L')));

// Communalities
comm = diag(mtlb_s(G,Phi)) ./mtlb_diag(G);

// ---------------------------------------------------------------------
// Scoring
// ---------------------------------------------------------------------
if mtlb_logic(k,"==",r) then //PCA
 iPhi = mtlb_eye(r);
else //Factor model
 iPhi = inv(Phi);
end;

A = (L'*iPhi)*L;
B = L'*iPhi;

// ---------------------------------------------------------------------
// Bartlett''s GLS scores
Scores = A\B;
F = (Scores*mtlb_t(Zs))';

// ---------------------------------------------------------------------
// Thompson''s Bayesian scores
Scoresb = mtlb_a(mtlb_eye(r),A)\B;
Fb = (Scoresb*mtlb_t(Zs))';

// ---------------------------------------------------------------------
// Idyosincratic factors (or residuals)
U = mtlb_s(Zs,(L*F')');
Ub = mtlb_s(Zs,(L*Fb')');

//% ---------------------------------------------------------------------
// Loading the structure
// ---------------------------------------------------------------------
// Basic parameters
res.meth = "Principal Component";
res.n = n;
res.k = k;
res.r = r;
res.type = %type;
// Eigenvalues
res.d = d;
// Mean vector
res.mu = mu;
// Std. Dev. vector
res.sZ = sZ;
// Loading matrix
res.L = L;
// VCV of idyosincratic factors
res.Phi = Phi;
// Communalities
res.comm = comm;
// Scores
res.scores = Scores';
res.scoresb = Scoresb';
// Common factors
res.F = F;
res.Fb = Fb;
// Idiosyncratic factors (or residuals)
res.U = U;
res.Ub = Ub;
// Data, to be used by fa_prt()
res.Z = Z;
endfunction
