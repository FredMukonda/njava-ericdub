function prtfevd(res,lags)
// PURPOSE: prints a forecast error variance decomposition
// ------------------------------------------------------------
// INPUT:
// * res = the results of fevd
// * lags = the horizons to print (optional; default: all up to
//   12, then one in four)
// ------------------------------------------------------------
// written for the NJava package ericdub, December 2026
[nargout,nargin]=argn(0)
H=res('T')
if nargin < 2 then
   lags=[1:min(H,12) , 16:4:H]
end
namey=res('namey')
namey=namey(:)
N=size(namey,1)
share=res('share')
mse=res('mse')
printsep(%io(2))
write(%io(2),'Forecast error variance decomposition (in %)','(a)')
write(%io(2),'********************************************','(a)')
for i=1:N
   write(%io(2),' ','(a)')
   write(%io(2),'variable '+namey(i),'(a)')
   ind=i+N*(lags-1)
   tab=[['horizon' , 'std error' , 'shock '+namey'] ; [string(lags') , string(sqrt(sum(mse(ind,:),'c'))) , string(round(1000*share(ind,:))/10)]]
   printmat(tab,%io(2))
end
endfunction
// Written for EricDub, NJava project, December 2026
