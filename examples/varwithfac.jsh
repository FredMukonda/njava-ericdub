// varwithfac: perform the estimation of a VAR models with factors as exogenous variables The model is: Y_t = sum{i=1:p}{A_i*Y_{t-i}}+sum{j=1:k}{lambda_j*F_t}+ui_t ARF(L)*F_t = MAF(L)*e_t
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
u=grand(250,1,'nor',0,1);
v=grand(250,3,'nor',0,1);
f=zeros(251,1);
y1=zeros(251,1);
y2=zeros(251,1);
y3=zeros(251,1);

for i=2:250
   f(i+1)=0.9*f(i)+u(i);
   y1(i+1)=-0.2*y1(i-1)+0.7*y1(i)+0.1*y2(i)+0.1*y3(i)+0.02*f(i+1)+0.01*v(i,1);
   y2(i+1)=-0.3*y2(i-1)+0.4*y1(i)+0.4*y2(i)+0.015*f(i+1)+0.01*v(i,2);
   y3(i+1)=-0.2*y3(i-1)+0.4*y1(i)+0.4*y3(i)+0.025*f(i+1)+0.01*v(i,3);
end
""");
var y1 = EricDub.reshape(EricDub.eval("y1(52:251)"), "2500q1");
var y2 = EricDub.reshape(EricDub.eval("y2(52:251)"), "2500q1");
var y3 = EricDub.reshape(EricDub.eval("y3(52:251)"), "2500q1");

EricDub.let("y1", y1);
EricDub.let("y2", y2);
EricDub.let("y3", y3);
var res = EricDub.varwithfac(2, new String[]{"y1", "y2", "y3"}, "0.9", EricDub.EMPTY);
