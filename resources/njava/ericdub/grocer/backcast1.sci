function [augmented_y] = backcast(y,p,delta)

// Initialisation des variables de sortie (non trouvée dans les variables d'entrée)
augmented_y = [];

// Benjamin Wong and James Morley
// Updated 24 January 2022
// Calculates forecasts p periods out of sample and p+2 backcast
// observations based on reversibility 
// 
//% INPUTS
// 
//y                        Time series to implement BN Filter in first differences
//p                        lags
//delta                    Signal to noise ratio
// 
// 
//% OUTPUTS
//augmented_y                 Data with backcast observations based on
//reverisble process

// ! L.18: mtlb(V_post) peut être remplacé par V_post() ou V_post que V_post soit un M-file ou non.
// ! L.18: mtlb(V_post) peut être remplacé par V_post() ou V_post que V_post soit un M-file ou non.
// ! L.18: mtlb(A_prior) peut être remplacé par A_prior() ou A_prior que A_prior soit un M-file ou non.
// ! L.18: mtlb(sig2_ols) peut être remplacé par sig2_ols() ou sig2_ols que sig2_ols soit un M-file ou non.
// ! L.18: mtlb(X) peut être remplacé par X() ou X que X soit un M-file ou non.
// ! L.18: mtlb(Y) peut être remplacé par Y() ou Y que Y soit un M-file ou non.
A_post = mtlb_double(mtlb(V_post)) * mtlb_a(mtlb_l(mtlb(V_post),mtlb_eye(mtlb_s(mtlb_double(p),1))) * mtlb_double(mtlb(A_prior)),(1/mtlb(sig2_ols) .*. mtlb_double(mtlb(X)))' * mtlb_double(mtlb(Y)));
endfunction
