// datelf2hf0: for a given date, gives the corresponding date at a highest frequency and for the subdivision ind of the original date
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.datelf2hf0("1989q1", 3, 1).show();
// gives '1989m1'

EricDub.datelf2hf0("1989a", 4, 2).show();
// gives '1989q2'.
