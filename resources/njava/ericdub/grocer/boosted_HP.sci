function [hpy,res]=boosted_HP(namex,lambda,test_type,max_iter,sig_p)
    
// PURPOSE: perform the boosted Hodrick Prescott filter
// proposed by Peter C.B. Phillips and Zhentao Shi
// ------------------------------------------------------------
// INPUT:
// * namex = either
//   . a time series, or
//   . a real (n x 1) vector, or
//   . a string equal to the name of a time series or a (n x 1)
//     real vector between quotes
// * lambda = the smoothing parameter
// * test_type = the methodology used to make the series
//    stationary ('adf' or 'bic') 
// * max_iter = Maximum number of iterations
// * sig_p =  the p-level of the adf test (0.01, 0.05 or 0.1)
// ------------------------------------------------------------
// OUTPUT:
// * hpy= the smoothed filtered series of the same type than y
// (if y is not a string) or evstr(y) (if y is a string)
// * res = a results tlist with:
//   - res('meth') = 'boosted HP'
//   - res('y') = the values of the input series
//   - res('name y') = the name of the input series
//   - res('crit') = the criterion used to end the iterations
//     ('adf' of 'bic')
//   - res('filtered y') = a vector, the values of the estimated
//     trend
//   - res('p level') = the p-value used to test the stationarity
//     of the data ('adf' case) 
//   - res('adf t-stat') = the vector of successive t-stat of
//     the adf ('adf' case) 
//   - res('adf crit') = the critical value of the adf t-stat at
//     the entered p-value ('adf' case)
//   - res('bic values') = the vector of successive bic
//     criterion values
// ------------------------------------------------------------
// REFERENCE:
// Peter C.B. Phillips and Zhentao Shi (2019), Boosting the
// Hodrick Prescott filter, Cowles Foundation Discussion Paper 
// n° 2192.
// ------------------------------------------------------------
// Copyright Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
// adapted from an R program by Zhentao Shi
// Copyright (c) 2018 Zhentao Shi
// Chinese University of Hong Kong


// explode namey into the corresponding variable, its name, if
// it's a ts and if necessary the admissible bounds
[x,namex,prests,boundsvarb]=explone(namex)
 
if prests & exists('grocer_boundsvar') then
   if size(grocer_boundsvar,1) > 2 then
      error('bounds are discontinous in boosted hp')
   end
end
 
n=size(x,1)
I_n=eye(n,n)
D0=[zeros(1,n) ;[eye(n-1,n-1) , zeros(n-1,1)]]
D1=(I_n-D0)*(I_n-D0);
D= D1(3:n,:)'
S=I_n/(I_n + lambda * D *D')
mS=I_n-S;
r=1
stationary = %f
x_f=zeros(n,max_iter)

select test_type

case 'adf'
   x_c=x
   adf_tstat=zeros(max_iter,1)
   adf_crit=zeros(max_iter,1)
   lag_adf=floor((n-1)^(1/3))
   while r <= max_iter & ~stationary 
      x_c=mS*x_c
      x_f(:, r) = x - x_c
      r_adf=adf1(x_c,1,lag_adf)
      adf_stat(r)=r_adf('tstat')(1)
      adf_crit=r_adf(string(100*sig_p)+'% level')
      stationary=adf_stat(r) < adf_crit
      r=r+1
   end
   x_f=x_f(:,1:r-1)
   res=tlist(['results';'meth';'y';'name y';'crit';'filtered y';'p level';'adf t-stat';'adf crit'], 'boosted HP',x,namex,test_type,x_f,sig_p,adf_tstat(1:r-1),adf_crit)
   
case 'bic'
   mS_0=mS
   c_hp=mS*x
   x_c=c_hp
   x_f(:,1)=x-x_c
   bic=zeros(max_iter,1)
   var_hp=variance(c_hp)
   bic(1)=1+log( n )/ (n - sum(diag (S) ) ) * (n-sum( diag( mS )) )
   while r <= max_iter & ~stationary 
      r=r+1
      mS=mS_0*mS
      x_c=mS*x
      x_f(:, r) = x - x_c
      bic(r)= variance (x_c) / var_hp +  log( n )/ (n - sum(diag (S) ) ) * (n-sum( diag( mS ) ))
      stationary=(bic(r-1) < bic(r))
   end
   x_f=x_f(:,1:r-1)
   res=tlist(['results';'meth';'y';'name y';'crit';'filtered y';'bic values'], 'boosted HP',x,namex,test_type,x_f,bic(1:r-1))
   
      
end
if prests then
   hpy=reshape(x_f(:,$),boundsvarb(1))
else
   hpy=x_f(:,$)
end


endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
