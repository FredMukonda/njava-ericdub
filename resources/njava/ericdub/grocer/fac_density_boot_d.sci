function res=fac_density_boot_d()
    

global GROCERDIR ;
load(GROCERDIR+'/data/esp_yields.dat')
res = fac_density_boot(esp_yields,'stan' );

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
