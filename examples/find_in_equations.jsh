// find_in_equations: in a model, finds the equations where an object (endogenous, exogenous, residual, coefficient) is used
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("small");   // load the mesange model
// display all equations with the variable td_p3m_d1
EricDub.find_in_equations(EricDub.get("small"), "td_p3m_d1");
