function [y,res]=bfl_d()
 
global GROCERDIR;
 
load(GROCERDIR+'/data/xesp.dat')
 
[y,res] = bfl(Y,0,1,12);
endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
