function []=pltseries_d()
 
 
// an example using pltts
 
t=reshape(exp([1:100]/50),'1a')
// the most simple
pltseries('t')
// the same except for the window #
pltseries('t','window=2','title=t','bounds=[''1a'';''100a'']')
// with different options
pltseries('t','window=3','title=my ts','bounds=[''1a'';''40a'']')
endfunction
// Modified for EricDub, NJava project, December 2026: the function was renamed
