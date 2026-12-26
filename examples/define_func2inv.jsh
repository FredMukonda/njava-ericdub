// define_func2inv: save into the database functions.dat a string vector of functions and a string of the inverse of these functions
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.define_func2inv(new String[]{"log", "exp", "sin", "cos", "log10", "sqrt"},
    new String[]{"exp", "log", "asin", "acos", "exp10", "square"});

// Example taken from define_func2inv_d. Stores the list of some basic functions and their inverse
// (for instance the inverse of function log is defined as function ... exp!)
