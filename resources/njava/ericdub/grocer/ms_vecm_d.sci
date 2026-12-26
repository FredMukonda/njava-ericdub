function ms_vecm_d()

global GROCERDIR;
load(GROCERDIR+'/data/lutk1.dat')
    
r=ms_vecm('all',2,['log(rfa_cons)';'log(rfa_inc)'],2,2,3,'exo_lt=const','nbr=1','opt_func=optim')

endfunction
// Modified for EricDub, NJava project, December 2026: the data of the author are not in Grocer: the German data of Lutkepohl are used; same reason
