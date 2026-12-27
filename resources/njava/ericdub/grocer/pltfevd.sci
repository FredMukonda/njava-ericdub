function pltfevd(res)
// PURPOSE: draws a forecast error variance decomposition: for
// each variable and each horizon, a bar cut into the shares of
// the shocks
// ------------------------------------------------------------
// INPUT:
// * res = the results of fevd
// ------------------------------------------------------------
// written for the NJava package ericdub, December 2026
namey=res('namey')
namey=namey(:)
N=size(namey,1)
H=res('T')
share=100*res('share')
col=[2 5 3 7 6 4 9 19 25 29]
col=col(pmodulo([0:N-1],10)+1)
nrow=min(N,3)
for i=1:N
   k=pmodulo(i-1,nrow)
   if k == 0 then
      scf()
   end
   xsetech([0 k/nrow 1 1/nrow])
   low=zeros(H,1)
   for j=1:N
      y=share(i+N*[0:H-1],j)
      xrects([[1:H]-0.4 ; (low+y)' ; 0.8*ones(1,H) ; y'],col(j)*ones(1,H))
      low=low+y
   end
   a=gca()
   a.data_bounds=[0.4,0;H+0.6,100]
   a.axes_visible='on'
   xtitle('variance of the forecast error of '+namey(i)+', % by shock')
   legends('shock '+namey,col,6)
   e=gce()
   e.children.thickness=8
end
endfunction
// Written for EricDub, NJava project, December 2026
