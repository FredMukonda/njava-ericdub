function [S] = FIS(Y,Z,R,T,Q,S)

// PURPOSE:
// Fixed intervall smoother (see Harvey, 1989, p. 154)
// FIS returns the smoothed state vector AmT and its covar matrix PmT             
// Use this in conjnuction with function SKF
// ------------------------------------------------------------
// INPUT  
// * Y = a (nobs x n) real matrix, the data
// * Z = a (k x k) real matrix, the observation matrix
// * R = a (k x k) real matrix, the variance of esp_t  
// * T = a (nbfac x nbfac) real matrix, the state transition
//       matrix
// * Q = a (nbfac x nbfac) real matrix, the variance of u_t
// * S = a tlist, the ouptut of the Kalman filter SKF  
// ------------------------------------------------------------
// OUTPUT:
// * S = the input results tlist added with the new fields:
//      - S('AmT') = a (nobs x k) matrix, the estimate of the
//                   smoothed factor a_t|T 
//      - S('PmT') = a (nobs x k x k) matrix, the estimate of 
//                   variance of the smoothed factor
//                   P_t|T = Cov(a_t|T)               
//      - S('PmT_1') = a (nobs x k x k) matrix, the covariance 
//                    of the smoothed factor and its lag 1, 
//                    Cov(a_t,a_t-1|T)

[m,nobs] = size(S.Am);

// the loop over dates runs in Java (njava.ericdub.sci.Kalman)
[S_AmT,S_PmT,S_PmT_1]=kalman_backward(T,S.KZ,S.Am,S.Pm,S.AmU,S.PmU)

S(1)($+1:$+3)=['AmT';'PmT';'PmT_1']
S('AmT')=S_AmT
S('PmT')=S_PmT
S('PmT_1')=S_PmT_1

endfunction
// Modified for EricDub, NJava project, December 2026: the loop over dates runs in Java
