function res=fac_ml_d()
    

global GROCERDIR; 
load(GROCERDIR+'/data/esp_yields.dat')
res = fac_ml(esp_yields,'snum=3','maxiter=100','convcrit=1e-4');

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
