// olsmod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
EricDub.load("small_db");
EricDub.bounds("1990q1", "2005q4");
EricDub.olsmod(EricDub.get("small"), EricDub.get("small_db"), "td_p3m_d1").show();
