// autocum: provides the vector (n x 1) or ts y such as: * y(t) = rho*y(t-1) + x(t) * y(t0) = x(t0) for the first observation t0
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("x", new double[]{1.2, 0.9, 1.3, 0.5, 1.25, 1.32});

var y = EricDub.autocum(EricDub.get("x"), 0.9);
y.show();
