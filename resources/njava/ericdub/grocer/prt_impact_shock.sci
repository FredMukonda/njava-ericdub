function mat2prt=prt_impact_shock(db1,db2,boun,vari,transf,periods,labels)
 
// PURPOSE: displays results of the a simulation of a shock
// on a model
// ------------------------------------------------------------
// INPUT:
// * db1 = a tsmat, representing the baseline
// * db2= a tsmat, representing the database resulting from
//   the simulation of the shock
// * bound = a [2 x 1] string vector, the simulation bounds
// * vari = a [n x 1] string vector, collecting the variable
// names belonging to the simulated model and the databases
// db1 and db2 that will be displayed
// * transf = a [n x 1] string vector, collecting the ways
// the variables will be compared ('pcer' for in percentages,
// 'er' for in differences)
// * periods = a [k x 1] string vector, collecting the periods
// over which the results will be displayed, of the type 'pi'
// with:
//  - p a period type (m for month', q for quarter, a for
//    year)
//  - i a integer, the index of the periods
// * labels  = an (optional) [n x 1] string vector, collecting
// names the variables will be given in the table (if different
// from their names in the model)
// ------------------------------------------------------------
// OUTPUT:
// Nothing: reuslt are displayed on screen
// ------------------------------------------------------------
// Copyright: Eric Dubois 2019
// http://grocer.toolbox.free.fr/grocer.html
 
 
[nargout,nargin]=argn(0)
if nargin < 7 then
   labels=vari
end

if typeof(db1) == 'results'  then
   if db1(1)(5) == 'simulation results' then
      db1=db1('simulation results')
   else
      error('arg 1 is not a database tsmat or a model simulation results')
   end
elseif typeof(db1) ~= 'tsmat' 
   error('arg 1 is not a database tsmat or a model simulation results')
end
 
if typeof(db2) == 'results'  then
   if db2(1)(5) == 'simulation results' then
      db2=db2('simulation results')
   else
      error('arg 2 is not a database tsmat or a model simulation results')
   end
elseif typeof(db2) ~= 'tsmat' 
   error('arg 2 is not a database tsmat or a model simulation results')
end

name1=db1('names')
name2=db2('names')
dates1=db1('dates')
ndates1=size(dates1,1)
dates2=db2('dates')
ndates2=size(dates2,1)
[first_date,fq1]=date2num_fq(boun(1))
[last_date,fq$]=date2num_fq(boun(2))
if fq1 ~= fq$ then
   error('frequencies of the given bounds are not the same')
end
freq1=db1('freq')
freq2=db2('freq')
if freq1 ~= fq1 then
   error('frequencies of the given bounds and of the first database are not the same')
end
 
if freq2 ~= fq1 then
   error('frequencies of the given bounds and of the first database are not the same')
end
 
if fq1 == 1 | fq1 == [1,1] then
   xleg='year'
 
elseif fq1 == 4 | fq1 == [4,1] then
   xleg='quarter'
 
elseif fq1 == 12 | fq1 == [12,1] then
   xleg='month'
 
end
ind1_dat_db1=first_date-dates1(1)+1
if ind1_dat_db1 <= 0 then
   warning('first given bound is before the start of first database: it is adapted correspondingly')
   first_date=dates1(1)
end
ind1_dat_db2=first_date-dates2(1)+1
if ind1_dat_db2 <= 0 then
   warning('first given bound is before the start of second database: it is adapted correspondingly')
   first_date=dates2(1)
end
    ind1_dat_db1=first_date-dates1(1)+1
ind1_dat_db2=first_date-dates2(1)+1

ind$_dat_db1=last_date-dates1(1)+1
if ind$_dat_db1 > ndates1 then
   warning('last given bound is after the end of first database: it is adapted correspondingly')
   last_date=dates1($)
end
ind$_dat_db2=last_date-dates2(1)+1
if ind$_dat_db2 > ndates2 then
   warning('last given bound is after the end of second database: it is adapted correspondingly')
   last_date=dates2($)
end
ind$_dat_db1=last_date-dates1(1)+1
ind$_dat_db2=last_date-dates2(1)+1
 
if name1 ~= name2 then
   warning('databases have not the same variables names')
end

db1_sers=db1('series')(ind1_dat_db1:ind$_dat_db1,:)
db2_sers=db2('series')(ind1_dat_db2:ind$_dat_db2,:)
nobs=size(db1_sers,1)
nperiods=size(periods,'*')
nvari=size(vari,'*')
ntransf=size(transf,'*')
if nvari ~= ntransf then
   error('# of variables ('+string(nvari)+') and # of transformation ('+string(ntransf)+') are different')
end

vals1=zeros(nvari,nperiods)
vals2=zeros(nvari,nperiods)
vals=zeros(nvari,nperiods)
mult=ones(1,nperiods)

period_index=emptystr(periods)
for i=1:size(periods,'*')
   periods_i=periods(i)
   select part(periods(i),1)
   case 'm' then
      fq2=12
 
   case 'q' then
      fq2=4
 
   case 'a' then
      fq2=1
 
   else
      error('first char of periods # '+string(i)+' is not admissible')
   end
   if fq2 > fq1(1) then
      error('frequency of '+string(i)+' period  is too high')
   end
   if fq1(1) == fq2 then
      if part(periods_i,length(periods_i)) == '$' then
         period_index(i)=string(nobs)
      else
         period_index(i)=part(periods_i,2:length(periods_i))
      end
   else
      mult(i)=fq1(1)/fq2
      if part(periods_i,length(periods_i)) == '$' then
         period_index(i)=string(nobs-mult(i)+1)+':'+string(nobs)
         periods(i)='last per'
      else
         j=evstr(part(periods_i,2:length(periods_i)))
         if j*mult(i) > nobs then
            error(periods_i+' is after the last entered bound')
         end
         period_index(i)=string(mult(i)*(j-1)+1)+':'+string(j*mult(i))
      end
   end
end

nvari=size(vari,'*')
global grocer_variables ;
//names2extract=[]
for i=nvari:-1:1
   grocer_variables=[]
   namei_1=vari(i);
   name1_vec=namei_1+emptystr(nperiods,1)
   namei_2=namei_1
   name2_vec=name1_vec
   ind1_i=find(name1 == namei_1)
   ind2_i=find(name2 == namei_2)
   if isempty([ind1_i,ind2_i]) then
      resout=analyse_eq(vari(i))
      calcul=%T
      for j=1:size(grocer_variables,'*')
         ind_varj_1=find(name1 == grocer_variables(j))
         if isempty(ind_varj_1) then
            warning('variable '+grocer_variables(j)+' not found in first database and '+namei_1+' is ignored')
            calcul=%f
         else
            for k=1:size(period_index,1)
               name1_vec(k)=strsubst(name1_vec(k),grocer_variables(j),'sum(db1_sers('+period_index(k)+','+string(ind_varj_1)+'))')
            end
         end
      end
      for j=1:size(grocer_variables,'*')
         ind_varj_2=find(name2 == grocer_variables(j))
         if isempty(ind_varj_2) then
            warning('variable '+grocer_variables(j)+' not found in second database and '+namei_2+' is ignored')
             calcul=%f
         else
            for k=1:size(period_index,1)
               name2_vec(k)=strsubst(name2_vec(k),grocer_variables(j),'sum(db2_sers('+period_index(k)+','+string(ind_varj_2)+'))')
            end
         end
      end

   elseif isempty(ind1_i) then            
      warning('variable '+namei+' not found in first database')
      calcul=%f

   elseif isempty(ind2_i) then
      warning('variable '+namei+' not found in second database')
      calcul=%f

   else
      calcul=%t
      name1_vec='sum(db1_sers('+period_index+','+string(ind1_i)+'))'
      name2_vec='sum(db2_sers('+period_index+','+string(ind2_i)+'))'
   end
   
   if calcul then
      select transf(i)
      case 'pcer' then
         vals(i,:)=(evstr(name2_vec)./evstr(name1_vec)-1)'*100
      case 'er' then
         vals(i,:)=(evstr(name2_vec)-evstr(name1_vec))'
      case 'er mean' then
         vals(i,:)=(evstr(name2_vec)-evstr(name1_vec))' ./ mult
      end
   else
      vari(i)=[]
   end
end
 
write(%io(2),' ')
mat2prt=['' , periods(:)' ]
mat2prt2=[labels , string(vals)]
mat2prt=[mat2prt ; mat2prt2 ]
 
printmat(mat2prt,%io(2))
 
endfunction
