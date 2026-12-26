// wish_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of random draws from a Wishart distribution

EricDub.let("ndraws", 1000);
EricDub.let("n", 100);
EricDub.let("k", 5);
EricDub.run("""
x = rand(n,5,'n');
xpx = x'*x;
xpxi = inv(xpx);
""");
EricDub.let("v", 10);

EricDub.run("""
w = zeros(k,k);
for i = 1:ndraws
  w = w+wish_rnd(xpx,v);
end
""");
System.out.println("mean of wishart should =");
EricDub.run("disp(v*xpx);");
System.out.println();

System.out.println("mean of wishart draws =");
EricDub.run("disp(w/ndraws);");
System.out.println();
