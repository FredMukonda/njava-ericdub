function ts=nb_days_permonth(list_years,rank_day)

// PURPOSE: Calculates the number of a peculiar day (Monday,
// Tuesday...) of the week in selected months.
// ------------------------------------------------------------
// INPUT:
// * list_years = a real vector of size (2 x 1), collecting the
//   years range to deal with
// * rank_day = rank of the day in the week (1 for Monday, 2 
//   for Tuesday, ...)
// ------------------------------------------------------------
// OUTPUT:
// * ts  = a tlist, collecting for each month the number of
//   days of rank rank_day in the month
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html

nb_months=(list_years(2)-list_years(1)+1)*12
dats=list_years(1)*12+1:list_years(2)*12+12
sers=zeros(nb_months,1)
k=0
for i=list_years(1):list_years(2)
   for j=1:12
      k=k+1
      calendar_m=calendar(i,j);
      sers(k)=sum(calendar_m(3)(:,rank_day) ~=0)
   end
end
ts=tlist(['ts';'freq';'dates';'series'],12,dats',sers)

endfunction
