function tso=q2m(tsi,option)
    
// PURPOSE: expand a quarterly series into a monthly one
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
if f0 ~= 1 | f0~= [4 , 1] then
   error('series has not an annual frequency')
end

ser0=tsi('series')
dat0=tsi('dates')
tso=tsi
tso('freq')=12
a1=floor((dat0(1)-1)/4)
q1=dat0(1)-4*a1
a$=floor((dat0($)-1)/4)
q$=dat0($)-4*a$
tso('dates')=[a1*12+3*q1-2:a$*12+3*q$]'

select option
case -1 then
    tso('series')=ser0 .*. ones(3,1)

case 0 then
    tso('series')=ser0 .*. ones(3,1)/3

else
   nquarters=size(ser0,1)
   sers=%nan*zeros(3* nquarters,1)
   sers(option:3:option+3* nquarters-3)=ser0
   tso('series')=sers
end

endfunction
