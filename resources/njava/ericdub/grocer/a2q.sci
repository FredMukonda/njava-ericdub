function tso=a2q(tsi,option)
    
// PURPOSE: expand an annual series into a quarterly one
// ------------------------------------------------------------
// INPUT:
// * tsi = an annual time series
// * option = an integer, between -1 and 4:
//   - -1 if each quarterly value is equal to the annual one 
//    (default if the argument is not given)
//   - 0 if each quarterly value is equal to the annual one
//     divided by 12
//   - n if the value of the n-th quarter is equal to the annual
//     one and the others are set to %nan
// ------------------------------------------------------------
// OUPTUT:
// * tso = a quarterly time series
// ------------------------------------------------------------
// Copyright: Eric Dubois 2019-2025
// http://grocer.toolbox.free.fr/grocer.html
 
[nargout,nargin]=argn(0)
if nargin == 1 then
   option=-1 
end

f0=tsi('freq')
if f0 ~= 1 || f0~= [1 , 1] then
   error('series has not an annual frequency')
end

ser0=tsi('series')
dat0=tsi('dates')
tso=tsi
tso('freq')=4
tso('dates')=[dat0(1)*4+1:dat0($)*4+4]'

select option
case -1 then
    tso('series')=ser0 .*. ones(4,1)

case 0 then
    tso('series')=ser0 .*. ones(4,1)/4

else
   nyears=size(ser0,1)
   sers=%nan*zeros(4*nyears,1)
   sers(option:4:option+nyears*4-4)=ser0
   tso('series')=sers
end
 

endfunction
