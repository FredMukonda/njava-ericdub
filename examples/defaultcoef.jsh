// defaultcoef: determines the list of default coefs names in a set of equations
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.defaultcoef("co", new String[]{"=", "+", "(", "-", "*"}, new String[]{"+", "-", "*", "/", ")"},
    "y=co1+co2*x1+(co3-co2)*x2").show();
// The coefficients are supposed prefixed by co, to be preceded by '=', '+', '(', '-' or '*' and followed by '+', '-', '*', '/', or ')';
// the equation is 'y=co1+co2*x1+(co3-co2)*x2'.
// and the result is:

// !co1   !
// !         !
// !co2   !
// !         !
// !co3   !

var grocer_namecoef = EricDub.defaultcoef("a", new String[]{"=", "+", "(", "-", "*"}, new String[]{"+", "-", "*", "/", ")"},
    "y1=a1+a2*x1", "y2=a3+a4*x2");
grocer_namecoef.show();
EricDub.let("grocer_namecoef", grocer_namecoef);
// Example taken from function sur.
