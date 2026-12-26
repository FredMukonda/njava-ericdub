function [M,d] = sorteig(G)

// PURPOSE: Sorting eigenvalues (and eigenvectors)
// ------------------------------------------------------------
// INPUT:
// * G = a (k x k) matrix
// -----------------------------------------
// OUTPUT: 
// * M = a (k x k) matrix of ordered eigenvectors (columnwise)
//         d: kx1 ordered eigenvalues
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
// Translated and adapted from a Matlab program by
// Enrique M. Quilis, Copyright (c) 2016,

[V,D] = spec(G);

// Dimension
k = size(G,1);

dD=diag(D);
[d,index]=gsort(dD)
d=dD(index)
M = V(:,index);

endfunction
