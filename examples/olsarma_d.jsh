// olsarma_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("n", 300);

EricDub.run("""
x=grand(n,3,'nor',0,1);
u=0.2*grand(n+4,1,'nor',0,1);
v=[u(1:3) ; zeros(n,1)];
for j=1:n
   v(j+3)=0.5*v(j+2)+0.2*v(j+1)+u(j+4)-0.4*u(j+3);
end

y=x*[1;1;1]+v(4:$);
""");
var r = EricDub.olsarma(new double[][]{{0, 0}}, 0, "y", "x");
r.show();
