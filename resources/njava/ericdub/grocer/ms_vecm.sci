function r=ms_vecm(grocer_MS_typvar,grocer_MS_p,grocer_endo,grocer_MS_M,grocer_MS_M_V,grocer_MS_var_opt,varargin)
 
// PURPOSE: performs Markov switching error correction model
// estimation
// ------------------------------------------------------------
// INPUT:
// * grocer_typvar =
//   - 'all' if the constant AND the endogenous variables are
//   switching exogenous variables
//   - 'cte' if only the constant is a switching exogenous
//   variable
// * grocer_MS_p = the VAR lag order
// * grocer_endo =
//   - (T x K) string matrix of endogenous variables
//   or:
//   - a list containing all the endogenous variables in any of
//   the following form:
//     . a time series
//     . a real matrix
//     . a string representing such objects
//     . the string 'const' (for the constant variable)
// * grocer_MS_M = a scalar equal the # of states
// * grocer_MS_V = a scalar:
//    - 1 if the variance of the residuals is the same for all
//    states
//    - grocer_MS_M if the variance of the residuals differs
//    among the states
// * grocer_MS_var_opt = a scalar:
//    - 1 if the variance of residuals is heteroskedastic
//    - 2 if the variance of residuals is homoskedastic
//    - 3 if the variance of residuals is unconstrained
// * varargin = optional arguments which can be:
//    - 'datation=xx' where xx is the name of a series used as
//    an a priori datation (default: no a priori datation)
//    - 'transf=xx' where xx is either 'dem' if the user wants
//    all series to be demeaned or 'stu' if the user wants all
//    series to be studentized (default: no transformation)
//    - 'gdelta=xx' where xx is a number used to calculate the
//    numerical derivative of the log-likelihood (default 1e-4)
//    - 'hdelta=xx' where xx is a number used to calculate the
//    numerical hessian (default 1e-5)
//   - 'init_beta_id = xxx' where xxx is a vector of starting
//     values for the switching exogenous variables
//   - 'init_beta_co = xxx' where xxx is a vector of starting
//     values for the non switching exogenous variables
//   - 'init_prob' = xxx' where xxx is a matrix of starting
//     values for the transition probabilities
//   - 'init_var' = xxx' where xxx is a matrix of starting
//     values for the variances
//    - 'notstat' if the user does not want to calculate the
//      Student statistics of the parameters
//    - 'order' = a combination of 1, 2, 3  and 4, which indicates 
//      in which order in which order the optim function with qn
//      option, the optim function with gc option, the nelmead
//      function and the optim function with nd option must be run
//      (default: 1, 2, 3, 4)
//   - 'jres=xx' where xx is the name of a johansen results
//               tlist (optional: if not given, is estimated by
//               the function)
//   - 'stat_meth=asym' if the user wants to use asymptotic
//     tables to determine the # of cointegration relationships
//     instead of simutaed ones obtained by bootstrap
//   - 'Nboot=xx' where xx is the number of bootstrap
//      replications in the johansen method (default =999)
//   - 'exo_st=exo1;..,exok' where exo1,...,exok are variables
//     entering the johansen estimation equations in the short
//     run dynamic (needed if the user does not use the option
//     'jrex=xx'; if needed constant must be one of the exoi
//     variables)
//   - 'exo_lt=exo1;..,exok' where exo1,...,exok are variables
//     entering the johansen estimation equations in the
//     cointegration relationships (needed if the user does not
//     use the option 'jrex=xx')
//   - 'st2lt' if the user wants to add the exogenous variables
//     in the short run relation to the long run relationship
//   - 'nbr=xx' where xx is the # of cointegration vectors to
//     keep from the johansen estimation (optional: if not
//     given, is calculated by the function with a level equal
//     to plevel)
//   - 'plevel=xx' where xx=0.01, 0.05 or 0.1 is the
//     significance level for the cointegrating vectors
//     (optional: if not given, is set to 0.05; useless if the
//     option 'nbr=xx' is used)
//   - 'noprint' if the user does not want to print the
//      estimation results
// ------------------------------------------------------------
// OUTPUT:
// r = a results tlist with:
// * r('meth') ='ms var'
// * r('typmod') = model numbered type
// * r('y') = a (T x K) matrix of original endogenous variables
// * r('ymat') = (T*K x 1) matrix of stacked endogenous
//   variables
// * r('xmat') = (T*K x sum(n_x)) matrix of switching exogenous
//   variables//
// * r('zmat') = the (T x M) matrix of -transformed- non
//   switching regressors
// * r('switching V') = a scalar:
//   - 1 if the variance does not switch with the states
//   - M if the variance switches with the states
// * r('var_opt') = a scalar:
//    - 1 if the variance of residuals is heteroskedastic
//    - 2 if the variance of residuals is homoskedastic
//    - 3 if the variance of residuals is unconstrained
// * r('nobs') = the # of observations
// * r('nendo') = the # of endogenous variables
// * r('nb_states') = the # of states
// * r('coeff') = the (np x 1) vector of parameters
// * r('llike') = the log-likekihood
// * r('grad') = the gradient at the solution
// * r('yhat') = the adjusted y
// * r('filtered resid') = the filtered residuals of the
//   regression
// * r('dll') = the degrees of freedom
// * r('prob_st') = the (M x 1) vector of egodic state
//   probabilities
// * r('ptrans') = the (M x M) matrix of transition
//   probabilities
// * r('sigma') = the (M*M_V x M) variance-covariance matrix of
//   the residuals
// * r('beta_id') = the (1 x sum(n_x)*M) vector of switching
//   parameters
// * r('beta_co') = the (1 x sum(n_z)) vector of non switching
//   parameters
// * r('inv_sigma') = the (K x K) inverse of the variance
//   matrix
// * r('det_inv_sigma') = the determinant of the inverse of the
//   variance matrix
// * r('filtered probs') = the (T x M) vector of filtered
//   probabilities
// * r('smoothed probs') = the (T x M) vector of smoothed
//   probabilities
// * r('n_x') = the (K x 1) vector of the numbers of switching
//   exogenous variables for each endogenous variable
// * r('n_z') = the (K x 1) vector of the numbers of non switching
//   exogenous variables for each endogenous variable
// * r('stderr') = the (np x 1) vector of coefficients standard
//   errors
// * r('hes. delta') = the numerical increment for the calculation
//   of the hessian matrix
// * r('tstat') = the (np x 1) vector of associated t-stats
// * r('pvalue') = the (np x 1) vector of associated p-values
// * r('covbeta') = the (np x np) variance-covariance matrix of
//   the parameters
// * r('corbeta') = the (np x np) correlation matrix of the
//   parameters
// * r('ptrans_tstat') = the (M x 1) vector of t-stats for the
//   transition probabilities
// * r('beta_id_tstat') = the (1 x n_x*K*M) vector of t-stats for
//   switching parameters
// * r('beta_co_tstat') = the (1 x n_z*K) vector of t-stats for
//   non switching parameters
// * r('sigma_tstat') = the (M*M_V x M) matrix of t-stats for the
//   variance-covariance matrix of the residuals
// * r('ptrans_pvalue') = the (M x M) matrix of t-stats for
//   transition probabilities
// * r('beta_id_pvalue') = the (1 x n_x*K*M) vector of t-stats for
//   switching parameters
// * r('beta_co_pvalue') = the (1 x n_z*K) vector of t-stats for
//   non switching parameters
// * r('sigma_pvalue') = the (M*M_V x M) matrix of t-stats for
//   the variance-covariance matrix of the residuals
// * r('smoothed resid') = the smoothed residuals of the
//   regression
// * r('namey') = the (ny x 1) vector of names of the endogenous
//   variables
// * r('namex_id') = the (n_x x 1) vector of names of the
//   switching exogenous variables
// * r('namex_co') = the (n_x x 1) vector of names of the
//   non switching exogenous variables
// * r('apriori') = a scalar
//   - 0 if there is no a priori datation
//   - 1 if there is an a priori datation
// * r('prests') = a boolean indicating whether there is are ts
//   in the regression
// * r('prests') = a boolean indicating whether there is are ts
//   in the regression
// * r('datation') = the a priori datation if any
// * r('namedat') = the name of the series used for an a priori
//   datation if any
// * r('nlag') = the VAR lag order
// * r('yall') = a ((T+p+1) matrix of endogenous variables,
//   starting from the first observation used in the list of
//   rhs variables
// * r('johansen res') = the tlist of the johansen estimation
// * r('bounds') = the bounds if there are ts in the regression
// ------------------------------------------------------------
// NOTES:
// * constant vector automatically included
// * x-matrix of exogenous variables not allowed
// * error correction variables are automatically
//         constructed using output from Johansen's ML-estimator
// ---------------------------------------------------
// Copyright Eric Dubois 2019-2020
// http://grocer.toolbox.free.fr/grocer.html
 
grocer_dropna=%f
grocer_prt='final'
// set defaults for the cointegration relationship definition
grocer_plevel=0.05
grocer_prt=['johvec' ; 'final']
grocer_t=0
grocer_optjohansen=[]
grocer_st2lt=%f
grocer_exo_st=[]
grocer_exo_lt=[]
grocer_namexo_lt=[]
grocer_namexo_st=[]
grocer_stat_meth='bootstrap'
grocer_NBoot=999
grocer_max_nonzeros=4

// set defaults to the ms estimation
grocer_order=1:4
grocer_MS_apriori=%nan
grocer_gdelta = 1e-4
grocer_hdelta = %eps^0.25
grocer_transf='none'
grocer_init_beta_co=%f
grocer_init_beta_id=%f
grocer_init_var=%f
grocer_init_prob=%f
grocer_hessian=%t
grocer_optfunc='optimg'
grocer_opt_optim=tlist(['optim options';'optim';'optim ineq';'nelmead';'convg'],...
[',''ar'',1e5,1e5'],'',',2*%eps,5000',100*%eps)

grocer_indtypes='grocer_endo' 
grocer_variables=list(grocer_endo)
// srt the lag used for endogenous variables
grocer_lags=grocer_MS_p+1 
grocer_names='grocer_namey' 

// separates from the list of variable arguments the list of endogenous variables
// and the options
grocer_nargin=length(varargin)
for grocer_i=grocer_nargin:-1:1
   if typeof(varargin(grocer_i)) == 'string' then
      grocer_st=strsubst(varargin(grocer_i),' ','')
      grocer_str3=part(grocer_st,1:3)
      grocer_str4=part(grocer_st,1:4)
      grocer_str6=part(grocer_st,1:6)
      grocer_str7=part(grocer_st,1:7)
      grocer_length_st=length(grocer_st)
 
      if or(grocer_str7 == ['exo_lt=';'exo_st=']) then
         grocer_optjohansen=[grocer_optjohansen ; varargin(grocer_i)]
         grocer_indtypes=[grocer_indtypes ; 'grocer_'+grocer_str6]
         grocer_variables($+1)=part(grocer_st,8:grocer_length_st)
         grocer_names=[grocer_names ; 'grocer_nam'+grocer_str6]
         grocer_lags=[grocer_lags;0]

      elseif grocer_str6 == 'NBoot=' then
         grocer_optjohansen=[grocer_optjohansen ; varargin(grocer_i)]
         execstr('grocer_'+grocer_argin)
      elseif part(grocer_st,1:10) == 'stat_meth=' then
         grocer_stat_meth=part(grocer_st,11:grocer_length_st)
      elseif grocer_str4 == 'jres' | grocer_str3 == 'nbr' | grocer_str6 == 'plevel' then
         execstr('grocer_'+varargin(grocer_i))
      elseif grocer_st == 'noprint' then
          grocer_prt=%f
      elseif part(grocer_st,1:5) == 'endo=' then
         grocer_endo=str2vec(varargin(grocer_i))
      elseif grocer_st == 'dropna' then
         grocer_optjohansen=[grocer_optjohansen ; 'dropna']
         grocer_dropna = %t
      elseif grocer_st == 'st2lt' then
         grocer_st2lt = %t
      elseif part(grocer_st,1:9) == 'datation=' then
         grocer_MS_apriori=1
         grocer_MS_datation=part(grocer_st,10:grocer_length_st)
         grocer_indtypes=[grocer_indtypes ; 'datation']
         grocer_variables($+1)=grocer_MS_datation
         grocer_lags=[grocer_lags;0]
         
      elseif grocer_str6 == 'order=' then
         execstr('grocer_'+grocer_st)
      elseif grocer_str7 == 'gdelta=' then
         execstr('grocer_'+grocer_st)
      elseif part(grocer_st,1:7) == 'hdelta=' then
         execstr('grocer_'+grocer_st)
      elseif part(grocer_st,1:5) == 'init_' then
         execstr('grocer_'+grocer_argi)
      elseif part(grocer_st,1:7) == 'transf=' then
         grocer_transf=part(grocer_st,8:11)
      elseif part(grocer_st,1:7) == 'notstat' then
         grocer_hessian=%f
      elseif part(grocer_st,1:4) == 'prt=' then
         grocer_argi=strsubst(grocer_argi,'=','=[''')+''']'
         grocer_argi=strsubst(grocer_argi,';',''';''')
         execstr('grocer_'+grocer_argi)
      elseif grocer_st == 'noprint' then
         grocer_prt='nothing'
      elseif part(grocer_st,1:9) == 'opt_func=' then
         grocer_optfunc=part(grocer_st,10:length(grocer_st))
      elseif part(grocer_st,1:12) == 'opt_nelmead=' then
         grocer_opt_optim('nelmead')=part(grocer_st,13:grocer_length_st)
      elseif part(grocer_st,1:10) == 'opt_optim=' then
         grocer_opt_optim('optim')=part(grocer_st,11:grocer_length_st)
      elseif part(grocer_st,1:10) == 'opt_optim_ineq=' then
         grocer_opt_optim('optim ineq')=part(grocer_st,16:grocer_length_st)
      elseif part(grocer_st,1:10) == 'opt_convg=' then
         execstr('grocer_opt_optim(''convg'')='+part(grocer_st,11:grocer_length_st))
      else
         error('not an available option in ms-ecm: '+grocer_st)
      end
   else
      error(typeof(varargin(grocer_i))+': not a valid type in ecm')
   end
end

[mats,names,prests,boun,nonna]=explon(grocer_variables,grocer_indtypes,[],%t,grocer_dropna,%f,grocer_lags)
for i=1:length(mats)
   execstr(grocer_indtypes(i)+'=mats('+string(i)+')')
   execstr(grocer_names(i)+'=names('+string(i)+')')
end

if ~exists('grocer_jres','local') then
   if exists('grocer_nbr','local') then
      // do not bother estimating the # of cointegration relationships by the bootstrap method
      grocer_stat_meth='asym'
   end
   grocer_jres=johansen1(grocer_endo,grocer_exo_lt,grocer_exo_st,grocer_MS_p,grocer_stat_meth,grocer_max_nonzeros)
end
grocer_jres('namey')=grocer_namey
grocer_jres('namexo_lt')=grocer_namexo_lt
grocer_jres('namexo_st')=grocer_namexo_st
grocer_jres('dropna')=grocer_dropna
 
if ~exists('grocer_nbr','local') then
   // the user has not provided the # of cointegrating vectors
   if grocer_jres('stat_meth') == 'bootstrap' then
      lr1_p = grocer_jres('p double trace');
      vaux=find([ lr1_p ; 1 ]> grocer_plevel)
      grocer_nbr=vaux(1)-1
   else
      lr1=grocer_jres('lr1')
      cvt=grocer_jres('cvt')
      col=1+bool2s(grocer_plevel == 0.05)+2*bool2s(grocer_plevel == 0.01)
      vaux=find(lr1>=cvt(:,col))
      grocer_nbr=0+vaux($)
   end
end

if or(grocer_prt == 'johvec') then
   grocer_jres=johansen_normalize(grocer_jres,1:grocer_nbr)
else
   grocer_jres=johansen_normalize(grocer_jres,1:grocer_nbr,'noprint')
end
ecvectors = grocer_jres('evec');
  
 
b_st2lt=[]
if grocer_st2lt then
   b_st2lt=ols0(x(:,1:grocer_nbr),exo_st)
   x(:,1:grocer_nbr)=[x(:,1:grocer_nbr)-exo_st*b_st2lt]
end

dy=grocer_endo(2:$,:)-grocer_endo(1:$-1,:)
ylag =  mlagb(dy,grocer_MS_p) ;
y =dy(grocer_MS_p+1:$,:)
[grocer_MS_T,grocer_MS_K]=size(y)
grocer_names_ylag=[]
for k=1:grocer_MS_p
   for j=1:grocer_MS_K
      grocer_names_ylag=[grocer_names_ylag ; 'del('+grocer_namey(j)+'(-'+string(k)+'))']
   end
end
 
if strsubst(grocer_MS_typvar,' ','') == 'all' then
   x=[ylag(grocer_MS_p+1:$,:) , grocer_jres('lagy')*ecvectors(:,1:grocer_nbr) , grocer_exo_st]
   grocer_namex0=[grocer_names_ylag ; 'ecm rel. #'+string(1:grocer_nbr)'+'(-1)' ; grocer_namexo_st]
   grocer_nz=zeros(grocer_MS_K,1)
   grocer_nx=(grocer_MS_p*grocer_MS_K+1+size(grocer_exo_st,2))*ones(grocer_MS_K,1)
   grocer_MS_typmod=6
   xmat=eye(grocer_MS_K,grocer_MS_K) .*. x
   zmat = []
   grocer_namex=grocer_namex0
   for i=2:grocer_MS_K
      grocer_namex=[grocer_namex ; grocer_namex0 ]
   end
   grocer_namez=[]
 
elseif or(strsubst(grocer_MS_typvar,' ','') == ['cte';'const';'exo_st']) then
   grocer_nz=grocer_MS_p*grocer_MS_K*ones(grocer_MS_K,1)
   grocer_nx=size(grocer_exo_st,2)
   grocer_MS_typmod=7
   grocer_x = eye(grocer_MS_K,grocer_MS_K) .*. grocer_exo_st
   grocer_z = eye(grocer_MS_K,grocer_MS_K) .*. [ grocer_jres('lagy')*ecvectors(:,1:grocer_nbr) , ylag]
   grocer_namex0=grocer_namexo_st
   grocer_namex=grocer_namex0
   for i=2:grocer_MS_K
      grocer_namex=[grocer_namex ; grocer_namex0 ]
   end
   grocer_namez=['ecm rel. #'+string(1:grocer_nbr)'+'(-1)' ; grocer_names_ylag]
   for i=2:grocer_MS_K
      grocer_namez=[grocer_namez ; grocer_names_ylag ]
   end
 
 
else
   error('first arg in MS_var should be ''all'', ''const'', ''cte'' or ''exos_t''')
end
 
ymat=matrix(y,grocer_MS_T*grocer_MS_K,1)

r=ms_estimate(ymat,xmat,zmat,grocer_nx,grocer_nz,grocer_MS_typmod,...
grocer_MS_T,grocer_MS_M,grocer_MS_M_V,grocer_MS_var_opt,grocer_MS_apriori,or(grocer_prt == 'initial'),...
grocer_init_beta_id,grocer_init_beta_co,grocer_init_prob,grocer_init_var,grocer_hessian,grocer_optfunc,...
grocer_opt_optim,grocer_order)

r(1)($+1)='namey'
r(1)($+1)='namex_id'
r(1)($+1)='namex_co'
r(1)($+1)='apriori'
r(1)($+1)='prests'
r(1)($+1)='nlag'
r(1)($+1)='yall'
r(1)($+1)='johansen res'
r(1)($+1)='nb coint rel'
 
r('namey')=grocer_namey
r('namex_id')=grocer_namex
r('namex_co')=grocer_namez
r('apriori')=grocer_MS_apriori
r('prests')=prests
r('nlag')=grocer_MS_p
r('yall')=grocer_endo
r('johansen res')=grocer_jres
r('nb coint rel')=grocer_nbr
 
if ~isnan(grocer_MS_apriori) then
   r(1)($+1)='datation'
   r('datation')=grocer_MS_refdate
   r(1)($+1)='namedat'
   r('namedat')=grocer_namedat
end
 
if prests then
   r(1)($+1)='bounds'
   r('bounds')=boun
end
 
if grocer_dropna then
   r(1)($+1)='nonna'
   r('nonna')=nonna
end
 
if or(grocer_prt == 'final') then
   prtms(r,%io(2))
   pltms_prob(r,'smoothed',3)
   pltms_resid(r)
   pltms_yyhat(r)
end

endfunction
