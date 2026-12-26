function [Likv,grad,ind] = MSVAR_likfcn(param,ind);
 
//function [Likv,grad,ind,PROB_DD1,PROB_ST1,PR_VAL1,eta,d_eta_p,d_PROB_DD_p1,d_PROB_ST1,dlog_PR_VAL1] = MSVAR_likfcn(param,ind);
// PURPOSE: calculates the log-likelihood of a MS-VAR model and
// its derivative with respect to the -unconstrainted-
// parameters
// ------------------------------------------------------------
// INPUT:
// * param = a (n x1) vector of values for the parameters
// * ind = a flag for optim
// ------------------------------------------------------------
// OUTPUT:
// * LIKV = the calculated log-likelihood
// * g = the corresponding gradient
// * ind = the output value of flag for optim
// ------------------------------------------------------------
// Adapted to Scilab by Eric Dubois
// from Gauss library MSVarlib 2.0
// Copyright (C) 2004 by Benoit BELLONE.  All rights reserved
 
// transform the unconstrainted parameters (from -inf to +inf)
// to their constrained counterpart: probabilities should lie
// between 0 and 1
//parametr=MSVAR_Constraint(param);
 
n_x=size(x_mat,2)
n_z=size(z_mat,2)
M=grocer_MS_M
M_V=grocer_MS_M_V
if grocer_MS_M_V==1 then
   grocer_MS_MlikeMV=ones(1,grocer_MS_M)
else
   grocer_MS_MlikeMV=1
end
T=grocer_MS_T
K=grocer_MS_K
KK=(grocer_MS_var_opt-1)*(3-grocer_MS_var_opt)+K*(grocer_MS_var_opt-2)*((grocer_MS_var_opt-3)/2+(K+1)*(grocer_MS_var_opt-1)/4)
nparam=size(param,1)

[PR_TR,PROB_ST,dPR_TR,dPR_ergodic]=MSVAR_Vec_Prob_deriv(param,M);
 
// Extracts the beta matrix (n_x,K*M)  from the vector of
// parameters
// if the beta vector is empty, then set it to 0
// (to deal with the new beahviour introduced in Scilab 6.0:
//  x+[]=[] instead of x+[]=x)
if n_x == 0 then
   beta_mat=[]
else
   beta_mat= MSVAR_Vec_Beta(param,K,M,n_x);
end
 
// Extracts the Sigma covariance matrix (K,K*M) from the
// vector of parameters
[var_mat,inv_var_mat,det_inv_var_mat,dSig_mat]= MSVAR_Vec_Cov_deriv(param,K,M,grocer_MS_var_opt,M_V,n_x);  

// Extracts the delta matrix (n_z,K*M) from the vector of
// parameters
// if the delta vector is empty, then set it to 0
// (to deal with the new behaviour introduced in Scilab 6.0:
//  x+[]=[] instaed of x+[]=x)
if n_z == 0 then
   delta_mat=[]
else
   delta_mat=param($-n_z+1:$,:);
end

//==============================Some information about the intermediate constrained output ==============================
//
// PR_TR (_M,_M), matrix of transition probability (pij)
// PR_ergodic(_M,1), vector of ergodic probabilities (pj)
// beta_mat(_n_x,grocer_MS_K*_M), matrix of conditional regressor (beta(s)(k,j))
// delta_mat(_n_z,grocer_MS_K*M), matrix of unconditional regressor (delta(k,j))
// var_mat (grocer_MS_K,grocer_MS_K*_M) covariance matrix of conditional residuals
// inv_var_mat  (grocer_MS_K,grocer_MS_K*_M) inverse of the covariance matrix of conditional residuals
// det_inv_var_mat  (1,_M) determinant of  the inverse of the covariance matrix of conditional residuals
 
//======================================================================================================================
 
 
PR=ones(T,1);
PR_STT= ones(T,M);
PR_STL= PR_STT;
y_hat=ones(T,K);

X=[x_mat , z_mat]
Mu=[x_mat , z_mat]*[beta_mat ; (ones(1,M) .*. delta_mat)];
y=ones(1,M) .*. y_mat;
Res=y - Mu

// grocer_MS_likeMV is equal to 1 if M_V ==1 and to
// ones(1,M) if M_V~=1
Sig=grocer_MS_MlikeMV .*. inv_var_mat;
Det_Sig=(grocer_MS_MlikeMV .*. det_inv_var_mat)';
eta=zeros(M,1)
etamin=sqrt(%eps)*ones(M,1)
start_sig= M*(M-1)+ n_x*M;

d_eta_p=zeros(nparam,M)
d_PROB_DD_p=zeros(M,nparam)
d_PROB_DD_aux=zeros(M,nparam)

d_PROB_ST=zeros(nparam,M)
d_PROB_ST(1:M*(M-1),:)=matrix(dPR_ergodic,M,M*(M-1))'

grad=zeros(nparam,1)
 
for temps=1:T

   if grocer_MS_M_V == 1 then
      for i=1:M
         M_aux=Res(temps+[0:(K-1)]*T,i)
         eta(i)=(1/sqrt(2*%pi))^(K)*sqrt(Det_Sig(i)) * exp(-0.5*M_aux'*Sig(:,1+(i-1)*K:i*K)*M_aux);
         d_eta_p([M*(M-1)+[(i-1)*n_x+1:i*n_x] ,nparam-n_z+1:nparam],i)=X(temps+[0:(K-1)]*T,:)'*Sig(:,1+(i-1)*K:i*K)*M_aux*eta(i)
      end
   else
      for i=1:M
         M_aux=Res(temps+[0:(K-1)]*T,i)
         Sigi_M_aux=Sig(:,1+(i-1)*K:i*K)*M_aux
         eta(i)=(1/sqrt(2*%pi))^(K)*sqrt(Det_Sig(i)) * exp(-0.5*M_aux'*Sigi_M_aux);
         for k=1:KK
             dSig_ik=dSig_mat(K*(k-1)+[1:K],(i-1)*K+1:i*K)  
             d_eta_p(start_sig+KK*(i-1)+k,i)=0.5*eta(i)*(-trace(Sig(:,1+(i-1)*K:i*K)*dSig_ik)...
                                           +Sigi_M_aux'*dSig_ik*Sigi_M_aux)
         end
         d_eta_p([M*(M-1)+[(i-1)*n_x+1:i*n_x] , nparam-n_z+1:nparam],i)=...
            X(temps+[0:(K-1)]*T,:)'*Sig(:,1+(i-1)*K:i*K)*M_aux*eta(i)
      end       
   end
   eta=max([real(eta) etamin],'c')

   PROB_DD = PR_TR * PROB_ST;
   d_PROB_DD_aux(:,1:M*(M-1))=dPR_TR*(eye(M*(M-1),M*(M-1)) .*. PROB_ST)
   d_PROB_DD_p=PR_TR * d_PROB_ST'+d_PROB_DD_aux;
   PR_STL(temps,:)=PROB_DD';       // Probability: P(S(t)=i,Y(t)|I(t-1))=PR_STL
 
   PR_VL = eta .* PROB_DD 
   PR_VAL =  sum(PR_VL,'r');       // Probability: PR_VAL = P(Y(t)|I(t-1))

   PROB_ST = PR_VL/PR_VAL;    // Probability: PROB_ST = P(S(t)=i|I(t))

   dlog_PR_VAL=(d_eta_p*PROB_DD+d_PROB_DD_p'*eta)/PR_VAL;
   d_PROB_ST=(d_eta_p .* (ones(nparam,1).*.PROB_DD')+(ones(nparam,1).*.eta') .* d_PROB_DD_p')/PR_VAL...
              -dlog_PR_VAL*PROB_ST';
   grad=grad-dlog_PR_VAL;
//   if temps == 2 then
//       PROB_DD1=PROB_DD
//       d_PROB_DD_p1=d_PROB_DD_p
//       d_PROB_ST1=d_PROB_ST
//       PROB_ST1=PROB_ST
//       dlog_PR_VAL1=dlog_PR_VAL
//       PR_VAL1=PR_VAL
//   end
//                                                        
 
   PR(temps,:)=PR_VAL;
   PR_STT(temps,:)=PROB_ST';
   y_hat(temps,:)= PR_STT(temps,:)*(matrix(Mu(temps+[0:(K-1)]*T,:),K,M)'); // Simulated series
end
 
resid = matrix(y_mat,T,K) - y_hat;     // Residual
 
Likv= real(-sum(log(PR)));
//       pause
endfunction
