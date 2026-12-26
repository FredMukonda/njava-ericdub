function [BN_cycle,res]=BN_Filter(namey,order,p)
 
 
//set defaults
delta_min = 0.005;
delta_inc = 0.0005;
dynamic_demean = 100;
dynamic_window = 40;
gap_tol = 0.001;
dynamic_var = 1;   
delta_choice=0.01
option_delta=2;
backcasting=%t
 
[Y,namey,grocer_prests,grocer_b,grocer_nonna]=explone(namey)
if order == 1 then
   dY = 100*log(Y(2:$)./Y(1:$-1))
   dy_raw=dY;
   dy = rolling_demean_trend(dy_raw,zeros(dy_raw),dynamic_window); 

end

if or(option_delta == [1,2]) then   
   delta_choice = select_delta(dy,p,backcasting,option_delta,delta_min,delta_inc);
end 

[BN_cycle, auxillary_output] = BN_Filter1(dy,p,backcasting,delta_choice);

BN_cycle_iter = [zeros(BN_cycle), BN_cycle];
iter = 1;
while iter < dynamic_demean & stdev(BN_cycle_iter(:,$)-BN_cycle_iter(:,$-1)) > gap_tol*stdev(dy)
    
   dy = rolling_demean_trend(dy_raw,diff(BN_cycle),dynamic_window); 

   if or(option_delta == [1,2]) // automatic delta criteria
      delta_choice = select_delta(dy,p,backcasting,option_delta,delta_min,delta_inc);
   end

   [BN_cycle, res] = BN_Filter1(dy,p,backcasting,delta_choice);
   BN_cycle_iter = [BN_cycle_iter, BN_cycle];
    
   iter = iter + 1;    
end

if grocer_prests then
   BN_cycle=reshape(BN_cycle,grocer_b(1))
end
disp(delta_choice)
    
endfunction
