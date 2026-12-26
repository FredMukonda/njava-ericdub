// olsc0: compute Cochrane-Orcutt ols Regression for AR1 errors; low level function where variables are already in a matrix form; only the final rho, beta and their successive values are provided
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(15,3,'nor',0,1)
y=x*ones(3,1)+autocum(grand(15,1,'nor',0,1),0.8)
[rho,b,it]=olsc0(y,x,100,%eps^(1/3))
""");
// In this example, the maximum # of iterations is set to 100 and the convergence criterion to %eps^(1/3).
