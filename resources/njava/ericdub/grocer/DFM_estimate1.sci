function Res=DFM_estimate1(X,nb_factors,nb_lags,thresh,blocks,transf,i_idio,max_iter)
   
// PURPOSE: estimate a dynamic factor model:
// y_t = C*Z_t + e_t
// F_t = A*Z_{t-1} + v_t 
// with:
// - C a (k x (nb_factors x nb_lags)) matrix
// - A a ((nb_factors*nb_lags) x (nb_factors *nb_lags))
// - E(e_t) = 0 and V(e_t)= R
// - E(v) = 0 and V(v) = Q
// ------------------------------------------------------------
// INPUT:
// * X = a (T x k) matrix, the series 
// * nb_factors = a scalar, the number of estimated factors
// * nb_lags = a scalar, the number of lags of the AR process
//   estimated for the factors
// * thresh = the thehold used to stop the liklihood estimation
// * blocks = 
// * transf = a list of vectors, with i-th element:
//           -  [] if the series does onlt depend on the 
//              factors at the same date
//           - a (1 x k) vector, mapping the factors into the
//             considered series
// * i_idio = a (k x 1) vector collecting the ordrer of the AR
//   for the residuals of the state equations
// * max_iter = a number, the maximum # of iterations of the
//     EM process that are allowed
// ------------------------------------------------------------
// OUTPUT:
    // * res = a results tlist with:
    //   - res('meth') = 'DFM'
    //   - res('X') = the (N x k) matrix of raw data, converted if
    //     needed to the hightest frequencies using %nan 
    //   - res('X_est') = the (M x k) matrix of data used for
    //     estimation, derived from X by removing the raw that are
    //     fully %nan and standardizing the X columns
    //   - res('X_sm') = the (M x k) matrix of smoothed data
    //     fully %nan and standardizing the X columns
    //   - res('F') = the ((M-1) x nb_factors) matrix of smoothed
    //     factors
    //   - res('C') = (k x (nb_factors x nb_lags)) observation
    //     matrix
    //   - res('R') = (k x k) variance of the observation equation
    //     residuals
    //   - res('A') = (nb_factors x nb_lags) x (nb_factors x nb_lags))
    //     transition matrix
    //   - res('Q') = (nb_factors x nb_lags) x (nb_factors x nb_lags))
    //     transition equation residuals
    //   - res('Mx') = (1 x k) vector, collecting the means of the
    //     variables
    //   - res('Wx') = (1 x k) vector, collecting the standard
    //     deviations of the variables
    //   - res('Z_0') = ((nb_factors x nb_lags) x 1) vector, the
    //     initial value of the state variable
    //   - res('V_0) = ((nb_factors x nb_lags) x (nb_factors x nb_lags))
    //     initial value of covariance matrix
    //   - res('nb_factors') =  a scalar, the # of factors
    //   - res('nb_lags') =  a scalar, the # of lags of the AR
    //     process estimated for the factors
    //   - res('loglik') =  a scalar, the value of the log-likelihood
// ------------------------------------------------------------
// Copyright Eric Dubois 2025
// http://grocer.toolbox.free.fr/grocer.html

q = zeros(4,1);

transfo=list()
constraints= list()
pC=0
idx_notransf=[]
idx_transf=[]
for ind=1:length(transf)
   if isempty(transf(ind)) then
      idx_notransf=[idx_notransf , ind]
   else
      idx_transf=[idx_transf , ind]
      pC=max(pC,size(transf(ind),2))
      transf_j=transf(ind)
      n_transf=size(transf_j,'*')
      transfo($+1)=transf_j
      constraints($+1)=[transf_j(2:$)'/transf_j(1) , -eye(n_transf-1,n_transf-1)]
   end
end
ppC=max(nb_lags,pC)
Xo=[X(:,idx_notransf) , X(:,idx_transf)]
i_idio_o=[i_idio(idx_notransf) ; i_idio(idx_transf)]
n_notransf=size(idx_notransf,2)
[T,N] = size(Xo);
Mx = nanmean(Xo,1);
Wx = nanstdev(Xo,1);

xNaN = (Xo-ones(T,1) .*. Mx) ./ (ones(T,1) .*. Wx)
//--------------------------------------------------------------------------
// Initial Conditions
//--------------------------------------------------------------------------


// Remove leading and closing zeros
[A,C,Q,R,Z_0,V_0,pC,ppC] = DFM_InitCond(xNaN,nb_factors,nb_lags,blocks,transfo,constraints,n_notransf,i_idio,pC,ppC);

// some auxiliary variables for the iterations
previous_loglik = -%inf;
num_iter = 0;
LL = -%inf;
converged = 0;

// y for the estimation is WITH missing data
y = xNaN';


//--------------------------------------------------------------------------
//THE EM LOOP
//--------------------------------------------------------------------------

// The model can be written as
// y = C*Z + e;
// Z = A*Z(-1) + v
// where y is NxT, Z is (pr)xT, etc

// remove the leading and ending nans for the estimation
y_est = remNaNs_spline(xNaN,3,3)';

while num_iter < max_iter & ~converged
   [C_new,R_new,A_new,Q_new,Z_0,V_0,loglik] = DFM_EMstep(y_est,A,C,Q,R,Z_0,V_0,nb_factors,nb_lags,constraints,i_idio,blocks,pC,ppC,n_notransf);
   C = C_new;
   R = R_new;
   A = A_new;
   Q = Q_new;
   // Checking convergence
   if num_iter > 2 then
      [converged,decrease_i] = DFM_em_converged(loglik,previous_loglik,thresh,1);
      decrease(1,num_iter+1) = matrix(decrease_i,1,-1)
   end

   LL = [LL,loglik];
   previous_loglik = loglik;
   num_iter = num_iter+1;

   if pmodulo(num_iter,50)==0 then
      disp("Running the " + string(num_iter) + "th iteration")
   end
end

Zsmooth =(DFM_runKF(y_est,A,C,Q,R,Z_0,V_0))';
x_sm0 = repmat(Wx,T,1).*(Zsmooth(2:$,:)*C')+repmat(Mx,T,1);
x_sm=x_sm0
x_sm(:,idx_notransf)=x_sm0(:,1:n_notransf)
x_sm(:,idx_transf)=x_sm0(:,n_notransf+1:$)

Res=tlist(['results';'meth';'factors';'X';'X_est';'idx_notransf';'idx_transf'; 'X_sm';'F';'C';'R';'A';'Q';'Mx';'Wx';'Z_0';'V_0';'nb_factors';'nb_lags';'loglik'], 'DFM',Zsmooth(2:$,1:nb_factors),X,y_est',idx_notransf,idx_transf,x_sm,Zsmooth(2:$,:),C,R,A,Q,Mx,Wx,Z_0,V_0,nb_factors,nb_lags,loglik)


endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
