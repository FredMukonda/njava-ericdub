// date2fq: return the frequency of a date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("[fq,namefq]=date2fq('1985q4')");
// returns the frequencies of the quarterly date '1985q4'

EricDub.run("[fq,namefq]=date2fq('2002a')");
// returns the frequencies of the yearly date '2002a'.

EricDub.run("[fq,namefq]=date2fq('97m12')");
// returns the frequencies of the monthly date '97m12'.

EricDub.run("[fq,namefq]=date2fq('2000/03/15')");
// returns the frequencies of the daily date '2000/03/15'.
