// ms_vecm_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("lutk1");

EricDub.run("r=ms_vecm('all',2,['log(rfa_cons)';'log(rfa_inc)'],2,2,3,'exo_lt=const','nbr=1','opt_func=optim')");
