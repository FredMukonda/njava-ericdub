function [holi_saturday,holi_sunday,holi_wd]=French_holi_inwd(years_holi)

// PURPOSE: dispatch the French public holidays according to
// the days of the week
// ------------------------------------------------------------
// INPUT:
// years_holi = a (2 x 1) vector, the years bounds 
// ------------------------------------------------------------
// OUTPUT:
// * holi_saturday = a ts, collecting for each year the # of
//   French public holidays occuring on Saturday
// * holi_sunday = a ts, collecting for each year the # of
//   holidays occuring on Sunday
// * holi_wd = a ts, collecting for each year the # of
//   holidays occuring on other days of the week
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html

nb_months=(years_holi(2)-years_holi(1)+1)*12
dats=years_holi(1)*12+1:years_holi(2)*12+12
holi_saturday_ser=zeros(nb_months,1)
holi_sunday_ser=zeros(nb_months,1)
holi_wd_ser=zeros(nb_months,1)
k=0

for year_holi=years_holi(1):years_holi(2)
   [holiday_calendar,holiday_mat]=Fra_holidays_calendar(year_holi)
   for j=1:size(holiday_mat,1)
      calendar_j=calendar(year_holi,holiday_mat(j,1));
      [r,c]=find(calendar_j(3) == holiday_mat(j,2))
      if c == 6 then
         holi_saturday_ser(k+holiday_mat(j,1))=holi_saturday_ser(k+holiday_mat(j,1))+1
      elseif c == 7 then
         holi_sunday_ser(k+holiday_mat(j,1))=holi_sunday_ser(k+holiday_mat(j,1))+1
      else
         holi_wd_ser(k+holiday_mat(j,1))=holi_wd_ser(k+holiday_mat(j,1))+1
      end         
   end
   k=k+12
end
holi_saturday=tlist(['ts';'freq';'dates';'series';'comment'],...
12,dats',holi_saturday_ser,'nb of Saturday French holis') 
holi_sunday=tlist(['ts';'freq';'dates';'series';'comment'],...
12,dats',holi_sunday_ser,'nb of Sunday French holis') 
holi_wd=tlist(['ts';'freq';'dates';'series';'comment'],...
12,dats',holi_wd_ser,'nb of French holis in working days') 

endfunction
