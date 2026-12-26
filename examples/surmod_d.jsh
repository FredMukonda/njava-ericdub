// surmod_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
EricDub.load("small_db");
EricDub.bounds("1990q1", "2005q4");
EricDub.run("[small,rsur]=surmod(small,small_db,['td_p3m_d1';'td_p51m_d1'],'save=%t')");
EricDub.get("small").show();
