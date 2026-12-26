function create_model_eq_d()

global GROCERDIR ;
load(GROCERDIR+'/data/small.dat')    
cons_model=create_model_eq(small,'td_p3m_d1','td_p3m_d1')


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
