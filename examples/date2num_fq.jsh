// date2num_fq: return the numerical representation and the frequency of a date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("[num,fq]=date2num_fq('1985q4')");
// return the numerical representation and frequency of the quarterly date '1985q4'

EricDub.run("[num,fq]= date2num_fq ('2002a')");
// return the numerical representation and frequency of the yearly date '2002a'.

EricDub.run("[num,fq]= date2num_fq ('97m12')");
// return the numerical representation and frequency of the monthly date '97m12'.

EricDub.run("[num,fq]= date2num_fq ('2002/03/15','w')");
// return the numerical representation and frequency of the daily date '2000/03/15'.
