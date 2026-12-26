function [ts]=var_t(varargin)

// PURPOSE: at each date, variance of the values of n time series
// ------------------------------------------------------------
// INPUT:
// * varargin = n time series
// ------------------------------------------------------------
// OUTPUT:
// * ts = the time series whose values are, for each date the
// variance at this date of the values of the n time series
// ------------------------------------------------------------
// Copyright: Eric Dubois 2002-2009
// http://grocer.toolbox.free.fr/grocer.html

n=length(varargin)
first=-%inf
last=%inf
for i=1:n
   d=datets(varargin(i))
   first=max(first,d(1))
   last=min(last,d($))
end
m=zeros(last-first+1,n)
for i=1:n
   d=datets(varargin(i))
   s=series(varargin(i))
   m(:,i)=s(first-d(1)+1:last-d(1)+1)
end
dev=m-mean(m,'c')*ones(1,n)
ts=reshape(sum(dev.^2,'c')/(n-1),num2date(first,freqts(varargin(1))))

endfunction
// Modified for EricDub, NJava project, December 2026: the common sample is computed first
