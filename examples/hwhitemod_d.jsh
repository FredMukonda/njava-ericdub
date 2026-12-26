// hwhitemod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
EricDub.load("small_db");
EricDub.bounds("1981q1", "2005q4");
EricDub.hwhitemod(EricDub.get("small"), EricDub.get("small_db"), "tc_d11_d5").show();
