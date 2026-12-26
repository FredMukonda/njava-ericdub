function [res]=svar_vardecomp(rsvar,lags2prt,prt,nameshocks)
 
// PURPOSE: 
// ------------------------------------------------------------
// INPUT:
// * rsvar = a 'structural VAR' results tlist 
// * lags2prt  = the lags for which the lags of the variance
//   decomposition will be displayed
// * prt = 'noprint' if the user does not want to print the 
//   results (optional argument)
// * nameshocks = a string vector, collecting the names that
//   will be given to shcoks (optional argument; default = the
//   names of the variables in the VAR)
//-------------------------------------------------------------
// OUTPUT:
// res= a results tlist with
// - res('meth') = 'variance decomposition'
// - res('IRF') = the estimated imulse functions
// - res('PHI') = (N*p x T) matrix of coefficients
// - res('resvar') = the inpout structural VAR
// - res('MSPE') = the matrix collecting the variance
//   decomposition, with:
//   res('MSPE')(i+N*(k-1),j) = variance of varaible i
//   explained by shcock j at date k (N = 3 of endogenous
//   variables)
// - res('shocks name') = the string vector, collecting the 
//   names given to the shocks
//-------------------------------------------------------------
// Copyright Eric Dubois 2018
// http://dubois.ensae.net/grocer.html 

[nargout,nargin]=argn(0)
if nargin < 3 then
   prt='prt'
end
N = rsvar('neqs');

p = rsvar('nlag');
namey = rsvar('namey')
if nargin < 4 then
   nameshocks=namey+' shock'
end
sigma = rsvar('sigma')
bet = rsvar('beta')
P=inv(rsvar('A matrix'))*rsvar('B matrix')

PHI = ones(N,N*p)
for i=1:p
   PHI(:,(i-1)*N+[1:N]) = bet([1+(p-i)*N:(p-i+1)*N],:)'
end

convg=%f
S=max([lags2prt ; 100])
IRF = [zeros(N*(p-1),N);P]
MSPE=P.*P

start=1
while ~convg  
   IRF = [IRF ;zeros(N*S,N)]
   MSPE = [MSPE ;zeros(N*S,N)]
   for s = start:start-1+S
      thetas=PHI*IRF((s-1)*N+1:N*(s+p-1),:) ;
      IRF((s+p-1)*N+1:N*(s+p),:) = thetas
      MSPE(s*N+1:N*(s+1),:)=MSPE((s-1)*N+1:N*s,:)+thetas.*thetas
   end
   if and(MSPE((start-1+S)*N+1:N*(start+S),:) == MSPE((start-2+S)*N+1:N*(start-1+S),:)) then
      convg=%t
   end
   start=start+S
   S=100
end
   
IRF=IRF(N*(p-1)+1:$,:)
res=tlist(['results';'meth';'IRF';'PHI';'resvar';'MSPE';'shocks name'], 'variance decomposition',IRF,PHI,rsvar,MSPE,nameshocks)

if prt ~='noprint' then
   prt_vardecomp(res,lags2prt,%io(2))
end 
    
endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
