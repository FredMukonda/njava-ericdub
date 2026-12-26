// ivmod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
EricDub.load("small_db");
EricDub.bounds("1980q1", "2005q4");
EricDub.ivmod(EricDub.get("small"), EricDub.get("small_db"), "td_p523_d1", "delts(1,td_dint_dhs1)",
    new String[][]{{"delts(demmon)", "const"}}, "save=%t");
