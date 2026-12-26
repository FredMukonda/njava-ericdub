function [y,states]=ms_vecm_simul(p,y0,x_exo_st,z_exo_st,exo_lt,beta_x_exo_st,beta_z_exo_st,delta_ecm,sigma,M,ptrans_init,nobs)

nendo=size(y0,2)
nbr=size(delta_ecm,2)
ptrans_init2=[0 0 ; cumsum(ptrans_init,'r')]
PR_ergodic=MSVAR_Ergodic(ptrans_init,M)
PR_erg_cum=[0 ;cumsum(PR_ergodic)]
PR_erg_cum(M+1)=1
states=zeros(nobs+1,1)
draw4states=grand(nobs+1,1,'def')
states(1)=find(draw4states(1) >= PR_erg_cum(1:$-1) & draw4states(1) < PR_erg_cum(2:$))

y=[y0 ; zeros(nobs,nendo)]

for i=1:nobs
   ptrans_i=ptrans_init2(:,states(i))
   states(i+1)=find(draw4states(i+1) >= ptrans_i(1:$-1) & draw4states(i+1) < ptrans_i(2:$))
   sigma_i=sigma(:,nendo*(states(i+1)-1)+1:nendo*states(i+1))
   ui=norm_rnd(sigma_i,1)
   dely=y(i+p:-1:i+1,:)-y(i+p-1:-1:i,:)
   xi=[ones(nendo,1).*.matrix(dely',1,-1) , ones(nendo,1).*.(y(i+p,:)*delta_ecm)  x_exo_st(i,:)', z_exo_st(i,:)']
   y(i+p+1,:)=(sum(xi .* [matrix(beta_x_exo_st(:,states(i+1)),-1,2);beta_z_exo_st]','c')+ui)'+y(i+p,:)
end

endfunction
