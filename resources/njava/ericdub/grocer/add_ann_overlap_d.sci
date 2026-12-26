function add_ann_overlap_d()
 
global GROCERDIR ;
load(GROCERDIR+'/data/fra_cons.dat')
ind_cons=add_ann_overlap(list(P3M_DE_7CH,P3M_DIM_7CH),list(P3M_DE_3,P3M_DIM_3),2014)
write(%io(2),'ratio of the original to rebuilt series of households'' consumption of industrial products:')
disp(ind_cons/P3M_DI_7CH)

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
