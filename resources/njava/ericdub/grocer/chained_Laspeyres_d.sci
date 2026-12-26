function chained_Laspeyres_d()
    
global GROCERDIR ;
load(GROCERDIR+'/data/fra_cpi.dat')
bounds()
fra_cpi_food2=chained_Laspeyres(['fra_cpi_unprocfood','fra_cpi_procfood'],...
['fra_cpi_w_unprocfood','fra_cpi_w_procfood'],2015)
write(%io(2),'error in % between the reconstructed and true food cpi')
disp(100*(fra_cpi_food2/fra_cpi_food-1))

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
