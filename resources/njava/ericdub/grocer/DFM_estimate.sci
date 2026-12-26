function Res = DFM_estimate(grocer_data,grocer_nbfactors,grocer_nblags,grocer_thResh,grocer_transf,grocer_i_idio,varargin)

// PURPOSE: estimate a dynamic factor model (DFM) with series
// of potential different frequencies
// ------------------------------------------------------------
// INPUT:
// * grocer_data = a string matrix of any size or a list, 
//   collecting the name of the series
// * grocer_nbfactors = a scalar, the # of factors 
// * grocer_nblags = # of lags of the AR process followed by
//   the factors
// * grocer_thresh = a scalar, thReshold for convergence of EM
//   algorithm
// * grocer_transf = a list of vectors indicating the weight of
//   the factors lags into each variable ([] for variables for
//   which no lag is needed)
// * grocer_i_idio = a (k x 1) vector collecting the ordrer of
//   the AR for the Residuals of the state equations
// * varargin = optional arguments, which can be:
//   - 'noprint' if the user does not want to print the
//   estimation Results
//   - 'max_iter=N' where N is the maximum # of iterations of
//     the EM process that are allowed (default: 1E5)
//   - 'blocks=B' where B is a (k x 1) vector, collecting the 
//     indexes of the blocks the variables belong to (default:
//     B is a vector of 1, which means that there is only one
//     block )
// ------------------------------------------------------------
// OUTPUT: 
// * Res = a Results tlist with:
//   - Res('meth') = 'DFM'
//   - Res('X') = the (N x k) matrix of raw data, converted if
//     needed to the highest frequencies using %nan 
//   - Res('X_est') = the (M x k) matrix of data used for
//     estimation, derived from X by removing the raw that are
//     fully %nan and standardizing the X columns
//   - Res('X_sm') = the (M x k) matrix of smoothed data
//     replacing %nan values and standardizing the X columns
//   - Res('F') = the ((M-1) x nb_factors) matrix of smoothed
//     factors
//   - Res('C') = (k x (nb_factors x nb_lags)) observation
//     matrix
//   - Res('R') = (k x k) variance of the observation equation
//     Residuals
//   - Res('A') = (nb_factors x nb_lags) x (nb_factors x nb_lags))
//     transition matrix
//   - Res('Q') = (nb_factors x nb_lags) x (nb_factors x nb_lags))
//     transition equation residuals
//   - Res('Mx') = (1 x k) vector, collecting the means of the
//     variables
//   - Res('Wx') = (1 x k) vector, collecting the standard
//     deviations of the variables
//   - Res('Z_0') = ((nb_factors x nb_lags) x 1) vector, the
//     initial value of the state variable
//   - Res('V_0) = ((nb_factors x nb_lags) x (nb_factors x nb_lags))
//     initial value of covariance matrix
//   - Res('nb_factors') =  a scalar, the # of factors
//   - Res('nb_lags') =  a scalar, the # of lags of the AR
//     process estimated for the factors
//   - Res('loglik') =  a scalar, the value of the log-likelihood
//   - Res('names') =  a (k x 1) string vector, collecting the
//     names of the variables
//   - Res('bounds') =  a (2x 1) string vector, collecting the
//     estimation bounds
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html
// ------------------------------------------------------------
// REFERENCES:
// - Bańbura, M., and Modugno, M. (2014). "Maximum
// likelihood estimation of factor models on datasets with
// arbitrary pattern of missing data”, Journal of Applied
// Econometrics, 29(11), 133–160
// - Delle Chiaie, S., Ferrara, L., and Giannone, D. (2022).
// "Common factors of commodity prices"", Journal of Applied 
// Econometrics, 37(3), 461–476

grocer_max_iter=1E5
grocer_prt=%t

grocer_nargin=length(varargin)
for grocer_i=grocer_nargin:-1:1
   grocer_argi=varargin(grocer_i)
   if typeof(grocer_argi) == 'string' then
      grocer_argi=strsubst(grocer_argi,' ','')
      if grocer_argi == 'noprint' then
         grocer_prt=%f
      elseif part(grocer_argi,1:8) == 'max_iter' then
          execstr('grocer_'+grocer_argi)
      elseif part(grocer_argi,1:8) == 'blocks' then
          execstr('grocer_'+grocer_argi)
      end
   end
end
grocer_ndata=size(grocer_data,'*')
[X,names,boundsvarb]=explo_diff_freq(grocer_data,[],'data',%f,%f,%t)
if ~exists('grocer_blocks','local') then
   grocer_blocks=ones(size(X,2),1)
end
Res=DFM_estimate1(X,grocer_nbfactors,grocer_nblags,grocer_thResh,grocer_blocks,grocer_transf,grocer_i_idio,grocer_max_iter)
Res(1)($+1:$+2)=['names';'bounds']
Res('names')=names
Res('bounds')= boundsvarb

if grocer_prt then
   plt_dfm(Res)
end

endfunction
