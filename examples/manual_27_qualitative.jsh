// The commands of chapter 27 of the manual of Grocer (qualitative)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("probit_d");
var r = EricDub.probit("grade", "cte", "psi", "tuce", "gpa");
EricDub.load("gunther");
var res = EricDub.ologit("rrating", new String[][]{{"asset", "equ", "growth", "loa", "metro", "prl"}});
EricDub.run("""
x=[ones(300,1) grand(300,2,'nor',0,1)];
u=x*[0.5 -0.5;1 0;0 1]; pr=exp([zeros(300,1) u]); pr=pr./(sum(pr,'c')*ones(1,3)); w=rand(300,1);
y=1+bool2s(w > pr(:,1))+bool2s(w > pr(:,1)+pr(:,2));
""");
var results = EricDub.multilogit("y", "x");
