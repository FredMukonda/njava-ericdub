function prt_vardecomp(res,lags,out)
// PURPOSE: prints the variance decomposition of a structural VAR
// (called by svar_vardecomp of Grocer, but absent from it)
// ------------------------------------------------------------
// INPUT:
// * res = the results of svar_vardecomp
// * lags = the horizons to print (1 = one period ahead)
// * out = the file where the results are printed
// ------------------------------------------------------------
// written for the NJava package ericdub, December 2026
namey=res('resvar')('namey')
namey=namey(:)
shocks=res('shocks name')
N=size(namey,1)
lags=lags(:)'
mse=res('MSPE')
write(out,'Variance decomposition of the structural VAR (in %)','(a)')
write(out,'***************************************************','(a)')
for i=1:N
   write(out,' ','(a)')
   write(out,'variable '+namey(i),'(a)')
   v=mse(i+N*(lags-1),:)
   tot=sum(v,'c')
   tab=[['horizon' , 'std error' , matrix(shocks,1,-1)] ; [string(lags') , string(sqrt(tot)) , string(round(1000*v ./ (tot .*. ones(1,N)))/10)]]
   printmat(tab,out)
end
endfunction
// Written for EricDub, NJava project, December 2026
