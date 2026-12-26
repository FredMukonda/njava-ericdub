// bounds_db4model: find the admissible bounds for a model and its database
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// load the database small_db:
EricDub.load("small_db");

// now, find the admissible for the saall model and the small_db data base
EricDub.bounds_db4model(EricDub.get("small"), EricDub.get("small_db"));
