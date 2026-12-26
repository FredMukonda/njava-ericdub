// iv1: compute instrumental variables estimation when all variables are in vector or matrix form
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
var riv = EricDub.iv1(EricDub.get("y2"), EricDub.get("y1"), EricDub.eval("[ones(200,1),x2]"),
    EricDub.eval("[ones(200,1),x1,x2]"));
riv.show();
// provides and stores into a tlist the results of the estimation of the regression of y2 onto y1, x2 and a constant, using x1, x2 and the constant as intruments
