function res = fac_ml(varargin)
 
// PURPOSE: Static factor analysis estimated by the 
// maximum likelihood method
//---------------------------------------------------------
// INPUT:
// varargin = arguments which can be:
// * a time series
// * a real (n x p) vector
// * a string equal to the name of a time series or a 
//     (n x p) real vector between quotes
// * 'snum=xx' a vector [1,..,k] with the factors to keep
// * 'LR=xx' with xx a exclusion matrix (OPTIONAL; Default: 
//   Lr=ones(k,r))
// * 'maxiter=xx' with xx is an integer, the maximum # of 
//   iterations allowed until convergence (default: 1000)
// * 'convcrit=xx' with xx is a real, the convergence
//    criterion (default: sqrt(%eps)
// *  the string 'noprint' if the user doesn't want to print
//     the results of the regression
//---------------------------------------------------------
// OUTPUT: res=  a results tlist with 
// * res('meth') = 'Maximum Likelihood Factor Analysis',
// * res('x') = (nobs x nvar) matrix of variables
// * res('nobs') = # of observations 
// * res('nvar') = # of variables
// * res('nfactors') = # of estimated factors
// * res('maxiter') = maximum # of iterations for the 
//   maximisation of the log-likelihood
// * res('tolerance') = tolerance (for Heywood cases)
// * res('convcrit') = convergence criterion
// * res('x means') = (nvar x 1) vector, collecting the means of the
//   variables
// * res('x stdev') = a (nvar x 1) vector, collecting the standard
//   deviations of the variables
// * res('loadings') = a (nvar x nfactors) matrix of loadings
// * res('eigenvalues') = a(nvar x 1) vector of eigen values 
// * res('commonalities') = a (nvar x 1) vector, collecting the
//   part of each variable explained by the estimated factors
// * res('sigma') = a (nvar x nvar) matrix, the variance-
//   covariance matrix of residuals
// * res('llike') = a vector, the estimated likelihood at each
//   iteration until convergence
// * res('scores') = a (nvar x nfactors) matrix of scores
// * res('bayesian scores') = a (nvar x nfactors) matrix of bayesian 
//   scores
// * res('factors') = a (nvar x nfactors) matrix of estimated factors
// * res('bayesian factors') = a (nvar x nfactors) matrix of bayesian
//   estimated factors
// * res('resid') = a (nobs x nvar) matrix of residuals
// * res('bayesian resid') = a (nobs x nvar) matrix of residuals
// * res('Lr') = a (nvar x nfactors) matrix, with 0 on the cells 
//   that exclude a factor from the explanation of a variable
// * res('aic') = a scalar, the AIC Information criterion
// * res('bic') = a scalar, the BIC Information criterion
// * res('fi') = i-th selected factor  
// * res('prests') = a boolean indicating the presence of
//   ts in the variables
// * res('namex') = the string vector of names of the
//   input variables
// * res('bounds') = bounds of the estimation (if there are
//   ts in the regression)
//---------------------------------------------------------
// REFERENCE:  Knez, J., Litterman, R.B. y Scheinkman, J. (1994)
// """"Explorations into factors explaining money market returns"""",
// Journal of Finance, vol. 49, n. 5, p. 1861-1882.
//---------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
 
// set defaults
grocer_snum=1
grocer_convcrit=sqrt(%eps)
grocer_maxiter=1000
grocer_prt=%t

 
grocer_nargin=length(varargin)
for grocer_i=grocer_nargin:-1:1
   if typeof(varargin(grocer_i)) == 'string' then
      grocer_argi=strsubst(varargin(grocer_i),' ','')
      if part(grocer_argi,1:5) == 'snum=' then
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()
 
      elseif part(grocer_argi,1:3) == 'Lr='
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()
         grocer_prt=%f

      elseif part(grocer_argi,1:8) == 'maxiter='
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()

      elseif part(grocer_argi,1:9) == 'convcrit='
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()

      elseif grocer_argi == 'noprint'
         varargin(grocer_i)=null()
         grocer_prt=%f
      end
 
 
   elseif typeof(varargin(grocer_i)) ~= 'constant' &...
   typeof(varargin(grocer_i)) ~= 'ts' &...
   typeof(varargin(grocer_i)) ~= 'tsmat' then
      error('wrong type for entry number '+string(grocer_i+2))
   end
end
 
// explode the list of the arguments into the corresponding
// variable, its name, and, if necessary updates the bounds
[grocer_x,grocer_namexos,grocer_prests,grocer_boundsvarb]= explone(varargin,[],'exogenous')
  
if ~exists('grocer_Lr','local') then
   [n,k] = size(grocer_x);
   grocer_Lr=ones(k,grocer_snum);
end

// performs factor analysis
res = fac_ml1(grocer_x,grocer_snum,grocer_maxiter,grocer_convcrit,grocer_Lr)
 
// complete the tlist
res(1)($+1) = 'prests'
res(1)($+1) = 'namex'
res('prests')=grocer_prests
res('namex')= grocer_namexos

if grocer_prests then
   res(1)($+1) = 'bounds'
   res('bounds')=grocer_boundsvarb
 
  // add dates
  for i =1:length(res('nfactors'))
      execstr('res(''f'+string(i)+''') = reshape(res(''f'+string(i)+'''),grocer_boundsvarb(1))')
  end
end
 
// print resullts
if grocer_prt then
   prtfac_ml(res,%io(2))
   pltfac(res)
end
 
endfunction
 
