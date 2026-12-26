function demeaned_y = rolling_demean_trend(y,y_cycle,dynamic_window)

// Benjamin Wong and James Morley
// Last modified on 24 January 2022
// Demean relative to a backward rolling window (e.g., 40 quarters)
// Adjusted to control for effects of large cycle on changes in cycle

T = size(y,1);
demeaned_y=0*y

demeaned_y(1:dynamic_window) = y(1:dynamic_window) - mean0(y(1:dynamic_window)) + mean0(y_cycle(1:dynamic_window));

for i = dynamic_window+1:T
    demeaned_y(i) = y(i) - mean0(y(i-dynamic_window+1:i)) + mean0(y_cycle(i-dynamic_window+1:i));    
end

endfunction

