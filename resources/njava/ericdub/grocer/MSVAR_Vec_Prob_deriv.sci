function [PR_TR,PR_ergodic,dPR_TR,dPR_ergodic] = MSVAR_Vec_Prob_deriv(param,M);
 
// PURPOSE: extract the transition probabilities from the
// vector of parameters
// ------------------------------------------------------------
// INPUT:
// * param = a (np x 1) vector of aprameters
// * M = # of states
// ------------------------------------------------------------
// OUTPUT:
// * PR_TR = the (M x M) matrix of transition probabilities
// ------------------------------------------------------------
// Adapted to Scilab by Eric Dubois
// from Gauss library MSVarlib 2.0
// Copyright (C) 2004 by Benoit BELLONE.  All rights reserved
 
 
A=param(1:M*(M-1),1)
Aux_p=matrix(A,M,M-1)';
B=min(real(exp(Aux_p)),1E6);
Sum_B=ones(1,M)+sum(B,1); // sumc(B)'
aux_p=B ./ (ones(M-1,1) .*. Sum_B)

PR_TR=[aux_p ; (ones(1,M)-sum(aux_p,'r'))]
 
A = [(eye(M,M)-PR_TR) ; ones(1,M)]
EN=[zeros(M,1);1]
inv_Ap_A= pinv(A'*A)
PR_ergodic = inv_Ap_A*A'*EN

dPR_TR=zeros(M,M^2*(M-1))
dPR_ergodic =zeros(M,M*(M-1))
for i=1:M
   den=Sum_B(i)
   for j=1:M-1
      k=(j-1)*M+i-1
      dPR_TR_ij=zeros(M,M)
      dPR_TR_ij(j,i)=(1+sum(B([1:j-1 , j+1:M-1],i)))
      dPR_TR_ij([1:j-1 , j+1:M-1],i)=-B([1:j-1 , j+1:M-1],i)
      dPR_TR_ij(M,i)=-1
      dPR_TR_ij=PR_TR(j,i)/den*dPR_TR_ij
      dPR_TR(:,k*M+[1:M])= dPR_TR_ij
      dA=[-dPR_TR_ij ; zeros(1,M)]
      dPR_ergodic(:,(j-1)*M+i)=inv_Ap_A*(-(dA'*A+A'*dA)*PR_ergodic+dA'*EN)...
                        
   end      
end
 
endfunction
