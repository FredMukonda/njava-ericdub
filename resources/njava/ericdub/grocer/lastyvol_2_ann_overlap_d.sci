function P3M_DIM_7CH2=lastyvol_2_ann_overlap_d()
 
global GROCERDIR ;
load(GROCERDIR+'/data/fra_cons.dat')
// calculates the manufacturing consumption at last year prices
P3M_DIM_7=ann_overlap_2_lastyvol(P3M_DIM_7CH,P3M_DIM_3)
P3M_DIM_7CH2=lastyvol_2_ann_overlap(P3M_DIM_7,P3M_DIM_3,2014)
write(%io(2),'ratio of the rebuilt chained priced manufacturing consumption to the original one')
disp(P3M_DIM_7CH2/P3M_DIM_7CH)

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
