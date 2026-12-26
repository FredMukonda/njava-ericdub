// nanvar: calculate the variance over non %nan values
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("X", new double[][]{{EricDub.NA, 1, EricDub.NA}, {EricDub.NA, 3, 2}, {EricDub.NA, 5, 4}});

var y = EricDub.nanvar(EricDub.get("X"));
y.show();
// provides y=2.5

y = EricDub.nanvar(EricDub.get("X"), "r");
y.show();
// provides y=[%nan,4,2]

y = EricDub.nanvar(EricDub.get("X"), "c");
y.show();
// provides y=[%nan;0.5;0.5]
