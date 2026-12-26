function [Phi] = heywood(Phi,delta)

// PURPOSE: Correction for Heywood cases
// ------------------------------------------------------------------------
// INPUT: 
// * Phi= a (k x k) uncorrected VCV matrix
// * delta: a scalar, a threshold
// ------------------------------------------------------------------------
// OUTPUT: 
// Phi=   a (k x k) corrected VCV matrix
// ------------------------------------------------------------------------
// NOTE: Knez et al. (1994), p. 1867 """"One difficulty with this technique is
// that the ML function may not have a true maximum in the region when all
// the Phi(i,i) are positive. To deal with this problem, our program sets
// Phi(i,i)>=delta for all i.Thus, we are searching over a restricted
// region.
// ------------------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
// Translated and adapted from a Matlab program by
// Enrique M. Quilis,
// Version 2.0 [May 2019]

phi = diag(Phi);
phi = max(phi,delta);
Phi2 = diag(phi);

endfunction
