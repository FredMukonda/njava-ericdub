function P3M_DIM_7=ann_overlap_2_lastyvol_d()
 
global GROCERDIR ;
load(GROCERDIR+'/data/fra_cons.dat')
// calculates the manufacturing consumption at last year prices
P3M_DIM_7=ann_overlap_2_lastyvol(P3M_DIM_7CH,P3M_DIM_3)


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
