function m=nanvar(X,dim)

// PURPOSE: calculate the variance over non %nan values
// ------------------------------------------------------------
// INPUT:
// * X = a (n x k) real matrix
// * dim = the orientation over which the variance is
//   calculated
// ------------------------------------------------------------
// OUTPUT:
// m = a scalar or vector collecting the varaince over non %nan
//     values
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html
    
[nr,nc]=size(X)
[nargout,nargin]=argn(0)
if min(nr,nc) == 1 | nargin == 1 then
   m=variance(X(~isnan(X)))

elseif dim == 'r' | dim == 1 then
   m=zeros(1,nc)*%nan
   for i=1:nc
      Xi=X(:,i)
      m(i)=variance(Xi(~isnan(Xi)))
   end

elseif dim == 'c' | dim == 2 then
   m=zeros(nr,1)*%nan
   for i=1:nr
      Xi=X(i,:)
      m(i)=variance(Xi(~isnan(Xi)))
   end

elseif dim == '*' | dim == 'all' then
   m=variance(X(~isnan(X)))

else
   error(string(dim)+' for arg # 2 not implemented') 

end

endfunction
