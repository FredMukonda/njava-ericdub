function [cont_P3M_DE,cont_P3M_DIM]=contrichution_d()
    
global GROCERDIR ;
load(GROCERDIR+'/data/fra_cons.dat')
cont_P3M_DE=contrichution(P3M_DE_7CH,P3M_DI_7CH,P3M_DE_3,P3M_DI_3)
cont_P3M_DIM=contrichution(P3M_DIM_7CH,P3M_DI_7CH,P3M_DIM_3,P3M_DI_3)
prtts('100*growthr(P3M_DI_7CH)','100*cont_P3M_DE','100*cont_P3M_DIM')


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
