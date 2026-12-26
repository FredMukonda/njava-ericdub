function [b,sig2u,u,invXX,X] = olsar0(y,p,ic)

// This estimates AR model by OLS
//
//INPUTS
//y  Data(Tx1)
//p  lags
//ic enter a number if you want to include a constant in estimation

//OUTPUTS
//b      AR Coefficients (+ constant)
//sig2u  Residual variance
//u      Time Series of Residuals

T = size(y,1)-p;      //length of Time Series

Y = y(p+1:$,:);     //Cut Away first p lags

if nargin == 2
    X = [];    
else
    X = ones(T,1);
end

for i = 1:p
    Z = y(p+1-i:$-i);
    X = [X Z];
end

//Get OLS coefficients
[b,invXX] = ols0(Y,X)

//Get OLS residuals
u = Y-X*b;

//Get OLS variance covariance matrix
//dof is Total Sample-lags-Number of Regressors
sig2u   = (u'*u)/(T-size(b,1));

end

