// bma_g_signed: Compute bayesian model averaging under g-prior with selection of g-prior as proposed by Fernadez et alii (2001)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_bs_sept25");
// define the balances on expected ourput (global order for the retail sector) and past output
EricDub.let("bal", new String[]{"surv_bat_exp_out_c", "surv_bat_past_out_c", "surv_ind_exp_out_c",
    "surv_ind_past_out_c", "surv_ret_glob_ord_c", "surv_ret_past_out_c", "surv_serv_exp_out_c",
    "surv_serv_past_out_c"});
// retrieve the values of these balances for each second month of a quarter (February, April, August and November)
EricDub.run("execstr(bal+'_m2 =m2q('+bal+',2)')");
// retrieve the values of the difference between the balances for each second month of a quarter and the previous month
EricDub.run("execstr('del_'+bal+'_m2 =m2q('+bal+',2)-m2q('+bal+',1)')");
// retrieve the values of the difference between the balances for each second month of a quarter and of the same month of the previois quarter
EricDub.run("execstr('del3_'+bal+'_m2 =delts('+bal+'_m2)')");
// perform bma of the regression of the growth rate of GDP on the calculated transformations of the original balances, imposing that all coefficients are positive
// with 30000draws, discarding the first 10000 ones and the mc3 algorithm
EricDub.bma_g_signed("100*growthr(PIB_7CH)", EricDub.eval("[ones(24,1)]"), 30000,
    EricDub.eval("[bal+'_m2';('del_'+bal)+'_m2';('del3_'+bal)+'_m2']"), "burnin=10000", "mcmc='mc3'");
