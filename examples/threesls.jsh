// threesls: computes Three-Stage Least-squares Regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x1 =  rand(100,1,'n')
x2 =  rand(100,1,'n')
x3 =  rand(100,1,'n')

evec =  rand(100    ,3,'n')
evec(:,2) = evec(:,3) +  evec(:,2)
""");
// create cross-eqs corr

// create simultaneously determined variables y1,y2
EricDub.run("""
y1=10+x1+evec(:,1)
y2=10+y1*0.5+x2*2+evec(:,2)
y3=10+y2*1.5+x2*3+x3*4+evec(:,3)
""");
var r = EricDub.threesls("y1=a1+b1*x1", "y2=a2+b2*x2+c2*y1", "y3=a3+b3*x3+c3*y2+d3*x2",
    "coef=a1;a2;a3;b1;b2;b3;c1;c2;c3;d3");

// Example taken from function threesls_d. The equations are 'y1=a1+b1*x1','y2=a2+b2*x2+c2*y1' and 'y3=a3+b3*x3+c3*y2+d3*x2'.
// Coefficients are a1, a2, a3, b1, b2, b3, c1, c2, c3, d3. Their name is given to the function through the input 'coef=a1;a2;a3;b1;b2;b3;c1;c2;c3;d3'.
