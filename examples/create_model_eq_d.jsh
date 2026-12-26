// create_model_eq_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
var cons_model = EricDub.create_model_eq(EricDub.get("small"), "td_p3m_d1", "td_p3m_d1");
cons_model.show();
