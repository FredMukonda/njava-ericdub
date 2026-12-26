function bma_signed_d()

global GROCERDIR ;    
load(GROCERDIR+'/data/fra_bs_sept25.dat')
bal=["surv_bat_exp_out_c" ; "surv_bat_past_out_c" ; "surv_ind_exp_out_c" ; "surv_ind_past_out_c" ;  "surv_ret_glob_ord_c" ; "surv_ret_past_out_c" ; "surv_serv_exp_out_c" ;  "surv_serv_past_out_c" ]
execstr(bal+'_m2 =m2q('+bal+',2)')
execstr('del_'+bal+'_m2 =m2q('+bal+',2)-m2q('+bal+',1)')
execstr('del3_'+bal+'_m2 =delts('+bal+'_m2)')
bma_g_signed('100*growthr(PIB_7CH)',[ones(24,1)],30000,[bal+'_m2';'del_'+bal+'_m2';'del3_'+bal+'_m2'], 'burnin=10000','mcmc=''mc3''')

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
