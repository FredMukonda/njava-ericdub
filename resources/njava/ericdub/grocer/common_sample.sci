function [res] = common_sample(Z)

// PURPOSE: Extracting common sample data from an unbalanced
// panel
// ------------------------------------------------------------
// INPUT: 
// * Z = a (nons x nvar) real matrix
// ------------------------------------------------------------
// OUTPUT: 
// res = a structure with:
// * res.I0 = a (n x k) matrix filled with 1(value missing)
//   and 0  (value not missing)
// * res.I1 = a (n x k) matrix filled with 0(value missing)
//   and 1  (value not missing)
// * res.Z0 = a (n x k) matrix, Z with missing values replaced
//   by 0
// * res.Zc = a (nc x kc) matrix, collecting raws and cols of Z
//   without missing values
// * res.ZL = a (n x kL), collecting cols of Z without missing
//   values
// * res.t_ini = a (1 x k) vector, collecting the first non
//   missing observation for each col of Z
// * res.t_end = a (1 x k) vector, collecting the last non 
//   missing observation for each col of Z
// * res.index_L = a (1 x kL) vector, collecting the index of Z 
//   column without missing observation 
// * res.index_noL = (1 x (k-kL)) vector, collecting the index 
//   of Z column with missing observation 
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique
// M. Quilis

// Dimension of input data
[n,k] = size(Z);

// ------------------------------------------------------------
// Indicator for missing (I0) and non-missing (I1) data

I0 = bool2s(isnan(Z))
I1 = bool2s(~isnan(Z))

// ------------------------------------------------------------
// Zero-filled panel
Z0 = Z;
Z0(I0 == 0) = 0;

// ------------------------------------------------------------
// Detecting individual limits

// Pre-allocation
t_ini = zeros(1,k);
t_end = zeros(1,k);

for j = 1:k
   ind=find(~isnan(Z(:,j)))
   t_ini(j) = ind(1);
   t_end(j) = ind($);
end;

// Determining limits of common sample
t_ini_c = max(t_ini);
t_end_c = min(t_end);

// ------------------------------------------------------------
// Transversal panel (extracting common sample)
Zc = Z(t_ini_c:t_end_c,:);

// ------------------------------------------------------------
// Logitudinal panel

index_L=find(t_ini == 1 & t_end == n) 
index_noL=find(t_ini > 1 | t_end < n) 

// Extraction
ZL = Z(:,index_L);

// % ------------------------------------------------------------
// % LOADING STRUCTURE
// % ------------------------------------------------------------

// Indicators
res=struct('I0',I0,'I1',I1,'Z0',Z0,'Zc',Zc,'ZL',ZL,'t_ini',t_ini, 't_end', t_end,'index_L',index_L,'index_noL',index_noL);

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
