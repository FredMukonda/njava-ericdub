function prt_svar(res,out)

// PURPOSE: prints the results of a svar regression on the file
// out
// ------------------------------------------------------------
// INPUT:
// * res = the results typed list of a univariate regression
// * out = the symobolic name of the file where the
//              results are printed (default: %io(2))
// ------------------------------------------------------------
// OUPTUT:
// nothing: all results are printed on the specified file
// ------------------------------------------------------------
// NOTES:
// used by the following function:
// varf(), ecm(), bvar(), becm()
// ---------------------------------------------------
// Copyright Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html
 
[nargout,nargin] = argn(0)
if nargin == 1 then
   out=%io(2)
end
write(out,' ')
write(out,'results of the identfication scheme: A*u=B*eps')
write(out,'------------------------------------')

write(out,'A matrix')
write(out,'------------------------------------')
disp(res('A matrix'))
printsep(out)

write(out,'B matrix')
write(out,'-------------------------------------')
disp(res('B matrix'))
printsep(out)
   
write(out,'contemporaneous impact matrix')
write(out,'---------------------------------------')
disp(res('contemporaneous impact matrix'))
printsep(out)
   
   
endfunction
