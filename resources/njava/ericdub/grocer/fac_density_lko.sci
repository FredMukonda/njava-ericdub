function res = fac_density_lko(varargin)
 
// PURPOSE: Factor density estimation using leave k-out
// (rejection prob.=tau)
//---------------------------------------------------------
// INPUT:
// varargin = arguments which can be:
// * a time series
// * a real (n x p) vector
// * a string equal to the name of a time series or of a 
//     (n x p) real vector
//  'stan' if the user wants to perform the analysis on
//   standardized variables
// * 'nb_draws=xx' where xx is the number of samples drawn
// * 'tau=xx' with xx is the rejection rate of a variable
// * 'noprint' if the user does not want to plor the results
//---------------------------------------------------------
// OUTPUT: res=  a results tlist with 
// - res('meth') = 'factor density via leave k-out resampling'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('# of draws') = an integer, the # of draws
// - res('rejection prob.') = a real, the rejection
//   probability
// - res('factors') = a (nobs x nb_draws) matrix, the factor
//   density
// - res('factors percentiles') = a (nobs x 5) matrix, the
//   percentiles (2.5, 25, 50, 75 and 97.5)
// - res('k out resampling') =  a (nobs x nb_draws) matrix, the
//   number of variables kept at each draw
// - res('namey') = name of the variables
// - res('prests') = a boolean indicating the presence or
//   absence of a time series in the variables list
// - res('bounds') = if there is a timeseries in the
//   regression, the bounds of the regression
//---------------------------------------------------------
// REFERENCE:  Knez, J., Litterman, R.B. y Scheinkman, J. (1994)
// """"Explorations into factors explaining money market returns"""",
// Journal of Finance, vol. 49, n. 5, p. 1861-1882.
//---------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
 
// set defaults
grocer_tau=0.1
grocer_stan='no'
grocer_nb_draws=1000
grocer_prt=%t

 
grocer_nargin=length(varargin)
for grocer_i=grocer_nargin:-1:1
   if typeof(varargin(grocer_i)) == 'string' then
      grocer_argi=strsubst(varargin(grocer_i),' ','')
      if part(grocer_argi,1:4) == 'tau=' then
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()
 
      elseif part(grocer_argi,1:9) == 'nb_draws='
         execstr('grocer_'+varargin(grocer_i))
         varargin(grocer_i)=null()
         grocer_prt=%f

      elseif grocer_argi == 'stan' then
         varargin(grocer_i)=null()
         grocer_stan='stan'

      elseif grocer_argi == 'noprint'
         varargin(grocer_i)=null()
         grocer_prt=%f
      end
 
 
   elseif typeof(varargin(grocer_i)) ~= 'constant' &...
   typeof(varargin(grocer_i)) ~= 'ts' &...
   typeof(varargin(grocer_i)) ~= 'tsmat' then
      error('wrong type for entry number '+string(grocer_i))
   end
end
 
// explode the list of the arguments into the corresponding
// variable, its name, and, if necessary updates the bounds
[grocer_x,grocer_namexos,grocer_prests,grocer_boundsvarb]= explone(varargin,[],'exogenous')
  
// performs factor density analysis
res = fac_density_lko1(grocer_x,grocer_stan,grocer_nb_draws,grocer_tau)
 
// complete the tlist
res(1)($+1) = 'namey'
res(1)($+1) = 'prests'
res('namey')= grocer_namexos
res('prests')=grocer_prests

if grocer_prests then
   res(1)($+1) = 'bounds'
   res('bounds')=grocer_boundsvarb
 
end
 
// print resullts
if grocer_prt then
   pltfac_resampling(res)
end
 
endfunction
// Modified for EricDub, NJava project, December 2026: wrong name
