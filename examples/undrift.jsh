// undrift: This function removes the drift or a linear time trend from a time series using the formula drift = (x(T) - x(1)) / (T-1)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.undrift(EricDub.eval("[1:15]'")).show();
// returns ones(15,1)
