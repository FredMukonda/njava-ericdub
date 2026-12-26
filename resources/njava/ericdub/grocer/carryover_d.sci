function carryover_d()

//load French cpi collected in February 2022, that ends in January
global GROCERDIR;load(GROCERDIR+'/data/fra_cpi.dat')
// calculate the annual carryover
cpi_a=carryover(fra_cpi,'a')
disp(cpi_a)
// calculate the quarterly carryover
cpi_q=carryover(fra_cpi,'q')
disp(cpi_q)

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
