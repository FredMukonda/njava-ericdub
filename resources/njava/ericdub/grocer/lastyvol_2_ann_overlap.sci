function xvolch=lastyvol_2_ann_overlap(xvolvo,xval,baseyear)

// PURPOSE: calculates a quarterly chained volume times series
// from a quarterly volume times at previous year prices 
// and the corresponding nominal time series
// ------------------------------------------------------------
// INPUT:
// * xvolvo = a quarterly series in volume expressed at base year
// * xval = a series in values
// * baseyear = the base year of the series
// ------------------------------------------------------------
// OUTPUT:
// * xvolch = the corresponding volume at chained prices
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html

xvolvo_an = q2a(xvolvo,-1)
xvolvo_an_dat=xvolvo_an('dates')

xval_an = q2a(xval,-1)
xval_an_dat=xval_an('dates')
ind_dat1=max(xvolvo_an_dat(1),xval_an_dat(1))


xvolvo_an_dat=xvolvo_an_dat(ind_dat1-xvolvo_an_dat(1)+1:$)
xvolvo_an_ser=xvolvo_an('series')(ind_dat1-xvolvo_an_dat(1)+1:$)
xval_an_ser=xval_an('series')(ind_dat1-xval_an_dat(1)+1:$)

xpxbase_an=[0 ; 0*xval_an_ser+1]
xpxbase_an(baseyear-xvolvo_an_dat(1)+1:-1:1)=cumprod(xvolvo_an_ser(baseyear-xvolvo_an_dat(1)+1:-1:1) ./ xval_an_ser(baseyear-xvolvo_an_dat(1)+1:-1:1))
ind_future=baseyear-xvolvo_an_dat(1)+2:size(xvolvo_an_dat,1)
xpxbase_an(ind_future+1)=cumprod(xval_an_ser(ind_future) ./ xvolvo_an_ser(ind_future))
xpxbase_q=xpxbase_an .*. ones(4,1)

xvolvo_dats=xvolvo('dates')
nsers_q=xvolvo_dats($)-ind_dat1*4
xvolch_sers=xvolvo('series')([ind_dat1*4+2:xvolvo_dats($)+1]-xvolvo_dats(1)) ./ xpxbase_q(1:nsers_q)

xvolch=tlist(['ts';'freq';'dates';'series'],4,[ind_dat1*4+1:xvolvo_dats($)]',xvolch_sers)

endfunction
