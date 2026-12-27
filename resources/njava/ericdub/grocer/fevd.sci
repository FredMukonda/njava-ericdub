function res=fevd(rvar,hor,varargin)
// PURPOSE: forecast error variance decomposition of a VAR or of a
// structural VAR: how much of the error made on each variable, at
// each horizon, comes from each shock
// ------------------------------------------------------------
// INPUT:
// * rvar = the results of VAR or svar
// * hor = the last horizon (1 = one period ahead)
// * varargin = optional arguments: 'noprint' for no table,
//   'noplt' for no chart
// ------------------------------------------------------------
// OUTPUT:
// res = a results tlist with:
//   - res('meth') = 'fevd'
//   - res('share') = (N*hor x N) matrix; row i+N*(h-1), column j:
//     the share of shock j in the error on variable i at horizon h
//   - res('mse') = (N*hor x N) matrix, the same as variances
//   - res('namey') = the names of the variables
//   - res('T') = hor
//   - res('resvar') = rvar
// ------------------------------------------------------------
// NOTE: for a VAR the shocks are those of the Choleski
// decomposition, in the order of the variables
// ------------------------------------------------------------
// written for the NJava package ericdub, December 2026
N=rvar('neqs')
p=rvar('nlag')
if rvar('meth') == 'structural var' then
   P=rvar('contemporaneous impact matrix')
else
   P=chol(rvar('sigma'))'
end
[IRF,PHI]=irf0(rvar('beta'),hor-1,N,p,P)
mse=IRF.*IRF
for h=2:hor
   mse((h-1)*N+1:h*N,:)=mse((h-1)*N+1:h*N,:)+mse((h-2)*N+1:(h-1)*N,:)
end
share=mse ./ (sum(mse,'c') .*. ones(1,N))
res=tlist(['results';'meth';'share';'mse';'namey';'T';'resvar'],'fevd',share,mse,rvar('namey'),hor,rvar)
prt=%t
plt=%t
for i=1:length(varargin)
   if varargin(i) == 'noprint' then
      prt=%f
   elseif varargin(i) == 'noplt' then
      plt=%f
   end
end
if prt then
   prtfevd(res)
end
if plt then
   pltfevd(res)
end
endfunction
// Written for EricDub, NJava project, December 2026
