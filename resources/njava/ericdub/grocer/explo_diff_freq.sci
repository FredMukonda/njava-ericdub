function [X,grocer_names,boundsvarb]=explo_diff_freq(grocer_data,grocer_b,grocer_named,grocer_testna,grocer_dropna,grocer_mindat)

// PURPOSE: explode the names of ts in a string matrix or list
// into a matrix of the lowest frequency and retriev their names
// and time bounds
// ------------------------------------------------------------
// INPUT:
// * grocer_data = a string matrix of any size or a list, 
//   collecting the name of the series
// * 
// ------------------------------------------------------------
// OUTPUT: 
// * X = a (N x k) real matrix, collecting the valiues of the
//   series
// ------------------------------------------------------------
// Copyright: Eric Dubois 2024
// http://grocer.toolbox.free.fr/grocer.html


if typeof(grocer_data) == 'string' then
   grocer_n_sers=size(grocer_data,'*')
   grocer_fq=zeros(grocer_n_sers,1)
   grocer_names=grocer_named+' # '+string(1:grocer_n_sers)'
   grocer_data2=list()
   for grocer_i=1:grocer_n_sers
      grocer_sers_i=evstr(grocer_data(grocer_i))
      grocer_data2($+1)=grocer_sers_i
      grocer_names(grocer_i)=grocer_data(grocer_i)
      grocer_fq(grocer_i)=grocer_sers_i('freq')(1)
   end
   grocer_data=grocer_data2

elseif typeof(grocer_data) == list then
   grocer_n_sers=length(grocer_data)
   grocer_fq=zeros(grocer_n_sers,1)
   grocer_names=grocer_named+' # '+string(1:grocer_nsers)'
   for grocer_i=1:grocer_n_sers
      select typeof(grocer_data(i))
      case 'string' then
         grocer_names(grocer_i)=grocer_data(i)
         grocer_data_i=evstr(grocer_data(i))
         grocer_data(grocer_i)=grocer_data_i
         grocer_fq(i) = grocer_data_i('freq')
      
      case 'ts'
         grocer_fq(i) = grocer_data(i)('freq')
           
      else
         error('not an availabe type: '+ typeof(grocer_data(i))+' for data # '+string(grocer_i))
      end
   end

else
   error('not an available type: '+typeof(data))
end

// calculate the highest frequency in the data
fq_max=max(grocer_fq)
// ind_highfq collect the data indexes relative to data with the
// highest frequency
ind_highfq=[]
// ind_lowfq will collect the data indexes relative to data of lower 
// frequency
ind_lowfq=[]
list_highfq=list()
for i=1:grocer_n_sers
   sers_i=grocer_data(i)
   if grocer_fq(i) == fq_max then
      ind_highfq=[ind_highfq , i]
      list_highfq($+1)=sers_i
   else
      ind_lowfq=[ind_lowfq , i]
   end
end

 
[data_high,boundsvarb,boundsnum,comments]=explots(list_highfq,grocer_testna,grocer_mindat)
if exists('grocer_boundsvar') && ~isempty(grocer_boundsvar) then
   fq1=date2fq(grocer_boundsvar(1))
   fq2=date2fq(boundsvarb(1))
   if or(fq1 ~= fq2) then
      error('frequencies of the bounds and the data with highest frequency do not match')
   end
   if grocer_boundsvarnum(1) < boundsnum(1) then
      error('bounds start before the start of all series')
   end
   if grocer_boundsvarnum($) > boundsnum($) then
      error('bounds end before the end of all series')
   end
   data_high=data_high(grocer_boundsvarnum(1)-boundsnum(1)+1:size(data_high,1)-(boundsnum($)-grocer_boundsvarnum($)),:)
   boundsvarb=grocer_boundsvar
   boundsnum=grocer_boundsvarnum
end

nobs_high=size(data_high,1)
X=%nan*zeros(nobs_high,grocer_n_sers)
X(:,ind_highfq)=data_high

b1=boundsnum(1)
year1_high=floor((b1-1)/fq_max)
per1_high=b1-year1_high*fq_max
b$=boundsnum($)
year$_high=floor((b$-1)/fq_max)
per$_high=b$-year$_high*fq_max

for i=ind_lowfq
   [data_lowi,boundsvarb_i,boundsnum_i,commentsi]=explots(list(grocer_data(i)),grocer_testna,grocer_mindat)
   fq_ratio=fq_max/grocer_fq(i)

   year1_i=floor((boundsnum_i(1)-1)/grocer_fq(i))
   first_per=boundsnum_i(1)-year1_i*grocer_fq(i)
   indX_low1=max(fq_ratio,year1_i*fq_max+(first_per-1)*fq_ratio+fq_ratio-b1+1)
   indi_1=max(1,year1_high*grocer_fq(i)+floor((per1_high-1)/fq_ratio)-boundsnum_i(1)+2)
   
   year$_i=floor((boundsnum_i($)-1)/grocer_fq(i))
   last_per=boundsnum_i($)-year$_i*grocer_fq(i)
   indX_low$=min(nobs_high,year$_i*fq_max+last_per*fq_ratio+1)
   indi_$=min(size(data_lowi,1),year$_high*grocer_fq(i)+floor((per$_high-1)/fq_ratio)-boundsnum_i(1)+2)   
   X(indX_low1:fq_ratio:indX_low$,i)=data_lowi(indi_1:indi_$)
end
   
   
endfunction
