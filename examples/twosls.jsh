// twosls: computes Two-Stage Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x1 = rand(200,1,'n');
x2 = rand(200,1,'n');
evec = rand(200,2,'n');
""");
// create simultaneously determined variables y1,y2
EricDub.run("""
y1 =1+x1+evec(:,1);
y2 = 1+y1+x2+evec(:,2);
""");
var rt = EricDub.twosls("y1=a+b*x1", "y2=d+e*(y1-x2)+f*x2", "coef=a;b;d;e;f");

// Example taken from function twosls_d. The equations are 'y1=a+b*x1' and 'y2=d+e*(y1-x2)+f*x2'.
// Coefficients are a, b, d, e and f. Their name is given to the function through the input 'coef=a;b;d;e;f'.
