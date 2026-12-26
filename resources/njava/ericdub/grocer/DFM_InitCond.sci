function [A,C,Q,R,initZ,initV,pC,ppC,idx_const,idx_notransf] = DFM_InitCond(xNaN,r,p,blocks,transf,constraints,n_notransf,i_idio,pC,ppC)

// PURPOSE: sets initial conditions for the estimation of a
// dynamic factor model with:
// y_t   = Z * a_t + eps_t, var(eps_t) = R
// a_t+1 = T * a_t + u_t, var(u_t) = Q
// ------------------------------------------------------------
// INPUT:
// * xNaN = a (n x k) matrix, the series expressed at the
//   highest frequency
// * r =  a (nb_blocks x 1) vector, the # of factors for each
//     block of variables
// * p = number of lags
// * transf = a list of vectors, with i-th element:
//           -  [] if the series does only depend on the 
//              factors at the same date
//           - a (1 x k) vector, mapping the factors into the
//             considered series
// * n_notransf = size of non constarined variables (highest
//   frequency)
// ------------------------------------------------------------
// OUTPUT:
// * 
// ------------------------------------------------------------
// Copyright Eric Dubois 2025
// http://grocer.toolbox.free.fr/grocer.html
// adapted from:
// Bańbura, M., and Modugno, M. (2014). “Maximum likelihood 
// estimation of factor models on datasets with arbitrary pattern of 
// missing data”, Journal of Applied Econometrics, 29(11), 133–160
// and:
// Delle Chiaie, S., Ferrara, L., and Giannone, D. 
// (2022). “Common factors of commodity prices”, Journal of Applied 
// Econometrics, 37(3), 461–476 

n_b =size(blocks,2);

// replace missing values with a after removing leading and closing zeros
[xBal,indNaN] = remNaNs_spline(xNaN,2,3);
[T,N] = size(xBal);
nQ=N-n_notransf

xNaN = xBal;
xNaN(indNaN)=%nan;
C = [];
A = [];
Q = [];
initV = [];

res = xBal;
resNaN = xNaN;
indNaN(1:pC-1,:) = %t;

for i = 1:n_b
   r_i = r(i);
   //--------------------------------------------------------------------------
   // Observation equation
   //--------------------------------------------------------------------------
   C_i = zeros(N,r_i*ppC);
   idx_i = find(blocks(:,i) ~= 0);
   idx_im=idx_i(idx_i <= n_notransf)
   n_idx_im=size(idx_im,2)
   idx_iq=idx_i(idx_i > n_notransf)
   [v0,d0]=spec(cov(res(:,idx_im)))
   v=v0(:,$:-1:$-r_i+1)
   if v == 1 then
      // Relevant for local factors that load on only 2 variables 
      v = 0.99;
   end

   C_i(idx_im,1:r_i) = v;
   f = res(:,idx_im) *v;
   F = [];
   for kk = 0:max(p+1,pC)-1
      F = [F,f(pC-kk:$-kk,:)];
   end
   q_i = q .*. zeros(r_i,1);
   ff = F(:,1:r_i*pC);
   for j = idx_iq
      transf_j=transf(j-n_notransf)
      n_transf=size(transf_j,2)
      Rcon_j = constraints(j-n_notransf) .*. eye(r_i,r_i);
      xx_j = resNaN(pC:$,j);
      if sum(~isnan(xx_j)) < size(ff,2)+2 then
         xx_j = res(pC:$,j);
      end
      ff_j = ff(~isnan(xx_j),:);
      xx_j = xx_j(~isnan(xx_j));
      iff_j = inv(ff_j'*ff_j);
      Cc = iff_j*ff_j' * xx_j;
//      Cc =Cc - iff_j*Rcon_j'*inv(Rcon_j*iff_j*Rcon_j')*(Rcon_j*Cc-q_i);
      Cc =Cc - iff_j*Rcon_j'*inv(Rcon_j*iff_j*Rcon_j')*Rcon_j*Cc;
      C_i(j,1:pC*r_i) = Cc';
   end
   ff = [zeros(pC-1,pC*r_i);ff];
   res = res-ff*C_i';
   resNaN = res;
   resNaN(indNaN) = %nan;
   C = [C,C_i];

   //--------------------------------------------------------------------------
   // Transition equation
   //--------------------------------------------------------------------------
   z = F(:,1:r_i);
   Z = F(:,r_i+1:r_i*(p+1));
   A_i = zeros(r_i*ppC,r_i*ppC);
   A_temp = inv(Z'*Z)*Z'*z;
   A_i(1:r_i,1:r_i*p) = A_temp';
   A_i(r_i+1:$,1:r_i*(ppC-1)) = eye(r_i*(ppC-1),r_i*(ppC-1));

   Q_i = zeros(ppC*r_i,ppC*r_i);
   e = z-Z*A_temp;    // VAR residuals
   Q_i(1:r_i,1:r_i) = cov(e);    // VAR covariance matrix

   initV_i = matrix(inv(eye((r_i*ppC)^2,(r_i*ppC)^2)-A_i .*. A_i)*Q_i(:),r_i*ppC,r_i*ppC);

   A = blockdiag(A,A_i);
   Q = blockdiag(Q,Q_i);
   initV = blockdiag(initV,initV_i);
end

R = diag(nanvar(resNaN));

eyeN = eye(N,N);
eyeN(:,~i_idio) = [];
// Initial conditions
C = [C,eyeN];

ii_idio = find(i_idio ~= 0);
n_idio = size(ii_idio,'*');
BM = zeros(n_idio,n_idio);
SM = zeros(n_idio,n_idio);
for i = 1:n_idio
   R(ii_idio(i),ii_idio(i)) = 0.0001;

   res_i = resNaN(:,ii_idio(i));
   // number of leading zeros
   leadZero =max( find( (1:T)' == cumsum(isnan(res_i)) ) );
   endZero = max( find( (1:T)' == cumsum(isnan(res_i($:-1:1))) ) );
   res_i = res(:,ii_idio(i));
   if ~isempty(endZero) then
      res_i($-endZero+1:$) = [];
   end
   if ~isempty(leadZero) then
      res_i(1:leadZero) = [];
   end

   BM(i,i) = inv((res_i(1:$-1))' * res_i(1:$-1)) * (res_i(1:$-1))' * res_i(2:$,:);
   SM(i,i) = variance(res_i(2:$) - res_i(1:$-1)*BM(i,i));
end
A = blockdiag(A,BM);
Q = blockdiag(Q,SM);

initViM = [];
if n_idio <> 0 then
   initViM = diag(1 ./ diag(eye(size(BM,1),size(BM,1))-BM .^2)) .* SM;
end
initV = blockdiag(initV,initViM);


Rdiag = diag(R);
ind_const=0
sig_e=zeros(nQ,1)
Cj=[]
for j=1:nQ
    transf_j=transf(j)
    n_transf=size(transf_j,2)
    Cj=[[Cj , zeros(size(Cj,1),n_transf)]; [zeros(1,size(Cj,2)), transf_j]]
    //C = [C,[zeros(NM,5*nQ) ;eye(nQ,nQ) .*. [1,2,3,2,1]]];
    sig_e(j) = Rdiag(j+n_notransf)/sum(transf_j .^ 2);
    Rdiag(j+n_notransf)=1e-04
    SQ_j = 0.99*sig_e(j)*[1 , zeros(1,n_transf-1) ; zeros(n_transf-1,n_transf)];
    BQ_j=[0.1 ,zeros(1,n_transf-1);eye(n_transf-1,n_transf-1),zeros(n_transf-1,1)]
    Q = blockdiag(Q,SQ_j);
    A = blockdiag(A,BQ_j)
    initV = blockdiag(initV,matrix(inv(eye(n_transf^2,n_transf^2)-(BQ_j .*. BQ_j))*SQ_j(:),n_transf,n_transf));
    
end

C=[C , [zeros(n_notransf,size(Cj,2)) ;Cj]]
R = diag(Rdiag);

// Initial conditions
initZ = zeros(size(A,1),1);

endfunction
