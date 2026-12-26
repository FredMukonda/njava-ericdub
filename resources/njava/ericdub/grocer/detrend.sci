function r=detrend(y,p)
// PURPOSE: removes a polynomial trend of order p from the columns of y
// (called by an example of Grocer, but absent from it)
// * y = a (n x k) matrix
// * p = the order of the trend (-1: y is returned as it is)
if p < 0 then
   r=y
else
   n=size(y,1)
   t=[1:n]'/n
   x=ones(n,1)
   for i=1:p
      x=[x t.^i]
   end
   r=y-x*(x\y)
end
endfunction
// Written for EricDub, NJava project, December 2026
