function [delta_track] = select_delta(y,p,backcasting,option,d_min,d_inc)

//Benjamin Wong and James Morley
//Last modified 26 October 2021
// The code chooses the signal to noise ratio, \delta, by doing a grid
// search from 0.01 in increments of 0.0005 to find the first local maximum of
// the amplitude to noise ratio (option=1) or local minimum of variance of 
// trend shocks (option=2)
////
//INPUTS
//y          time series
//p          lag order
//option     selection option (1=max amp-to-noise, 2=min var(trend shocks))
//d_min      minimum for delta
//d_inc      increment size for grid
//

//
//initialize the difference to enter loop
diffe = 1;

//initialize amplitude to noise ratio
delta_track = d_min;
[gap_temp,auxillary_output] = BN_Filter1(y,p,backcasting,delta_track );	
old_amp_to_noise =    variance(gap_temp)/mean0(auxillary_output.residuals.^2);
old_precisionDeltaBNtrend = auxillary_output.varDeltaBNtrend;

while diffe > 0
    delta_track  = delta_track + d_inc;
    [gap_temp,auxillary_output] = BN_Filter1(y,p,backcasting,delta_track);
    new_amp_to_noise =    variance(gap_temp)/mean(auxillary_output.residuals.^2);
    new_precisionDeltaBNtrend = auxillary_output.varDeltaBNtrend;
    
    if option == 1
       diffe = new_amp_to_noise - old_amp_to_noise;
    elseif option == 2
       diffe = -(new_precisionDeltaBNtrend - old_precisionDeltaBNtrend);
    end
    
    if diffe > 0
        old_amp_to_noise = new_amp_to_noise;
        old_precisionDeltaBNtrend = new_precisionDeltaBNtrend;
    end
    
    
end

delta_track = delta_track - d_inc;


endfunction

