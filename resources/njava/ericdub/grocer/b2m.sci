function tso=b2m(tsi,option)
    
// PURPOSE: expand a b-monthly series into a monthly one
// ------------------------------------------------------------
// INPUT:
// * tsi = an quarterly time series
// * option = an integer, between -1 and 12:
//   - -1 if each monthly value is equal to the quarterly one 
//    (default if the argument is not given)
//   - 0 if each monthly value is equal to the quarterly one
//     divided by 12
//   - n if the value of the n-th month is equal to the quarterly
//     one and the others are set to %nan
// ------------------------------------------------------------
// OUPTUT:
// * tso = a monthly time series
// ------------------------------------------------------------
// Copyright: Eric Dubois 2019-2025
// http://grocer.toolbox.free.fr/grocer.html

[nargout,nargin]=argn(0)
if nargin == 1 then
   option=-1 
end

f0=tsi('freq')
if f0 ~= 6 | f0 ~= [6 , 1] then
   error('series has not an annual frequency')
end

ser0=tsi('series')
dat0=tsi('dates')
tso=tsi
tso('freq')=12
a1=floor((dat0(1)-1)/6)
b1=dat0(1)-6*a1
a$=floor((dat0($)-1)/6)
b$=dat0($)-6*a$
tso('dates')=[a1*12+2*b1-1:a$*12+2*b$]'

select option
case -1 then
    tso('series')=ser0 .*. ones(2,1)

case 0 then
    tso('series')=ser0 .*. ones(2,1)/2

else
   n_bmonths=size(ser0,1)
   sers=%nan*zeros(2*n_bmonths,1)
   sers(option:2:option+2*n_bmonths-2)=ser0
   tso('series')=sers
end

endfunction
