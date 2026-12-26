// define_recession: define whether peaks and troughs belong to a recession phase
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.define_recession(0, 1);
// Gives the default values provided with the installation package:
// the peak is supposed not to belong to the recession period and the trough to belong to it.
EricDub.define_recession(1, 0);
// Gives exactly the contrary (peak belonging to the recession period and the trough not).
