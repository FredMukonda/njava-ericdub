function xvolvo=ann_overlap_2_lastyvol(xvolch,xval)
    
// PURPOSE: calculates the volume at the price of previous year 
// from series expressed in volume at the chained prices of the
// previous year
// ------------------------------------------------------------
// INPUT:
// * xvolch = a quarterly series in volume at the chained
//   prices of the previous year
// * xval = a series in values
// ------------------------------------------------------------
// OUTPUT:
// * xvolvo = a quarterly ts, the volume at the price of
//   previous year 
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html

xvolch_dats=xvolch('dates');
xval_dats=xval('dates');
xvolch_sers=xvolch('series');
xval_sers=xval('series');

xvolch_d1=xvolch_dats(1)
xval_d1=xval_dats(1)

xvolch_da1=ceil((xvolch_d1-1)/4)
xval_da1=ceil((xval_d1-1)/4)
da1=max(xvolch_da1,xvolch_da1)

xvolch_da$=floor((xvolch_dats($)-4)/4)
xval_da$=floor((xval_dats($)-4)/4)
da$=min(xvolch_da$,xval_da$)
xpxbase_a=sum(matrix(xval_sers([da1*4+1:da$*4+4]'-xval_d1+1),4,-1)','c') ./ ...
          sum(matrix(xvolch_sers([da1*4+1:da$*4+4]'-xvolch_d1+1),4,-1)','c')
xpxbase_q=xpxbase_a .*. ones(4,1)
xvol_sers0=xvolch_sers(da1*4-xvolch_dats(1)+6:$)

xvolvo=tlist(['ts';'freq';'dates';'series'],4,[da1*4+5:da$*4+4]', xvol_sers0 .* xpxbase_q(1:size(xvol_sers0,1)))

endfunction
