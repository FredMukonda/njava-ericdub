// wish_rnd: generate random wishart matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x = rand(100,5,'n'); xpx = x'*x; w = zeros(5,5); for i = 1:1000; w = +wish_rnd(xpx,10); end");
// Example taken from wish_d().
