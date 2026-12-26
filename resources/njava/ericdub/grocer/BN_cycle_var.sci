function sig2_c = BN_cycle_var(y,p,AR_parameters)
// Benjamin Wong and James Morley
// Updated 27 February 2024
// Calculates BN cycle variance
//
//// INPUTS
//
//y                        Time series to implement BN Filter in first differences
//p                        lags
//AR_parameters            restricted AR parameters
//
//
//// OUTPUT
//BN_cycle_var                 The variance of the BN cycle


[junk1,sig2_ols_c,junk2,junk3,junk4] = olsar0(y,p,1);

Companion = [AR_parameters'; eye(p-1,p-1) zeros(p-1,1)];

//Calculate SE of BN cycle -- see online appendix of KMW2018

S = zeros(1, size(Companion, 1));
S(1,1) = 1;

Q = zeros(size(Companion, 1),size(Companion, 1));
Q(1,1) = sig2_ols_c;

// Vectorization of covariance matrix for stationary components
vecQ = Q(:);
vecSigma_X = inv(eye(size(Q, 1)^2,size(Q,1)^2) - Companion .*. Companion)*vecQ; 
// Covariance matrix
Sigma_X = matrix(vecSigma_X, size(Q, 1), size(Q, 1));

inv_eye_compa=inv(eye(size(Companion, 1),size(Companion, 1))-Companion)
sig2_c =  S*Companion*inv_eye_compa*Sigma_X*inv_eye_compa'*Companion'*S';   

endfunction
