function r=gls_d()

global GROCERDIR ;
load(GROCERDIR+'/data/strongx.dat')
r= gls(diag(sd .^2),'crossx','energy','const')

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
