function [b,sig2u,u,invXX,X] = olsar_df(y,p)

//James Morley
//Oct 2021

// This estimates an an AR model in Dickey Fuller form
// w/o a constant

//INPUTS
//y  Data(TxN)
//p  lags

//OUTPUTS
//b      Slope coefficients
//sig2u  Residual variance
//u      Time Series of Residuals

T = size(y,1)-p;      //length of Time Series

Y = y(p+1:$,:);     //Cut Away first p lags


//Put in first lag on LHS
X = y(p:$-1,:);

Y = Y(2:$,:); X=X(2:$,:);


//Now do second difference

dy = diff(y);
for i = 1:p-1
    Z = dy(p+1-i:$-i,:);
    X = [X Z];
end


//Get OLS coefficients
[b,invXX] = ols0(Y,X)

//Get OLS residuals
u = Y-X*b;

//Get OLS variance covariance matrix
//dof is Total Sample-lags-Number of Regressors
sig2u   = (u'*u)/(T-size(b,1));

endfunction

