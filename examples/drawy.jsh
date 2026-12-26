// drawy: draw a y axis for a graph which is readable whatever number of values it contains
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var y0 = EricDub.drawy(EricDub.eval("[sqrt([1:12])',log([1:12])']"), 3, EricDub.EMPTY, 0, "l");

// Example draws an y axis associated with the values of the matrix [sqrt([1:12] log([1:12]).
// The font size is 3 and the axis is located at x=0, the direction of the tics is the left one. Lastly, drawy calculates the
// minimum y value to feed frunction drawx.
