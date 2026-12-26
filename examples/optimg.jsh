// optimg: Grocer optimization function
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
function valf=f(b,y,x)
    valf=sum((y-b(1)*(1-exp(-b(2)*x)))^2)
endfunction

function [valf,valg,ind]=fg(b,ind)
    valf=sum((y-b(1)*(1-exp(-b(2)*x)))^2)
    valg=2*[-(1-exp(-b(2)*x)) -b(1).*x.*exp(-b(2)*x)]'*(y-b(1)*(1-exp(-b(2)*x)));
endfunction

y=[10.07 14.73 17.94 23.93 29.61 35.18 40.02 44.82 50.76 55.05 61.01 66.40 75.47 81.78]'
x=[77.6 114.9 141.1 190.8 239.9 289 332.8 378.4 434.8 477.3 536.8 593.1 689.1 760]'
""");
// (Misra1a, one of the NIST reference problems)
EricDub.run("""
[valf,b1,valg]=optimg(f,fg,[500;0.0001])
[valf,b1,valg]=optimg(f,fg,[500;0.0001],',''ar'',1e6,1e6',',%eps,1e6',%eps)
""");
// Example 1 minimizes function f with optimg default values and [500;0.0001] as starting values.
// Example 2 minimizes function f and [500;0.0001] as starting values, 1E6 for the maximum allowed
// number of calls to the function to minimize, 1E6 for the maximum number of iterations allowed in optim,
// %eps for the convergence criterion and 1E6 for the maximum number of iterations and %eps for the global
// convergence criterion of the absolute mean of the gradient.
