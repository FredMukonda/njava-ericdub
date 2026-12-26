function res=fac_pca_unbal_d()
    

global GROCERDIR; 
load(GROCERDIR+'/data/esp_yields_unb.dat')
bounds()
res = fac_pca_unbal(esp_yields_unb,'stan');

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
