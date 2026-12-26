function var_dyn = rolling_variance(y,p,ib,AR_parameters,dynamic_window)
//  Benjamin Wong and James Morley
//  Last modified on 27 February 2024
//  Estimate BN cycle variance based on a rolling window (e.g., 40 quarters)


T = size(y,1);

var_dyn = BN_cycle_var(y(1:dynamic_window),p,AR_parameters);
var_dyn = var_dyn*ones(T,1);

for i = dynamic_window+1:T
    var_dyn(i,1) = BN_cycle_var(y(i-dynamic_window+1:i),p,AR_parameters);      
end

if ib == 1
    var_dyn = [var_t(1,1);var_t];
end    

endfunction

