// histg: plots as an histogram the probability distribution function of a variable
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.histg("delts(ly)", 10, 2);
// Provides the deciles of the variable delts(ly) with color blue (color numbered 2).
EricDub.histg("delts(ly)", 20, 6, 6);
// Takes the same variables but cut the distribution into 20 pieces, with color pink (color numbered 6) and on window # 6.
