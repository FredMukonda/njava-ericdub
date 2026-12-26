function [month, day]=easter_date(year)

// PURPOSE: gives the Esater date for any year after 1583
// ------------------------------------------------------------
// INPUT:
// * year = an integer, the year where the Easter date should
//   be provided
// ------------------------------------------------------------
// OUTPUT:
// * month = an integrer, the Easter month for the considered
//   year
// * day = an integrer, the Easter day  in the month for the
//   considered year
// ------------------------------------------------------------
// Copyright Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html

if year < 1583 then
   error('date_easter applies only to the Gregorian calendar (year >= 1583')
end
n=modulo(year,19)
c=floor(year/100)
u=modulo(year,100)
s=floor(c/4)
t=modulo(c,4)
p=floor((c+8)/25)
q=floor((c-p+1)/3)
e=modulo(19*n + c - s - q + 15,30)
b=floor(u/4)
d=modulo(u,4)
L=modulo(2*t + 2*b - e - d + 32,7)
h=floor((n + 11*e + 22*L)/451)

month=floor((e + L - 7*h +114)/31)
day=modulo(e + L - 7*h +114,31)+1

endfunction
