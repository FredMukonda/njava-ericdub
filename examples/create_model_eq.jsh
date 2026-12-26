// create_model_eq: create the model from an equation of a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");
// create the model consisting of the real consumption ('td_p3m_d1') equation:
var cons_model = EricDub.create_model_eq(EricDub.get("small"), "td_p3m_d1", "td_p3m_d1");
cons_model.show();
