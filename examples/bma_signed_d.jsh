// bma_signed_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_bs_sept25");
EricDub.let("bal", new String[]{"surv_bat_exp_out_c", "surv_bat_past_out_c", "surv_ind_exp_out_c",
    "surv_ind_past_out_c", "surv_ret_glob_ord_c", "surv_ret_past_out_c", "surv_serv_exp_out_c",
    "surv_serv_past_out_c"});
EricDub.run("""
execstr(bal+'_m2 =m2q('+bal+',2)')
execstr('del_'+bal+'_m2 =m2q('+bal+',2)-m2q('+bal+',1)')
execstr('del3_'+bal+'_m2 =delts('+bal+'_m2)')
""");
EricDub.bma_g_signed("100*growthr(PIB_7CH)", EricDub.eval("[ones(24,1)]"), 30000,
    EricDub.eval("[bal+'_m2';('del_'+bal)+'_m2';('del3_'+bal)+'_m2']"), "burnin=10000", "mcmc='mc3'");
