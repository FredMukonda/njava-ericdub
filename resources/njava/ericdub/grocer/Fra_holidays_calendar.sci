function [holiday_calendar,holiday_mat]=Fra_holidays_calendar(year_cal)

// PURPOSE: provide the calendar of public holidays in France
// for a given year
// ------------------------------------------------------------
// INPUT:
// year_cal = a scale, the considered year
// ------------------------------------------------------------
// OUTPUT:
// * holiday_calendar = a struct with the public holidays as 
//   field names and (1 x 2) vectors of the month and day of
//   publci holidays as their values
// * holiday_mat = a (n x 2) matrix collecting respectively in
//   column 1 and 2 the months and days of public holidays
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html
    
 
ndays=12+(year_cal <=2004) + (year_cal >=2009)
holiday_mat=ones(13,2) 

[month_easter, day_easter]=easter_date(year_cal)
holiday_mat(2,:)=[month_easter, day_easter]

eastermonday_datevec=datevec(datenum(year_cal,month_easter, day_easter)+1)
holiday_mat(3,:)=eastermonday_datevec(2:3)
holiday_mat(4,:)=[5,1]
holiday_mat(5,:)=[5,8]

ascension_datevec=datevec(datenum(year_cal,month_easter, day_easter)+40)
holiday_mat(6,:)=ascension_datevec(2:3)

pentecost_datevec=datevec(datenum(year_cal,month_easter, day_easter)+49)
holiday_mat(7,:)=pentecost_datevec(2:3)

pentecostmonday_datevec=datevec(datenum(year_cal,month_easter, day_easter)+50)
holiday_mat(8,:)=pentecostmonday_datevec(2:3)
holiday_mat(9,:)=[7,14]
holiday_mat(10,:)=[8,15]
holiday_mat(11,:)=[11,1]
holiday_mat(12,:)=[11,11]
holiday_mat(13,:)=[12,25]

if (year_cal <=2004) | (year_cal >=2009) then
   holiday_calendar=struct('year_cal',year_cal,'new_year_cal_s_day',[1,1], 'Easter',[month_easter, day_easter],'Easter monday',eastermonday_datevec(2:3), 'Labour_day',[5,1],'Allied_victory',[5,8],'Ascension',ascension_datevec(2:3), 'Pentecost',pentecost_datevec(2:3),'Pentecost_monday',pentecostmonday_datevec(2:3), 'National_holiday',[7,14],'Dormition',[8,15],'All_saints_day',[11,1], '1918_armistice',[11,11],'Christmas',[12,25])

else
   holiday_calendar=struct('year_cal',year_cal,'new_year_cal_s_day',[1,1], 'Easter',[month_easter, day_easter],'Easter monday',eastermonday_datevec, 'Ascension',ascension_datevec(2:3),'Pentecost',pentecost_datevec, 'Pentecost_monday',pentecostmonday_datevec, 'Labour_day',[5,1],'Allied_victory',[5,8],'National_holiday',[7,14], 'Dormition',[8,15],'All_saints_day',[11,1],'1918_armistice',[11,11], 'Christmas',[12,25])
   holiday_mat(7,:)=[]
   
end
[junk,ind_sorted]=gsort( holiday_mat(:,1)*32+holiday_mat(:,2),'g','i')
holiday_mat=holiday_mat(ind_sorted,:)



endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
