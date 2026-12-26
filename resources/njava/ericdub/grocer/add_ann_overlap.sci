function sum_vol=add_ann_overlap(volchs,vals,baseyear,mult)
 
// PURPOSE: calculate the sum of chained volumes of QNA data
// built as chained volumes series with annual overlap
// ------------------------------------------------------------
// INPUT:
// * vols = a list of k chained volume series
// * vals = a list of k value series
// * baseyear = a constant, the base year
// * mult = a constant vector of multipliers given to each 
//   k series (optional; default = 1 for all series)
// ------------------------------------------------------------
// OUTPUT:
// * sum_vol = the resulting series
// ------------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://dubois.ensae.net/grocer.html


[grocer_nargout,grocer_nargin]=argn(0) 
// find the starting and ending date of all series 
[datei_start,datei_end]=ts_span(lstcat(volchs,vals))
// find the last starting quarter in these dates
date_start=max(datei_start)
// define the first year with complete quarters
da1=ceil((date_start-1)/4)
// calculate the correspongd quarterly date
dq1=da1*4+1
// find the first ending quarter of all series
dq$=min(datei_end)
// define the first year with complete quarters
da$=floor((dq$-4)/4)

nquarters=(dq$-dq1+1)
nyears=da$-da1+1
// calcualte the number of series
ndata=length(vals)
if grocer_nargin < 4 then
   mult=ones(ndata,1)
end

// create the variables that gather the additions of various seires
xvolvo_sum_q=0
xval_sum_a=0
xval_sum_q=0

for i=1:ndata
    tsval=vals(i)
    series_val=tsval('series')
    // calculate the index of the first date that will be used
    indval_1=dq1-tsval('dates')(1)+1

    tsvolch=volchs(i)
    series_volch=tsvolch('series')
    indvolch_1=dq1-tsvolch('dates')(1)+1

    // collect the values over the considered time period    
    xval_s_q=series_val(indval_1+[0:nquarters-1])
    // calculate the corresponding annual agregates
    xval_s_a=sum(matrix(series_val(indval_1+[0:nyears*4-1]),4,-1),'r')'
    // add the corresponding series to the sum of values, taking into account 
    // the multiplier associated to the series
    xval_sum_q=xval_sum_q+xval_s_q*mult(i)
    // calcualte the annual ratio of values to chained volumes 
    xpxbase_a=xval_s_a ./ sum(matrix(series_volch(indvolch_1+[0:nyears*4-1]),4,-1)','c')
    xpxbase_q=xpxbase_a .*. ones(4,1)
    // calculate the volume at previous year prices of series i and add it to the
    // sum of volumes at previous year prices (which are additive conrtrary to chained-linked volumes),
    // taking into account the multiplier associated to the series i
    xvolvo_sum_q=xvolvo_sum_q+series_volch(indvolch_1+[4:nquarters-1]) .* xpxbase_q(1:nquarters-4)*mult(i)
   
end

// now from the sum of volumes at previous year and the sum of values, 
// recover the chained-linked volume

// calculate the annual counterparts
xvolvo_sum_a=sum(matrix(xvolvo_sum_q(1:(floor(nquarters/4)-1)*4),4,-1),'r')'
xval_sum_a=sum(matrix(xval_sum_q(5:(floor(nquarters/4))*4),4,-1),'r')'
// chain the ratio of the ratio of volumes at previous years prices to values
// which is also equal to the growth rate of chainde-linked volumes 
xpxbase_an=[0 ; (0*xvolvo_sum_a+1)]
xpxbase_an(baseyear-da1:-1:1)=cumprod(xvolvo_sum_a(baseyear-da1:-1:1) ./ xval_sum_a(baseyear-da1:-1:1))
ind_future=baseyear-da1+1:nyears-1

xpxbase_an(ind_future+1)=cumprod(xval_sum_a(ind_future) ./ xvolvo_sum_a(ind_future))
xpxbase_q=xpxbase_an .*. ones(4,1)
 
xvolch_sers=xvolvo_sum_q ./ xpxbase_q(1:nquarters-4)
sum_vol=tlist(['ts';'freq';'dates';'series'],4,[da1*4+5:dq$]',xvolch_sers)

endfunction
