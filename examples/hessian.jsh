// hessian: Computes finite symmetric difference Hessian
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// matrix of second derivatives of a function at a point (here the exact answer is [2 1;1 6*b(2)])
EricDub.run("deff('f=foo(b)','f=b(1)^2+b(1)*b(2)+b(2)^3')");
EricDub.hessian(EricDub.eval("foo"), new double[]{1, 2}, 1.0E-4).show();
