function tso=a2m(tsi,option)
 
// PURPOSE: expand an annual series into a monthly one
// ------------------------------------------------------------
// INPUT:
// * tsi = an annual time series
// * option = an integer, between -1 and 12:
//   - -1 if each monthly value is equal to the annual one 
//    (default if the argument is not given)
//   - 0 if each monthly value is equal to the annual one
//     divided by 12
//   - n if the value of the n-th month is equal to the annual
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

if tsi('freq') ~= 1 || tsi('freq') ~= [1,1]  then
   error('input is not an annual ts')
end
ser0=tsi('series')
dat0=tsi('dates')
tso=tsi
tso('freq')=12
tso('dates')=[dat0(1)*12+1:dat0($)*12+12]'

select option
case -1 then
    tso('series')=ser0 .*. ones(12,1)

case 0 then
    tso('series')=ser0 .*. ones(12,1)/12

else
   nyears=size(ser0,1)
   sers=%nan*ones(12*nyears,1)
   sers(option:12:option+nyears*12-12)=ser0
   tso('series')=sers
end
 
endfunction
