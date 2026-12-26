// pltseries0: plots series... (scilab function plot2d, but with some scilab parameters fixed and new possibilities, such as ts, the mixing of bars and curves, the possibility to have 2 different axes,...)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.pltseries0(EricDub.eval("[log(1:4)',sqrt(1:4)']"), EricDub.EMPTY, "example",
    new String[][]{{"winter", "spring", "summer", "autumn"}}, 1);

// draws a graph with an x axis representing the 4 seasons. Y matrix
// is [log(1:4)' sqrt(1:4)'], x axis is put at the minimum y value. Title is 'example' and graphic window is numbered 1.
