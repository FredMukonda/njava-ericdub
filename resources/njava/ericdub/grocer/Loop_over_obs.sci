function [Par,Res,Eval]=Loop_over_obs(Eval,Par,xest,start_eval,end_eval)
    
    
// Loops run to estimate model at each month 
for i = start_eval:end_eval
   disp(['Out-of-sample predictions for year '+string(t_m(i,1))+' month '+string(t_m(i,2))])
   // Re-creates data that would have been available to a real-time forecaster (with NaN)
   xin = xest(1:i,:);    // data until month i
   datet_in = datet(1:i+m,:)

   for j = 1:nM_init
      if Eval.delay(j )<> 0 then
         xin($-Eval.delay(j)+1:$,j) = %nan;    // delete last k points to reproduce missing observations
      end
   end
   for j = 1:Par.nQ
      if j == Par.nQ then
         xin($-Eval.gdp_rel+1:$,nM_init+j)  = %nan;    // delete last observations 
          // done for GDP series
      elseif Eval.delay(nM_init+j) > 0 then
         xin(mtlb_imp(mtlb_a(mtlb_s($,mtlb_double(mtlb_e(Eval,"gdp_rel"))),1),$),mtlb_a(nM_init,j)) = %nan;    // also suppose that the delay is the same as for GDP
            // i.e. this is released in Eval.gdp_rel month of next quarter
      else
            // in this case it means Eval.delay(Par.nM+j) == 0, i.e. the varibale is available by end of quarter
            // it can be the case for some US data
            // in this case, we suppose that data becomes available on last month
            // meaning - do nothing
      end
   end
   yest = [xin;%nan*zeros(m,size(xin,2))];    // adding the m NaN at the end for prediction
    
   // Compute number of months till end of quarter 
   // Should be i+2 in first month, i+1 in second month, and i+0 in third month
   iQ = i+pmodulo(3-pmodulo(t_m(i,2),3),3);
    
   // Correct for Covid and NaN      
   [yest_out,nM_out,blocks_out,r_out,junk1,junk2,junk3,junk4,transf_m_out,transf_q_out] = ...
        common_NaN_Covid_correct(yest,datet_in,do_Covid,nM_init,blocks_init,r_init,...
         ones(1,size(yest,2)),"Placeholder",repmat('name',1,size(yest,2)),repmat('name',1,size(yest,2)),...
         transf_m_init,transf_q_init);    // because in this case we don''t need the groups name and ID
   Par.nM = nM_out;
   Par.nQ = size(yest_out,2) - Par.nM;
   Par.blocks = blocks_out;
   Par.r = r_out;
   Par.trf_transf_m = transf_m_out;
   Par.trf_transf_q = transf_q_out;
    
   // Estimate model
   select model
   case "DFM" then
       transf=list([],[],[],[],[],[],[],[],[],[],[],[1,2,3,2,1],[1,2,3,2,1])
//       constraints=list([],[],[],[],[],[],[],[],[],[],[],R_mat,R_mat)
       Res = DFM_estimate1(yest_out(:,13),yest_out(:,1:12),Par.r,Par.p,Par.thresh,Par.blocks,transf,[ones(11,1);zeros(2,1)],Par.max_iter);
// Res=DFM_estimate1(target,exog,nb_factors,nb_lags,thresh,blocks,constraints)
   
   case "BEQ" then
       re_estimate = 1;
       coeffs_in = [];
       nameseries = asciimat(ones(1,size(mtlb_double(yest_out),2)) .*. asciimat("name"));
       Res = BEQ_estimate(yest_out,Par,datet_in,nameseries,re_estimate,coeffs_in);

   case "BVAR" then
      Res = BVAR_estimate(yest_out,Par,datet_in);
   end
    
   // Run an AR benchmark
   temp = abs(xin(:,$))<%inf;    // takes automatically last gdp release. 
   // usually in the last month gdp of previous quarter is always available
   DQ = xin(temp,$);
   reg = [ones(size(DQ(1:$-1,:),1),1)  ,DQ(1:$-1,:)];    // preparing reg for AR(1)
   betat = ols0(DQ(2:$,:),reg);    // AR(1) coeff
   num_months = pmodulo(t_m(i,2),3);    // number of months in quarter
   if num_months == 0 then
      num_months = 3;    // replacing 0 by 3 to have the number of months in quarter
   end
   if num_months < Eval.gdp_rel then
      AR_back = [1,DQ($,:)]*betat;
      AR_back_prev = DQ($,:);
   else
      AR_back = DQ($,:);
      AR_back_prev = DQ($-1,:);
   end
   AR_now = [1,AR_back]*betat;
   AR_1 = [1,AR_now]*betat;
    
   // Write results for point forecasts
   // 1st column = year of real-time
   // 2nd column = month of real-time
   // 3rd column = year of back/now/fore-cast
   // 4th column = month of back/now/fore-cast
   // 5th column = AR prediction
   // 6th column = DFM prediction
   // 7th column = actual value
   Eval.Bac_Pred = [Eval.Bac_Pred ; t_m(i,1:2),t_m(iQ-3,1:2),AR_back,Res.X_sm(iQ-3,$),xest(iQ-3,$)];
   if BEQ_monOfQ(t_m(i,2))>= Eval.gdp_rel then
      // manual fix for backcasting if actual data is already there (the reason is that it can be deleted with do_Covid == 2 or 3)
      Eval.Bac_Pred($,6) = xest(iQ-3,$);
   end
   Eval.Now_Pred = [Eval.Now_Pred;t_m(i,1:2),t_m(iQ,1:2),AR_now,Res.X_sm(iQ,$),xest(iQ,$)];
   Eval.For_Pred = [Eval.For_Pred;t_m(i,1:2),t_m(iQ+3,1:2),AR_1,Res.X_sm(iQ+3,$),xest(iQ+3,$)];
    
   // Write results for directional accuracy
   // 1st column = year of real-time
   // 2nd column = month of real-time
   // 3rd column = year of back/now/fore-cast
   // 4th column = month of back/now/fore-cast
   // 5th column = AR direction (direction means 1 = increase, 0 = decrease)
   // 6th column = DFM direction
   // 7th column = actual direction
   Eval.Bac_Dirc = [Eval.Bac_Dirc; t_m(i,1:2) t_m(iQ-3,1:2) (AR_back>AR_back_prev) Res.X_sm(iQ-3,$)>Res.X_sm(iQ-6,$) xest(iQ-3,$)>xest(iQ-6,$)];
    
   if BEQ_monOfQ(t_m(i,2))>= Eval.gdp_rel then
     // manual fix for backcasting if actual data is already there (the reason is that it can be deleted with do_Covid == 2 or 3)
      Eval.Bac_Dirc($,6) = xest(iQ-3,$) > xest(iQ-6,$);
   end
   Eval.Now_Dirc = [Eval.Now_Dirc; [t_m(i,1:2), t_m(iQ,1:2), (AR_now>AR_back), Res.X_sm(iQ,$)>Res.X_sm(iQ-3,$), xest(iQ,$)>xest(iQ-3,$)]];
   Eval.For_Dirc = [Eval.For_Dirc; [t_m(i,1:2), t_m(iQ+3,1:2), AR_1>AR_now, Res.X_sm(iQ+3,$)>Res.X_sm(iQ,$), xest(iQ+3,$)>xest(iQ,$)]];
end    // end of loop on observations

endfunction
