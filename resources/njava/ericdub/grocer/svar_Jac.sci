function svar_Jac(grocer_param,grocer_A2foo,grocer_B2foo)
    
grocer_np=size(grocer_param,'*')
grocer_A=eye(grocer_np,grocer_np)
grocer_B=eye(grocer_np,grocer_np)
grocer_J=zeros(grocer_np,grocer_np)
execstr(grocer_A2foo)
execstr(grocer_B2foo)

endfunction
