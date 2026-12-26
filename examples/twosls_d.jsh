// twosls_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: An example twosls
// USAGE: tsls_d

EricDub.let("nobs", 200);
EricDub.run("""
x1 = rand(nobs,1,'n');
x2 = rand(nobs,1,'n');
""");
EricDub.let("b1", 1);
EricDub.let("b2", 1);
EricDub.run("iota = ones(nobs,1);");
EricDub.run("""
y1 = zeros(nobs,1);
y2 = zeros(nobs,1);
evec = rand(nobs,1,'n');
""");
// create simultaneously determined variables y1,y2
EricDub.run("""
for i = 1:nobs
  y1(i,1) = iota(i,1)*1+x1(i,1)*b1+evec(i,1);
  y2(i,1) = iota(i,1)*1+y1(i,1)*1+x2(i,1)*b2+evec(i,1);
end
""");
var result2 = EricDub.iv("y2", "endo=y1", "exo=iota;x2", "ivar=iota;x1;x2");
var rt = EricDub.twosls("y1=a+b*x1", "y2=d+e*(y1-x2)+f*x2", "coef=a;b;d;e;f");
rt.show();
