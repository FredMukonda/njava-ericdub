// datelf2hf: For a given date, give the corresponding date at a higher frequency, with the corresponding subdivision given by ind. The same purpose as datelf2hf0 but with some tests on the input
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.datelf2hf("1989q1", 3, 1).show();
// gives '1989m1'

EricDub.datelf2hf("1989a", 4, 2).show();
// gives '1989q2'.
