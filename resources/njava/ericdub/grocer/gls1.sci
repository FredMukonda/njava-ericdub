function rgls=gls1(omega,y,x)

// PURPOSE: generalized least-squares regression when variables
// looks like in the textbook
// ------------------------------------------------------------
// INPUT:
// * omega = a (nobs x nobs) variance matrix
// * y = dependent variable vector (nobs x 1)
// * x = independent variables matrix (nobs x nvar)
// ------------------------------------------------------------
// OUTPUT:
// rgls = a tlist with
//   . rgls('meth')  = 'gls'
//   . rgls('y')     = y data vector
//   . rgls('x')     = x data matrix
//   . rgls('nobs')  = nobs
//   . rgls('nvar')  = nvars
//   . rgls('beta')  = bhat
//   . rgls('yhat')  = yhat
//   . rgls('resid') = residuals
//   . rgls('vcovar') = estimated variance-covariance matrix of
//     beta
//   . rgls('sigu')  = sum of squared residuals
//   . rgls('sige')  = estimated variance of the residuals
//   . rgls('ser')  = standard error of the regression
//   . rgls('tstat') = t-stats
//   . rgls('pvalue') = pvalue of the betas
//   . rgls('dw')    = Durbin-Watson Statistic
//   . rgls('condindex') = multicolinearity cond index
//   . rgls('prescte') = boolean indicating the presence or
//     absence of a constant in the generalized regression
//   . rgls('llike') = the log-likelihood
//   - rgls('aic')= the Akaike information criterion
//   - rgls('bic')= the Schwarz information criterion
//   - rgls('hq')= the Hannan-Quinn information criterion
//   . rgls('rsqr')  = rsquared
//   . rgls('rbar')  = rbar-squared
//   . rgls('f')    = F-stat for the nullity of coefficients
//     other than the constant
//   . rgls('pvaluef') = its significance level
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html
    
nobs2=size(y,1)
[nobs,nvar] = size(x);
if nobs~=nobs2 then
  error('x and y must have same # obs in gls2');
end
if nvar >= nobs then
   error('too many exogenous variables')
end
 
P=chol(omega)'
iP=inv(P)
iPX=iP*x

[xpxi,xpxixp]=invxpx(iPX)
bhat=xpxixp*iP*y
yhat = x*bhat
resid = y-yhat
sigu =sum((iP*resid) .^2)
sige= sigu/(nobs-nvar)
ser=sqrt(sige)
vcovar=sige*xpxi
tstat = bhat ./ sqrt(diag(vcovar))
ym = y-mean0(y);
ediff = resid(2:nobs)-resid(1:nobs-1)
dw = ediff'*ediff/sum(resid .^2) // durbin-watson
 
df=nobs-nvar
pvalue=ones(nvar,1)
for i=1:nvar
   pvalue(i)=(1-cdft("PQ",abs(tstat(i)),df))*2
end
 
condindex=bkwols(x)
 
prescte=%f
 
llike=-0.5*nobs*(log(2*%pi)+log(sigu/nobs)+1)-0.5*log(det(omega))
aic=log(sigu/nobs)+nvar*2/nobs
bic=log(sigu/nobs)+nvar*log(nobs)/nobs
hq=log(sigu/nobs)+nvar*2*log(log(nobs))/nobs
 
rgls = tlist(['results';'meth';'y';'x';'nobs';'nvar';'beta';'yhat'; 'resid';'vcovar';'sige';'sigu';'ser';'tstat';'pvalue';'dw';'condindex'; 'prescte';'llike';'aic';'bic';'hq']...
,'gls',y,x,nobs,nvar,bhat,yhat,resid,vcovar,sige,sigu,ser,tstat,...
pvalue,dw,condindex,prescte,llike,aic,bic,hq)
  
endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
