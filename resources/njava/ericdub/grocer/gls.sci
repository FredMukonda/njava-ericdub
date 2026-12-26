function [rgls]=gls(omega,grocer_namey0,varargin)
 
// PURPOSE: generalized least-squares regression
// ------------------------------------------------------------
// INPUT:
// * omega = a (nobs x nobs) variance matrix
// * grocer_namey0 = a time series, a real (n x 1) vector or a
// string equal to the name of a time series or a (n x 1) real
// vector between quotes
// * varargin = arguments which can be:
//   . a time series
//   . a real (nxp) vector
//   . a string equal to the name of a time series or a (nxp)
//     real vector between quotes
//   . the string 'noprint' if the user doesn't want to print
//     the results of the regression
//   . 'dropna' if the user wants to remove the NA values
//     from the data
//   . 'saturate(x)' if the user wants to test breaks with
//     impulse indicator saturation at the size x
//   . 'noprint' if the user does not want to print the
//     estimation results
// ------------------------------------------------------------
// OUTPUT:
// rgls = a results tlist with
//   . rgls('meth')  = 'gls' or 'saturated gls'
//   . rgls('y')     = y data vector
//   . rgls('x')     = x data matrix
//   . rgls('nobs')  = # observations
//   . rgls('nvar')  = # variables
//   . rgls('beta')  = bhat
//   . rgls('yhat')  = yhat
//   . rgls('resid') = residuals
//   . rgls('vcovar') = estimated variance-covariance matrix of
//     beta
//   . rgls('sige')  = estimated variance of the residuals
//   . rgls('sigu')  = sum of squared residuals
//   . rgls('ser')  = standard error of the regression
//   . rgls('tstat') = t-stats
//   . rgls('pvalue') = pvalue of the betas
//   . rgls('dw')    = Durbin-Watson Statistic
//   . rgls('condindex') = multicolinearity cond index
//   . rgls('prescte') = boolean indicating the presence or
//     absence of a constant in the regression
//   . rgls('llike') = the log-likelihood
//   . rgls('aic')= the Akaike information criterion
//   . rgls('bic')= the Schwarz information criterion
//   . rgls('hq')= the Hannan-Quinn information criterion
//   . rgls('rsqr')  = rsquared
//   . rgls('rbar')  = rbar-squared
//   . rgls('f')    = F-stat for the nullity of coefficients
//     other than the constant
//   . rgls('pvaluef') = its significance level
//   . rgls('like') = log-likelihood of the regression
//   . rgls('prests') = boolean indicating the presence or
//     absence of a time series in the regression
//   . rgls('namey') = name of the y variable
//   . rgls('namex') = name of the x variables
//   . rgls('dropna') = boolean indicating if NAs have
//		   been dropped
//   . rgls('bounds') = if there is a timeseries in the
//     regression, the bounds of the regression
//   . rgls('nonna') = vector indicating position of non-NAs
//   . rgls('saturation significance level') = significance
//     level used to keep the dummies
//   . rgls('significant dummies') = the remaining dummies
//     after testing
// ------------------------------------------------------------
// PRINTS: If the user has not given the argument 'noprint',
// the results of the regression and various diagnostics
// ------------------------------------------------------------
// Copyright: Eric Dubois 2002-2007
// http://grocer.toolbox.free.fr/grocer.html
 
// set defaults
grocer_dropna=%f
grocer_prt=%t
grocer_nargin=length(varargin)
grocer_saturating=%f
for grocer_i=grocer_nargin:-1:1
   grocer_argi=varargin(grocer_i)
   if typeof(grocer_argi) == 'string' then
      grocer_argi=strsubst(grocer_argi,' ','')
      if grocer_argi == 'noprint' then
         grocer_prt=%f
         varargin(grocer_i)=null()
      elseif grocer_argi == 'dropna' then
         grocer_dropna=%t
         varargin(grocer_i)=null()
      elseif part(grocer_argi,1:8) == 'saturate' then
         grocer_saturating=%t
         varargin(grocer_i)=null()
         grocer_ind_leftpar=strindex(grocer_argi,'(')
         if ~isempty(grocer_ind_leftpar) then
            grocer_ind_rightpar=strindex(grocer_argi,')')
            execstr('grocer_alphasatur='+part(grocer_argi,grocer_ind_leftpar(1):grocer_ind_rightpar(1)))
         end
      end
   end
end
 
[y,namey,x,namexos,prests,boundsvarb,nonna]=...
explouniv(grocer_namey0,varargin,[],['endogenous';'exogenous'],%t,grocer_dropna)
 
// provides the results from the regression of the vector y
// on the vector x
if grocer_saturating then
    nobs=size(y,2)
    if ~exists('grocer_alphasatur','local') then
       grocer_alphasatur=1/nobs
    end
    [z,dummies]=indicator_saturation1(y,x,grocer_alphasatur,gls1)
    x=[x,z]
end
 
rgls=gls1(omega,y,x)
 
// saves the names, the bounds if the regression involves ts
rgls(1)($+1) = 'prests'
rgls(1)($+1) = 'namex'
rgls(1)($+1) = 'namey'
rgls(1)($+1) = 'dropna'
rgls('prests')=prests
rgls('namex')=namexos
rgls('namey')=namey
rgls('dropna')=grocer_dropna
 
if prests then
   rgls(1)($+1) = 'bounds'
   rgls('bounds')=boundsvarb
end
 
if grocer_dropna then
   rgls(1)($+1)='nonna'
   rgls('nonna')=nonna
end
 
if grocer_saturating then
   rgls('meth')='saturated gls'
 
   rgls(1)($+1)='saturation significance level'
   rgls('saturation significance level')=grocer_alphasatur
 
   rgls(1)($+1)='significant dummies'
 
   if isempty(dummies) then
      rgls('significant dummies')='none'
   else
      if prests then
         [grocer_bnum,fq]=date2num_fq(boundsvarb(1))
         grocer_bnum=grocer_bnum:date2num(boundsvarb(2))
         for i=2:size(boundsvarb,1)/2
            grocer_bnum=[grocer_bnum , date2num(boundsvarb(2*i-1)):date2num(boundsvarb(2*i)) ]
         end
         grocer_datedum=num2date(grocer_bnum(dummies),fq)
         name_dummies='dum_'+grocer_datedum(:)
         rgls('significant dummies')=strcat(name_dummies,' - ')
         rgls('namex')=[namexos ; name_dummies]
      else
         rgls('significant dummies')='at obs '+strcat(dummies,' - ')
      end
   end
end
 
if grocer_prt then
// the user has not entered 'noprint' as an argument
// a command to activate if foutput has been previously definded:
// prtuniv(rgls,foutput)
   prt_ols(rgls,%io(2))
   pltuniv(rgls,'all')
end
 
endfunction
