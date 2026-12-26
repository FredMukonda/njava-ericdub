function [Sig_mat, inv_Sig_mat, det_inv_Sig_mat,dSig_mat]= MSVAR_Vec_Cov_deriv(param,K,M,var_opt,M_V,n_x);
 
// PURPOSE: converts a vector of parameters conditionnal Var-Cov
// into matrices Sigma(S), (K,K)
// ------------------------------------------------------------
// INPUT:
// * param = a (np x 1) vector of aprameters
// * K = # of endogenous variables
// * M = # of states
// * v_opt = the option for the type of variance matrix
//   v_opt =1 ==> heteroscedastic version
//   v_opt =2 ==> Homoscedastic version
//   v_opt =3 ==> Full covariance matrix
// * M_V = 1 if there is no switching parameter, M if there are
//   switching parameters
// * n_x = # of exogenous switching variables
// ------------------------------------------------------------
// OUTPUT:
// * Sig_mat = the variance matrix of the residuals
// * inv_Sig_mat = the inverse of variance matrix
// * det_inv_Sig_mat = the determinant of the inverse of
//   variance matrix
// ------------------------------------------------------------
// Adapted to Scilab by Eric Dubois
// from Gauss library MSVarlib 2.0
// Copyright (C) 2004 by Benoit BELLONE.
// http://bellone.ensae.net
// All rights reserved
 
 
//==== returns a (K, K*M_V) Sigma(S(t)) matrix such as Sigma= (Sigma_1 ~....~Sigma_M_V) ====//
 
start= M*(M-1)+ n_x*M;
 
// original syntax
//if var_opt ==1 then
// Heteroscedastic version : Sigma(S(t))== diag(Sigma(S(t))) //
//   KK=K;
//elseif var_opt==2;
// Homoscedastic version : Sigam(S(t))== s(S(t))*eye(K) //
//   KK=1;
//else
// var_opt==3 : Full covariance matrix Sigma(S(t)) //
//   KK=K*(K+1)/2;
//end
// replaced by the one that follows and that avoids
// if then ... else ... end conditions

KK=(var_opt-1)*(3-var_opt)+K*(var_opt-2)*((var_opt-3)/2+(K+1)*(var_opt-1)/4)
 
Sig_mat=ones(K,K*M_V)
inv_Sig_mat=Sig_mat
det_inv_Sig_mat=ones(1,M_V)
c=param(start+1:start+KK*M_V);
M_aux=matrix(c,KK,M_V);
dSig_mat=zeros(K*KK,K*M_V)
 
if var_opt==3 then
//Full covariance matrix Sigma(S(t)) //

   for j=1:M_V;
      aux_j=M_aux(:,j);

      Sig_j0=zeros(K,K)
      for i=1:K
         Sig_j0(1:i,i)=aux_j(i*(i-1)/2+[1:i])
      end
      Sig_j=Sig_j0'*Sig_j0
      inv_Sig_j=inv(Sig_j);
      Sig_mat(:,K*(j-1)+1:K*j)=Sig_j
      inv_Sig_mat(:,K*(j-1)+1:K*j)=inv_Sig_j
      det_inv_Sig_mat(j)=1/det(Sig_j)
      for i=1:K
         for k=1:i
            dP=zeros(K,K)
            dP(k,i)=1
            dSig_mat(K*(i*(i-1)/2+k-1)+[1:K],(j-1)*K+[1:K])=dP'*Sig_j0+Sig_j0'*dP
         end
      end
   end
 
else //Diagonal covariance matrix Sigma(S(t)) //
   dSig_mat=zeros(K*KK,K*M_V)
   for j=1:M_V;
      aux_j=M_aux(:,j).^2;
      Sig_j=diag(aux_j)*eye(K,K)
      if KK == 1 then
         dSig_mat(:,K*(j-1)+1:K*j)=2*diag(M_aux(:,j))*eye(K,K)
      else
         for k=1:KK
            dSig_mat(K*(k-1)+k,M*(j-1)+k)=2*M_aux(k,j)
         end
      end
      inv_Sig_j=inv(Sig_j);
      Sig_mat(:,K*(j-1)+1:K*j)=Sig_j
      inv_Sig_mat(:,K*(j-1)+1:K*j)=inv_Sig_j
      det_inv_Sig_mat(j)=det(inv_Sig_j);
   end
end

endfunction
