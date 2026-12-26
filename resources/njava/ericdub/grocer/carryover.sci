function [carry]=carryover(ts,fq)

// PURPOSE: perform the carryover of a time series
// ------------------------------------------------------------
// INPUT:
// * ts = a time series
// * fq = the low frequency of the result ts, defined as a
//   number or a string
// ------------------------------------------------------------
// OUTPUT:
// * carry = the resulting carryover
// ------------------------------------------------------------
// Copyright: Eric Dubois 2020
// http://grocer.toolbox.free.fr/grocer.html

ser=ts('series')
fq1=ts('freq')

select fq1(1)
case 12
   if fq == 'q' | fq == 4 then
      month_in_q=modulo(ts('dates')($)-1,3)+1

      select month_in_q
      case 3 then
         carry=(ser($)*3/sum(ser($-2:$))-1)*100
   
      case 1 then
         carry=(ser($)*3/sum(ser($-3:$-1))-1)*100

      case 2 then
         carry=((ser($)*2+ser($-1))/sum(ser($-4:$-2))-1)*100

      end
   
   elseif fq =='a' | fq == 1 then
      month_in_a=modulo(ts('dates')($)-1,12)+1
      carry=((sum(ser($-month_in_a+1:$))+ser($)*(12-month_in_a))...
      /sum(ser($-month_in_a-11:$-month_in_a))-1)*100
              
   
   else 
      error('not an available target frequency: '+string(fq))

   end         
      

case 4
   quarter_in_y=modulo(ts('dates')($)-1,4)+1

   select quarter_in_y
   case 1 then
      carry=(ser($)*4/sum(ser($-4:$-1))-1)*100
   
   case 2 then
      carry=((ser($)*3+ser($-1))/sum(ser($-5:$-2))-1)*100

   case 3 then
      carry=((ser($)*2+ser($-1)+ser($-2))/sum(ser($-6:$-3))-1)*100
   
   case 4 then
      carry=(ser($)*4/sum(ser($-3:$))-1)*100

   else 
      error('not an available target frequency: '+string(fq))

   end
   

end

endfunction
