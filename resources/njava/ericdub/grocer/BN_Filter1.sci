function [BN_cycle,res] = BN_Filter1(y,p,backcasting,delta)

// PURPOSE: Implements BN Filter given a signal-to-noise ratio,
// delta
// ------------------------------------------------------------
// INPUT:
// * y = a (N x 1) vector, the series to implement BN Filter
//   in first differences
// * p = a scalar, the # of lags of the AR part of the decomposition
// * backcasting = a boolean, whether to employ iterated backcasting
// * delta = a scalar, the signal to noise ratio
// ------------------------------------------------------------
// OUTPUT: 
// * BN_cycles = the estimated cycles
// * auxillary_output = Auxillary output (residuals, AR
//   coefficients, etc)
// ------------------------------------------------------------
// Copyright: Eric Dubois 2024
// http://dubois.ensae.net/grocer.html
// translated and adapted from a Matlab programm by: 
// Benjamin Wong and James Morley
// Updated 27 February 2024


// Calculate rho from delta
rho = -(1-sqrt(delta))/sqrt(delta);

//// Re-parameterise model and subtract second differences multiplied by sum of AR coefficients to fix delta
// Adjust the LHS variable on the regression to take note of this

if backcasting then
   augmented_y = backcast(y,p,delta); //Backcast data based on backcast given reversible process 
else
   augmented_y = [zeros(p+2,1);y];
end

// Get data matrix from untransformed model. Estimate without constant
X = augmented_y(p+2:$-1);
//Now do second difference
dy = diff(augmented_y);
for i = 1:p-1
    Z = dy(p+2-i:$-i);
    X = [X , Z];
end

//Get regressors, variance and lags of untransformed AR(p) to perform BN
//later. Estimate AR by least squares without constant
[junk1,sig2_ols,junk2,junk3,untransformed_X] = olsar0(augmented_y(3:$),p);

reparameterised_y = augmented_y(p+3:$) - rho*X(:,1);

// Calculate other preliminaries before estimation

// Create Data for transformed model to estimate
Y = reparameterised_y; 
X = X(:,2:$);
//Set other parameters for conjugate priors
A_prior = zeros(p-1,1);   //constant and (p-1) phi_stars coefficients 
// Uninformative prior on constant centered on zero
V_prior = diag(0.5*ones(1,p-1) ./ ((1:p-1).^2));

// Calculate Posteriors

V_post = ((V_prior\eye(p-1,p-1)) + (1/sig2_ols)*(X'*X))\eye(p-1,p-1);
A_post = V_post*((V_post\eye(p-1,p-1))*A_prior + (1/(sig2_ols) .*. X)'*Y);

//add rho back into the posterior of estimated parameters
A_post = [rho;A_post];
    
// Map the parameters in DF form back to AR form 
AR_parameters = zeros(p,1);

//last lag
AR_parameters($,1) = -A_post($,1);

for i = p-1:-1:2  //calculate up to AR(2) term
   AR_parameters(i,1) = -A_post(i,1)-sum(AR_parameters(i:$,1));
end
//Calculate AR(1) term
AR_parameters(1,1) = rho - sum(AR_parameters(2:$,1));

Delta_eta = (1/(1-rho))*(y-untransformed_X*AR_parameters);
varDeltaBNtrend = (1/(size(Delta_eta,1)))*Delta_eta'*Delta_eta;
 
// BN Decomposition Starts here
//Add current period in to incoporate current information set to do BN decomposition

if backcasting then
//start at time 1 in levels
   X = [untransformed_X(1:$,:);      
   [y($,1) , untransformed_X($,1:$-1)]];
else
   X = [untransformed_X(2:$,:);
   [y($,1) , untransformed_X($,1:$-1)]];
end    
    
Companion = [AR_parameters'; eye(p-1,p-1) zeros(p-1,1)];

bigeye = eye(p,p);

phi = -Companion*((bigeye-Companion)\eye(p,p));
BN_cycle = phi*X';
BN_cycle = BN_cycle(1,:)';

//auxillary_output=struct('AR_coeff',AR_parameters,'residuals',y-untransformed_X*AR_parameters,...
//'varDeltaBNtrend',varDeltaBNtrend);
res=tlist(['results';'AR_coeff';'residuals';'varDeltaBNtrend'],...
AR_parameters,y-untransformed_X*AR_parameters,varDeltaBNtrend)

endfunction
