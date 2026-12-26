// iv: compute instrumental variables estimation for a single equation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x1 = rand(200,1,'n');
x2 = rand(200,1,'n');

y1 = zeros(200,1);
y2 = zeros(200,1);
evec = rand(200,1,'n');
""");
// create simultaneously determined variables y1,y2
EricDub.run("""
y1 = 1+x1+evec;
y2 = 1+y1+x2+evec;
""");
EricDub.iv("y2", "endo=y1", "exo=const;x2", "ivar=const;x1;x2");
