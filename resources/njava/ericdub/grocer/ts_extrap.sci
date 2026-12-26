function ts=ts_extrap(ts,dats,type_extrap,vals)
 
// PURPOSE: extrapolates a ts
// ------------------------------------------------------------
// INPUT:
// * ts = a ts
// * dats = the bounds over which the extrapolation is made
// * type_extrap = a string, the way the extrapolation will
//     be made:
//      * 'level' if it is done by entering its values ;
//     * 'growth rate' if it is done by applying growth rate to
//     the previous value, 
//     * 'delta rate' if it is done by adding values to the
//     previous one,
//     * 'av growth rate' if it is done by applying the average
//     growth rate on the past n previous dats of input ts   
//     * 'series' together with the name of a series
//     in the ts applies the growth rates of the reference series
//     to the extrapolated one, over the chosen time lapse
// * vals = either a scalar or a vector of the size of the
//     bounds, providing the value(s) used for extrapolation or 
//     the number of periods used to calculate the average 
//     growth rate if type_extrap has been set to 'av growth rate'
// ------------------------------------------------------------
// OUTPUT:
// * ts = the original ts that has been extrapolated
// ------------------------------------------------------------
// Copyright: Eric Dubois 2018-2019
// Tom Coral 2019
// http://grocer.toolbox.free.fr/grocer.html
 
ts_dats=ts('dates')    ;
ts_series=ts('series') ;
[nobs]=size(ts_series)   ;
ts_freq=ts('freq')  ;
 
datenum_$=ts_dats($);

if size(dats,'*') == 1 then
   datnum_i1=datenum_$+1
else
   [datnum_i1,fq_i1]=date2num_fq(dats(1));
   if cumprod(fq_i1) ~= cumprod(ts_freq) | fq_i1(1) ~= ts_freq then    
       error(dats_i(1)+' has not the same frequency ('+string(fq_i1)+') as the ts ('+ string(ts_freq)+')');
   end
   if datnum_i1 > datenum_$+1 then
      error(dats_i(1)+' is more than one period later than the last date of the ts');
   end
end
[datnum_i2,fq_i2]=date2num_fq(dats($));
if fq_i2 ~= ts_freq then
   error(dats($)+' has not the same frequency ('+string(fq_i2)+') as the ts ('+ string(ts_freq)+')');
end
datenum_$=max(datenum_$,datnum_i2);

  
ind_dat1=datnum_i1-ts_dats(1)+1
ind_dat2=datnum_i2-ts_dats(1)+1
ndats=ind_dat2-ind_dat1+1
dats_new=[ts_dats(1):datenum_$]';
series_new=[ts_series(1:ind_dat1-1) ; %nan*ones(datenum_$-datnum_i1+1,1)];
 
if type_extrap == 'series' then
   dats_series=vals('dates')
   sers_series=vals('series')
   sers_freq=vals('freq')  ;
   ind_newdats1=find(dats_series == datnum_i1)
   ind_newdats2=find(dats_series == datnum_i2)
   if isempty(ind_newdats1) then
      error('data are not available in series used for extrapoaltion at date '+num2date(dat))
   end
   series_new(ind_dat1:ind_dat2)=sers_series(ind_newdats1:ind_newdats2)*ts_series(ind_dat1-1)/sers_series(ind_newdats1-1)
  

else
    nvals=size(vals,'*')
    if nvals == 1 & typeof(vals) ~= 'string' then
      vals=vals*ones(ndats,1)
    elseif nvals > 1 & nvals ~= (ind_dat2-ind_dat1+1) then
       error('# of values ('+string(nvals)+') different from the # of dates ('+string(ind_dat2-ind_dat1+1)+')')
    end
 
   select type_extrap
 
   case 'level' then
      series_new(ind_dat1:ind_dat2)=vals
 
   case 'growth rate' then
      series_new(ind_dat1:ind_dat2)=cumprod(1+vals)*series_new(ind_dat1-1)
 
   case 'delta rate' then
      series_new(ind_dat1:ind_dat2)=cumsum( vals)+series_new(ind_dat1-1)
 
   case 'av growth rate' then
      av_growth=(ts_series(ind_dat1-1)/ts_series(ind_dat1-proj_i(1)-1))^(1/vals(1))
      series_new(ind_dat1:ind_dat2)=series_new(ind_dat1-1)*av_growth^(1:ndats)'
  
   else
      error('not an available option:' +string(type_extrap))
   end
end
 
ts('series')=series_new
ts('dates')=dats_new
 
 
endfunction
