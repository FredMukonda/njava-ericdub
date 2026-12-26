function res = fac_pca_unbal(varargin)
 
// PURPOSE:  Principal component Factor estimation on an
// unbalanced panel
//---------------------------------------------------------
// INPUT:
// varargin = arguments which can be:
// * a time series
// * a real (n x p) vector
// * a string equal to the name of a time series or of a 
//     (n x p) real vector
//  'stan' if the user wants to perform the analysis on
//   standardized variables
// * 'noprint' wif the user does not want to plor the results
//---------------------------------------------------------
// OUTPUT: res=  a results tlist with 
// - res('meth') = 'factor density via bootstrapping'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('extrapolated y') = the original panel, with missing
//   values estimated using longitudinal common factor, by
//   means of OLS)
// - res('loadings') =  a (k x 1) vector, collecting the 
//   factor loading
// - res('factors') = a (n x 1) vector collecting the
//   longitudinal common factor
// - res('namey') = name of the variables
// - res('prests') = a boolean indicating the presence or
//   absence of a time series in the variables list
// - res('bounds') = if there is a timeseries in the
//   regression, the bounds of the regression
// ------------------------------------------------------------
// OUTPUT: 
// res = a results tlist, with:
// - res('meth') = 'Factor estimation on an unbalanced panel'
// - res('y') = the (nobs x k) matrix collecting the variables 
// - res('standardization') = a boolean, indicating whether 
//   variables have been standardized
// - res('extrapolated y') = the original panel, with missing
//   values estimated using longitudinal common factor, by
//   means of OLS)
// - res('loadings') =  a (k x 1) vector, collecting the 
//   factor loading
// - res('factors') = a (n x 1) vector collecting the
//   longitudinal common factor
// - res('namey') = name of the variables
// - res('prests') = a boolean indicating the presence or
//   absence of a time series in the variables list
// - res('bounds') = if there is a timeseries in the
//   regression, the bounds of the regression
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
// translated and adapted from a matlab program by Enrique
// M. Quilis
 
// set defaults
grocer_stan='no'
grocer_prt=%t
 
grocer_nargin=length(varargin)
for grocer_i=grocer_nargin:-1:1
   if typeof(varargin(grocer_i)) == 'string' then
      grocer_argi=strsubst(varargin(grocer_i),' ','')
      if grocer_argi == 'stan' then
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
[grocer_x,grocer_namexos,grocer_prests,grocer_boundsvarb]= explone(varargin,[],'exogenous',%f,%f)
  
// performs factor density analysis
res =  fac_pca_unbal1(grocer_x,grocer_stan)
 
// complete the tlist
res(1)($+1) = 'namey'
res(1)($+1) = 'prests'
res('namey')= grocer_namexos
res('prests')=grocer_prests

if grocer_prests then
   res(1)($+1) = 'bounds'
   res('bounds')=grocer_boundsvarb
 
end
 
// plot results
if grocer_prt then
   pltfac(res)
end
 
endfunction
 
