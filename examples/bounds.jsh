// bounds: sets the bounds of a regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.bounds("1964q3", "1989q2");
// example taken from demo hendryericsson: bounds range from the first quarter of 1963 to the third quarter of 1989.

EricDub.bounds("1990f52d1", "1999f52d26");
// bounds range from the first week ('f52' indicates that the frequency is set to 52) of 1990 until the 26th week of 1999.

EricDub.bounds("1901a", "1913a", "1919a", "1939a", "1946a", "2000a");
// bounds cover all the 20th century years, the period of the first (years 1914 to 1918) and second (years 1940 to 1945) world wars being excluded.
