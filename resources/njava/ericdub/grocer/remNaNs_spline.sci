function [X,indNaN]=remNaNs_spline(X,method,k)

// PURPOSE: fills missing values (%nan) in an matrix using
// ------------------------------------------------------------
// INPUT:
// * X = a (T x m) matrix of values, data in columns 
// * method = a scalar, the way Na are filled:
//           - 1 : replace all the missing values with a
//                 digital filter of order 2*k+1 for the numerator
//           - 2 : Replaces missing values after removing
//                 trailing and leading %nan values (a row is 
//                 'missing' if >80% is NaN)
//           - 3 : only remove rows with leading and closing
//                 %nan
//           - 4 : Replaces missing values after removing
//                 trailing and leading %nan (a row is 
//                 'missing' if all values are  NaN)
// * k = n integer, that controls the rational transfer function
//      argument's numerator (the denominator is set to 1). More
//      specifically, the numerator of the filter takes the form: 
//      ones(2*k+1,1)./[1;1/z;...;1/z^k]/(2*k+1)
// ------------------------------------------------------------
// OUTPUT:
// *  X = the (T x k) matrix of values, with NA values repplaced
// *  indNaN = a (T x k) matrix, A matrix indicating the
//             location for missing values 
// ------------------------------------------------------------
// Copyright Eric Dubois 2025
// http://grocer.toolbox.free.fr/grocer.html
// Code from Bańbura, M., and Modugno, M. (2014). “Maximum
// likelihood estimation of factor models on datasets with
// arbitrary pattern of missing data”, Journal of Applied
// Econometrics, 29(11), 133–160

[T,N] = size(X);
indNaN = isnan(X);

select method
case 1 then
    // replace all the missing values
   for i = 1:N
      x = X(:,i);
      x(indNaN(:,i))=nanmedian(x);
      x_MA =filter(ones(2*k+1,1)/(2*k+1),1,[x(1)*ones(k,1);x;x($)*ones(k,1)]);
      x_MA=x_MA(2*k+1:$);
      x(indNaN(:,i))=x_MA(indNaN(:,i));
      X(:,i) = x;
   end

case 2 then
   // replace missing values with a smoothing filter after removing leading and closing %nan
   rem1 = sum(indNaN,2)>N*0.8;
   nanLead = (cumsum(rem1)==(1:T)');
   nanEnd =(cumsum(rem1($:-1:1))==(1:T)');
   nanEnd = nanEnd($:-1:1);
   nanLE = nanLead | nanEnd;
   X(nanLE,:) = [];
   indNaN = isnan(X);
   for i = 1:N
      x = X(:,i);
      isnanx = isnan(x);
      t1 = min(find(~isnanx));
      t2 = max(find(~isnanx));
      x(t1:t2) = interp1(find(~isnanx)',x(~isnanx),t1:t2)';
      isnanx = isnan(x);
      x(isnanx)=median(x(~isnanx));
      x_MA = filter (ones(2*k+1,1)/(2*k+1),1,[x(1)*ones(k,1);x;x($)*ones(k,1)]);
      x_MA=x_MA(2*k+1:$);
      x(isnanx)=x_MA(isnanx);
      X(:,i) = x;
   end

case 3 then
   // only remove rows with leading and closing zeros
   rem1 = sum(indNaN,2)==N;
   nanLead=(cumsum(rem1)==(1:T)');
   nanEnd=(cumsum(rem1($    :-1:1))==(1:T)')
   nanEnd = nanEnd($:-1:1);
   nanLE = nanLead | nanEnd;
   X(nanLE,:) = [];
   indNaN = isnan(X);

case 4 then
   //replace missing values  
   for i = 1:N
      x = X(:,i);
      isnanx = isnan(x);
      t1 = min(find(~isnanx));
      t2=max(find(~isnanx));
      x(t1:t2) =interp1(find(~isnanx),x(~isnanx),(t1:t2)');
      isnanx = isnan(x);
      x(isnanx)=nanmedian(x);
      x_MA = filter (ones(2*k+1,1)/(2*k+1),1,[x(1)*ones(k,1);x;x($)*ones(k,1)]);
      x_MA=x_MA(2*k+1:$);
      x(isnanx)=x_MA(isnanx);
      X(:,i) = x;
   end
end

endfunction
