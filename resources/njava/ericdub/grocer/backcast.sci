function augmented_y = backcast(y,p,delta)

// PURPOSE: Calculates forecasts p periods out of sample and
// p+2 backcast observations based on reversibility 
// ------------------------------------------------------------
// INPUT:
// * y = a (N x 1) vector, the series to implement BN Filter
//   in first differences
// * p = a scalar, the # of lags of the AR part of the decomposition
// * delta = a scalar, the signal to noise ratio
// ------------------------------------------------------------
// OUTPUT: 
// * augmented_y = a (N+2*p+4) vector of data with backcast
//   observations based on reverisble process
// ------------------------------------------------------------
// Copyright: Eric Dubois 2024
// http://dubois.ensae.net/grocer.html
// translated and adapted from a Matlab programm by: 
// Benjamin Wong and James Morley
// Updated 27 February 2024

// Calculate rho from delta
rho = -(1-sqrt(delta))/sqrt(delta);

//// Reverse time series
y_flip = y($:-1:1);


// Re-parameterise model and subtract second differences multiplied by sum of AR coefficients to fix delta
// Adjust the LHS variable on the regression to take note of this

//Backcast data with mean 0
augmented_y = [zeros(p+2,1);y;zeros(p+2,1)];
augmented_y_iter = [ones(augmented_y), augmented_y];

iter = 2;

while iter < 100 & abs(mean(augmented_y_iter(1:p+2,iter)-augmented_y_iter(1:p+2,iter-1))) > 0.000001*stdev(y)

   augmented_y_flip = augmented_y($:-1:1);

   // Get data matrix from untransformed model. Estimate without constant
   [junk1,junk2,junk3,junk4,X] = olsar_df(augmented_y(2:p+2+size(y,1),:),p);
   [junk1,junk2,junk3,junk4,X_flip] = olsar_df(augmented_y_flip(2:p+2+length(y),:),p);

   //Get regressors, variance and lags of untransformed AR(p) to perform BN
   //later. Estimate AR by least squares without constant
   [junk1,sig2_ols,junk2,junk3,untransformed_X] = olsar0([augmented_y(3:p+2);y],p);
   [junk1,junk2,junk3,junk4,untransformed_X_flip] = olsar0([augmented_y_flip(3:p+2);y_flip],p);

   reparameterised_y = augmented_y(p+3:p+2+length(y)) - rho*X(:,1);
   reparameterised_y_flip = augmented_y_flip(p+3:p+2+length(y)) - rho*X_flip(:,1);

   // Calculate other preliminaries before estimation

   // Create Data for transformed model to estimate
   Y = reparameterised_y;
   X = X(:,2:$);
   Y_flip = reparameterised_y_flip; 
   X_flip = X_flip(:,2:$);
   //Set other parameters for conjugate priors
   A_prior = zeros(p-1,1);   //constant and (p-1) phi_stars coefficients 
   // Uninformative prior on constant centered on zero
   V_prior = diag(repmat(0.5,1,p-1)./((1:p-1).^2));

   // Calculate Posteriors

   V_post = ((V_prior\eye(p-1,p-1)) + (1/sig2_ols)*(X'*X))\eye(p-1,p-1);
   A_post = V_post*((V_post\eye(p-1,p-1))*A_prior + (1/(sig2_ols) .*. X)'*Y);

   //add rho back into the posterior of estimated parameters
   A_post = [rho;A_post];
    
   // Map the parameters in DF form back to AR form 
   AR_parameters = zeros(p,1);

   // last lag
   AR_parameters($,1) = -A_post($,1);

   for i = p-1:-1:2  //calculate up to AR(2) term
      AR_parameters(i,1) = -A_post(i,1)-sum(AR_parameters(i:$,1));
   end
   //Calculate AR(1) term
   AR_parameters(1,1) = rho - sum(AR_parameters(2:$,1));



   // p out of sample forecasts here
   //Add current period in to incoporate current information set to do BN decomposition

   X = [untransformed_X(2:$,:);  [y($,1) , untransformed_X($,1:$-1)]];

   X_flip = [untransformed_X_flip(2:$,:); [y_flip($,1) untransformed_X_flip($,1:$-1)]];

   Companion = [AR_parameters';[eye(p-1,p-1) , zeros((p-1),1)]];       

   j = 1;
   while j < p+3
      X_j = (Companion^j)*X($,:)';
      augmented_y(p+2+length(y)+j) = X_j(1,:)';
      j = j+1;
   end

   j = 1;
   while j < p+3
      X_j = (Companion^j)*X_flip($,:)';
      augmented_y_flip(p+2+length(y)+j) = X_j(1,:)';
      j = j+1;
   end

   augmented_y(1:p+2) = augmented_y_flip(p+2+length(y)+p+2:-1:p+2+length(y)+1);

   augmented_y_iter = [augmented_y_iter, augmented_y];
    
   iter = iter + 1;    
end
augmented_y = augmented_y(1:p+2+length(y));
    

endfunction
