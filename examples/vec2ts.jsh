// vec2ts: transform into a vector into a ts according to the bounds given in vector boun
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var t = EricDub.vec2ts(EricDub.eval("[1:24,28:32]"), new String[]{"1a", "24a", "28a", "32a"});
t.show();
// Creates a ts which is a time trend from 1a to 32a, with three nan values between 25a and 27a.
