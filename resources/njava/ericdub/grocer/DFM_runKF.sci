function [xsmooth,Vsmooth,VVsmooth,loglik] = DFM_runKF(y,A,C,Q,R,x_0,Sig_0)

// PURPOSE: run the Kalman filter for the DFM
// y_t   = Z * a_t + eps_t, var(eps_t) = R
// a_t+1 = T * a_t + u_t, var(u_t)= Q   
// ------------------------------------------------------------
// INPUT  
// * Y = a (nobs x n) real matrix, the data
// * Z = a (k x k) real matrix, the observation matrix
// * R = a (k x k) real matrix, the variance of esp_t  
// * T = a (nbfac x nbfac) real matrix, the state transition
//       matrix
// * Q = a (nbfac x nbfac) real matrix, the variance of u_t
// * S = a tlist, the ouptut of the Kalman filter SKF  
// OUTPUT:
// ------------------------------------------------------------
// OUTPUT:
// * xsmooth = the smoothed state vector A(t|T)
// * Vsmooth = the smoothed state matrix V(t|T)
// * Vsmooth = the covariance of the smoothed factor and its 
//             lag 1, that is Cov(a_t,a_t-1|T)
// * loglik = th estimated log-likelihood
// ------------------------------------------------------------
// Copyright Eric Dubois 2025
// http://grocer.toolbox.free.fr/grocer.html
// Translated and addapted form a the matlab code Code from
// Bańbura, M., and Rünstler, G. (2011). “A look into the factor 
// model black box: Publication lags and the role of hard and
// soft data in forecasting GDP”, International Journal of
// Forecasting, 27(2) 333–346
// 

S = SKF(y,C,R,A,Q,x_0,Sig_0);
S = FIS(y,C,R,A,Q,S);
xsmooth =S.AmT;
Vsmooth = S.PmT;
VVsmooth = S.PmT_1;
loglik =real(S.loglik);

endfunction
