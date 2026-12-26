// num2date: transform a date in numerical presentation into its string format
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.num2date(200, 1).show();   // returns "200a"
EricDub.num2date(200, 4).show();   // returns "49q4"
EricDub.num2date(200, 52).show();   // returns "3/11/03"
EricDub.num2date(200, 26).show();   // returns "7f26d18"
