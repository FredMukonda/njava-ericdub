function cont=contrichution(xvol_lower,xvol_upper,xval_lower,xval_upper)
    
// PURPOSE: calculates the contribution to an aggregate of a
// variable, both expressed in volume at the chained prices of
// the previous year, using the formula deviced by the French
// quarterly national accountants
// ------------------------------------------------------------
// INPUT:
// * xvol_lower = a ts, the series in volume whose contribution
//   is to be calculated
// * xvol_upper = a ts, the aggregate in volume 
// * xval_lower = a ts, the values of the series whose
//   contribution is to be calualted
// * xval_upper = a ts, the values of the aggregate
// ------------------------------------------------------------
// OUTPUT:
// * cont = a ts, the contribution
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html

xvol_lower_series=xvol_lower('series')
xvol_upper_series=xvol_upper('series')

XAvol_lower=q2a(xvol_lower)
XAvol_upper=q2a(xvol_upper)
XAval_lower=q2a(xval_lower)
XAval_upper=q2a(xval_upper)
XAvol_lower_series=XAvol_lower('series')
XAvol_upper_series=XAvol_upper('series')
XAval_lower_series=XAval_lower('series')
XAval_upper_series=XAval_upper('series')

ratio_A=XAval_lower_series ./ XAvol_lower_series .* XAvol_upper_series ./ XAval_upper_series

dat_q_lower=xvol_lower('dates')
dat_q_upper=xvol_upper('dates')
dat_q_1=max(dat_q_lower(1),dat_q_upper(1))
q_start=modulo(dat_q_1-1,4)+1
if q_start == 1 then
   // series starts at the first quarter: normal case
   dat_start=dat_q_1+5
   dat_corr0=dat_q_1+8
else
   dat_start=dat_q_1+10-q_start
   dat_corr0=dat_q_1+13-q_start
end
dat_end=min(dat_q_lower($),dat_q_upper($))
nyears=size(ratio_A,1)-(modulo(dat_end,4)==0)
ratio_q=[ratio_A(1) .*. ones(3,1) ; ratio_A(2:nyears).*. ones(4,1)]

ncont=dat_end-dat_start+1

cont=ratio_q(1:ncont) .* (xvol_lower_series([dat_start:dat_end]-dat_q_lower(1)+1)-xvol_lower_series([dat_start:dat_end]-dat_q_lower(1)))...
     ./ xvol_upper_series(dat_start-dat_q_upper(1):$-1)
corr_q1=(xvol_lower_series(dat_corr0-dat_q_lower(1):4:dat_end-dat_q_lower(1)) ...
           ./ xvol_upper_series(dat_corr0-dat_q_upper(1):4:dat_end-dat_q_upper(1)) ...
           -XAvol_lower_series(2:nyears) ...
              ./XAvol_upper_series(2:nyears)) .* ...
        (ratio_A(2:nyears)-ratio_A(1:nyears-1)) 
cont(4*[1:nyears-1])=cont(4*[1:nyears-1])+corr_q1

cont=tlist(['ts';'freq';'dates';'series'],4,[dat_start:dat_end]',cont)

endfunction
