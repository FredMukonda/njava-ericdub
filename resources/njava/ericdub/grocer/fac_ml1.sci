function [res] = fac_ml1(Z,r,max_iter,delta,Lr)

// PURPOSE: Static factor model. Estimation: Maximum
// Likelihood (ML)
//---------------------------------------------------------
// INPUT: 
// * Z = (T x k) time series matrix, columnwise
// * r = a scalar, the number of common factors (r<k)
// * max_iter = a scalar, the maximum number of iterations
// * delta = a scalar, the tolerence to control for Heywood
//   cases
// * Lr= a (k x r) exclusion matrix (OPTIONAL; Default: 
//   Lr=ones(k,r))
//---------------------------------------------------------
// OUTPUT: res=  a results tlist with 
// * res('meth') = 'Maximum Likelihood Factor Analysis',
// * res('x') = (nobs x nvar) matrix of variables
// * res('nobs') = # of observations 
// * res('nvar') = # of variables
// * res('nfactors') = # of estimated factors
// * res('maxiter') = maximum # of iterations for the 
//   maximisation of the log-likelihood
// * res('tolerance') = tolerance (for Heywood cases)
// * res('convcrit') = convergence criterion
// * res('x means') = (nvar x 1) vector, collecting the means of the
//   variables
// * res('x stdev') = a (nvar x 1) vector, collecting the standard
//   deviations of the variables
// * res('loadings') = a (nvar x nfactors) matrix of loadings
// * res('eigenvalues') = a(nvar x 1) vector of eigen values 
// * res('communalities') = a (nvar x 1) vector, collecting the
//   part of each variable explained by the estimated factors
// * res('sigma') = a (nvar x nvar) matrix, the variance-
//   covariance matrix of residuals
// * res('llike') = a vector, the estimated likelihood at each
//   iteartion until convergence
// * res('scores') = a (nvar x nfactors) matrix of scores
// * res('bayesian scores') = a (nvar x nfactors) matrix of bayesian 
//   scores
// * res('factors') = a (nvar x nfactors) matrix of estimated factors
// * res('bayesian factors') = a (nvar x nfactors) matrix of bayesian
//   estimated factors
// * res('resid') = a (nobs x nvar) matrix of residuals
// * res('bayesian resid') = a (nobs x nvar) matrix of residuals
// * res('Lr') = a (nvar x nfactors) matrix, with 0 on the cells 
//   that exclude a factor from the explanation of a variable
// * res('aic') = a scalar, the AIC Information criterion
// * res('bic') = a scalar, the BIC Information criterion
// * res('fi') = i-th selected factor  
//---------------------------------------------------------
// REFERENCE:  Knez, J., Litterman, R.B. y Scheinkman, J. (1994)
// """"Explorations into factors explaining money market returns"""",
// Journal of Finance, vol. 49, n. 5, p. 1861-1882.
//---------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique M. Quilis
	
[nargout,nargin]=argn(0)
// Housekeeping
threshold_lik = 0.0001;

//% ---------------------------------------------------------------------
// Data dimension & checking
[n,k] = size(Z);

// Check
if r >= k then
   error("*** NUMBER OF COMMON FACTORS GREATER OR EQUAL THAN NUMBER OF VARIABLES ***");
end;


//% ---------------------------------------------------------------------
// Association matrix: MLE operates only with the VCV matrix of Z (type=0)
mu = mean0(Z,'r');
sZ =stdev(Z,'r');
Zs = Z- (mu .*. ones(n,1))
G = cov(Z);

//% ====================================================================
// JORESKOG ALGORITHM
// Final output: loading matrix = L, VCV of specific factors = Phi,
// log-likelihood across iterations = loglik(h)

//------------------------------------------------------------
// Initialization: Phi
Phi = eye(k,k)*0.1;

// Initial allocation
loglik = zeros(max_iter,1);
h = 2;
converged = 0;

//% Loop
while (h < max_iter) & (converged == 0)
   // ----------------------------------
   // Compute L
   H = ((Phi^(-0.5))*G)*(Phi^(-0.5));
   // Eigen-analysis of H
   [M0,d0] = sorteig(H);
   M = M0(:,1:r);
   d = real(d0(1:r))
   // Loading matrix
   L=Phi^0.5 * M * (diag(d) - eye(r,r))^0.5

   if ~and(and(Lr,'r')) then // Exclusion restrictions are imposed
     L = Lr .*L;
   end;
   // Contribution of factors to the total VCV matrix
   LL = real(L*L');
   // ----------------------------------
   // VCV matrix of specific factors
   Phi = diag(diag(G-LL))

   // Control for Heywood cases
   Phi = heywood(Phi,delta);
   // Estimated VCV matrix
   Sigma = LL+Phi;
   // ----------------------------------
   // Convergence
   loglik(h) = real((-n/2) * (log(det(Sigma)) + trace(G / Sigma)));

   converged = convergence_test(loglik(h),loglik(h-1),threshold_lik);
   // ----------------------------------
   // Increase iteration counter
   h = h+1;
end;

// Pruning log-likelihood vector
loglik =loglik(2:h-1)


// Communalities
comm = diag(G-Phi) ./diag(G);

// ---------------------------------------------------------------------
// Scoring
// ---------------------------------------------------------------------
// A = L'' inv(Phi) L;  B = L'' inv(Phi);
A = (L'/Phi)*L;
B = L'/Phi;

// ---------------------------------------------------------------------
// Bartlett''s GLS scores
Scores = A\B;
F = (Scores*Zs')';

// ---------------------------------------------------------------------
// Thompson''s Bayesian scores
Scoresb = (eye(r,r)+A)\B;
Fb = (Scoresb*Zs')';

// ---------------------------------------------------------------------
// Idyosincratic factors (or residuals)
U = Zs-(L*F')';
Ub =Zs-(L*Fb')';

// ---------------------------------------------------------------------
// AIC, BIC
npar = k*(r+1);
aux = -(2/n)*loglik($);
aic = aux+(2/n)*npar;
bic = aux+(log(n)/n)*npar;
// Eigenvalues
[M,res_d] = sorteig(G);

//% ---------------------------------------------------------------------
// Loading the structure
// ---------------------------------------------------------------------
// Basic parameters
res=tlist(['results';'meth';'x';'nobs';'nvar';'nfactors';'max # of iterations'; '# of iterationns';'tolerance';'threhshold';'eigenvalues';'x means';'x stdev'; 'loadings';'commonalities';'sigma';'llike';'scores'; 'bayesian scores';'factors';'bayesian factors';'resid';'bayesian resid'; 'Lr';'aic';'bic'], 'Maximum Likelihood Factor Analysis',Z,n,k,r,max_iter,h-1,delta,...
threshold_lik,res_d,mu,sZ,L,comm,Phi,loglik,Scores',Scoresb',F,Fb,U,Ub,...
Lr, aic, bic)
for i=1:r
   res(1)($+1)='f'+string(i)
   res($+1)=F(:,i)
end

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
