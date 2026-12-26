function ind_agreg=chained_Laspeyres(indexes,weights,base)

// PURPOSE: perform the aggregation of monthly series that are
// Laspeyres-type price indices and are computed as annual
// chain-indices with weights changing each year 
// ------------------------------------------------------------
// INPUT:
// * indexes = a string matrix, collecting the names of the
//   ts that will be aggregated, with high frequency
// * weights = a string matrix, collecting the names of the
//   ts of the corresponding weights, with low frequency
// * base = a number, the base year of the series
// ------------------------------------------------------------
// OUTPUT:
// * ind_agreg = a ts, the result of the aggregation
// ------------------------------------------------------------
// Copyright 2021 Eric Dubois
// http://grocer.toolbox.free.fr/grocer.html
 
// retrieve the values and bounds of the series 
[indexes_sers,namei,prests,up_bounds]=explone(indexes)
[nobs,nsers]=size(indexes_sers)
[dat_up1,fq1]=date2num_fq(up_bounds(1))
// retrieve the values, and bounds of the weights
[weights_sers,namew,prests,low_bounds]=explone(weights)
[dat_low1,fq2]=date2num_fq(low_bounds(1))
// retrieve the ratio of high frequency to low frequency
div_fq=fq1(1)/fq1(2)*fq2(2)/fq2(1)
// find the position of the starting date of weights
if typeof(base) == 'string' then
   [date_base]=date2num(base)
elseif typeof(base) == 'constant' then
   date_base=base
else
   error('base is neitrher a string or a constant')
end
ind_start_low=date_base-dat_low1+1
// 
if dat_low1*fq1(1)/fq1(2)+1 < dat_up1  then
   warning('weights end before the series: seies are truncated')
   indexes_sers=indexes_sers(1:dat_low1*fq1(1)/fq1(2)+1)
elseif dat_low1*fq1(1)/fq1(2)+1 > dat_up1  then
   warning('series end before the weights')
end

// calculate the weight of the agregate
weights_sers_inagreg=weights_sers./(sum(weights_sers,'c') .*. ones(1,nsers))
// transform the low frequency weights into high frequency ones
m_weights=weights_sers_inagreg .*. ones(div_fq,1)
// warning: for the first year, the January level is taken instead of the -lacking- value
// of December of the previous year
// level is corrected at the end using the December ratio 
indexes_dec=indexes_sers([1 , div_fq:div_fq:nobs],:)
indexes_lastdec=indexes_dec .*. ones(div_fq,1)

ind_agreg_s=zeros(nobs,1)
agreg_raw=sum(m_weights(1:nobs,:).*indexes_sers./indexes_lastdec(1:nobs,:),'c')
// calculate the average of the calculated index for the base year
agreg_base=sum(agreg_raw((ind_start_low-1)*div_fq+[1:div_fq]))/div_fq
// estimate the corresponding december index 
// agreg_dec_baseyear=agreg_raw((ind_start_low-1)*div_fq)/ind_baseyear
agreg_dec_baseyear=agreg_raw((ind_start_low)*div_fq)/agreg_base
// performs the cumulated growth of December indexes
agreg_dec_afterbyear=agreg_dec_baseyear*[1 ; cumprod(agreg_raw((ind_start_low+1)*div_fq:div_fq:nobs))] .*. ones(div_fq,1)

//  
ind_agreg_s((ind_start_low-1)*div_fq+[1:div_fq])=agreg_raw((ind_start_low-1)*div_fq+[1:div_fq])/agreg_base
ind_agreg_s((ind_start_low)*div_fq+1:nobs)=agreg_raw((ind_start_low)*div_fq+1:nobs) .* agreg_dec_afterbyear(1:nobs-(ind_start_low)*div_fq)
for i=ind_start_low-1:-1:1
   ind_agreg_s((i-1)*div_fq+1:i*div_fq)=agreg_raw((i-1)*div_fq+1:i*div_fq)./agreg_raw(i*div_fq)*ind_agreg_s(i*div_fq+1) ./...
                                     sum(m_weights(i*div_fq+1,:).*indexes_sers(i*div_fq+1,:)./indexes_sers(i*div_fq,:))
end
// recover the "true"" value of the December index for the first year 
ind_dec1=ind_agreg_s(div_fq+1)./sum(m_weights(div_fq,:).*indexes_sers(div_fq+1,:)./indexes_sers(div_fq,:))
// rescale the first year data with the ratio of the "true" December value to the extrapolated one 
ind_agreg_s(1:div_fq)=ind_agreg_s(1:div_fq)*ind_dec1/ind_agreg_s(div_fq)

ind_agreg=tlist(['ts';'freq';'dates';'series'],div_fq,dat_low1*div_fq+[1:size(ind_agreg_s,1)]',100*ind_agreg_s)

endfunction
