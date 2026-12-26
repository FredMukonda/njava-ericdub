function S=SKF(Y,Z,R,T,Q,A_0,P_0)

// Kalman filter for stationary systems with time-varying system matrices
// and missing data. The model is:
//        y_t   = Z * a_t + eps_t, Variance(eps_t)=R
//        a_t+1 = T * a_t + u_t, Variance(u_t)=Q      
// ------------------------------------------------------------
// INPUT  
// * Y = a (nobs x n) real matrix, the data
// * Z = a (k x k) real matrix, the observation matrix
// * R = a (k x k) real matrix, the variance of esp_t  
// * T = a (nbfac x nbfac) real matrix, the state transition
//       matrix
// * Q = a (nbfac x nbfac) real matrix, the variance of u_t  
// * A_0 = a (nbfac x 1) real vector, the intial value of the
//   factors  
// * P_0 = a (nbfac x nbfac) real matrix, the intial value of the
//   factors variance 
// ------------------------------------------------------------
// OUTPUT:
// S = a (results) tlist with:
//  - S('Am') = a (nobs x nfac) matrrix,  the predicted state
//           vector  A_t|t-1 
//  - S('Amu') = a (nobs+1 x nfac) matrix, the filtered  state
//           vector  A_t|t 
//  - S('Pm') = a (nobs x nfac x nfac) matrix, the predicted
//            covariance of A_t|t-1  
//  - S('Pmu') = a (nobs+1 x nfac x nfac) matrix, the filtered
//            covariance of A_t|t
//  - S('loglik') = a scalar, the value of likelihood function
// ------------------------------------------------------------
// Copyright: Eric Dubois 2024
// http://grocer.toolbox.free.fr/grocer.html
// ------------------------------------------------------------

// Output structure & dimensions
[n,m] = size(Z);
nobs = size(Y,2);

// the loop over dates runs in Java (njava.ericdub.sci.Kalman)
[S_Am,S_Pm,S_AmU,S_PmU,S_loglik,S_KZ]=kalman_forward(Y,Z,R,T,Q,A_0,P_0)

S=tlist(['results';'Am';'Pm';'AmU';'PmU';'loglik';'KZ'],...
S_Am,S_Pm,S_AmU,S_PmU,S_loglik,S_KZ)

endfunction
// Modified for EricDub, NJava project, December 2026: the loop over dates runs in Java
