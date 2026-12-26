// add_derivative: add a derivative to the list of analytic ones
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
function y=myfunc(x)
y=x+2*sin(x)
endfunction

function y=myderiv(x)
y=1+2*cos(x)
endfunction
""");
EricDub.add_derivative("myfunc", "myderiv");
