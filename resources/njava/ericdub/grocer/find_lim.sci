function res=find_lim(z)
    
ind=find(~isnan(z))
ind1=ind(1)
ind$=ind($)
res=struct('t_ini',ind1,'t_end',ind$,'nok',ind$-ind1,'zok',z(ind1:ind$))

endfunction
