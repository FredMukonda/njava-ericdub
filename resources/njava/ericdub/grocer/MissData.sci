function [y,C,R,L] = MissData(y,C,R)

// PURPOSE: eliminate the rows in y & matrices C and R that  
// correspond to missing data (%nan) in y                                                                                  
// ------------------------------------------------------------
// INPUT:
// * y = (n x 1 ) vector of observations at time t 
// * C = (n x n) matrix 
// * R = (n x n) matrix 
// ------------------------------------------------------------
// OUTPUT:
// * y = (k x 1) vector of non NA values
// * C = (k x n) matrix 
// * R = (k x k) matrix 
// * L = (n x k) matrix 
// ------------------------------------------------------------
// Copyright Eric Dubois 2025
// http://grocer.toolbox.free.fr/grocer.html

ix = (~isnan(y));

e=eye(size(y,1),size(y,1))
L = e(:,ix);
y = y(ix);
C = C(ix,:);
R = R(ix,ix);

endfunction
