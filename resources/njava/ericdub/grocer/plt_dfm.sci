function plt_dfm(res)
    
// PURPOSE: graphs the factors estimated by a dynamic factor
// model (DFM) 
// ------------------------------------------------------------
// INPUT:
// * res = a DFM results tlist
// ------------------------------------------------------------
// OUTPUT: 
// Nothing: the function only provides a graph
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html

F=res('factors')
boun=res('bounds')
[dat1,fq]=date2num_fq(boun(1))
dat$=date2num(boun(2))
if res('nb_factors') == 1 then
   pltseries0(F,0,'Estimated factor',num2date(dat1:dat$,fq)',[])
else
   pltseries0(F,0,'Estimated factors',num2date(dat1:dat$,fq),[],'leg=[]'+joinstr('factor # ',string(1:res('nb_factors')),';')+']')
end

endfunction
