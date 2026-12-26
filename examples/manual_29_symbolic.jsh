// The commands of chapter 29 of the manual of Grocer (symbolic)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var reseq = EricDub.analyse_eq("1.524");
reseq.get("type").show();
reseq.get("val").show();
reseq = EricDub.analyse_eq("x");
reseq.get("type").show();
EricDub.run("global grocer_predefined;           grocer_predefined=['y'; 'z']");
reseq = EricDub.analyse_eq("y");
reseq.get("type").show();
reseq.show();
reseq = EricDub.analyse_eq("sin(x)");
reseq.get("type").show();
reseq.get("name func").show();
reseq.get("input").show();
reseq.get("input").show();
reseq = EricDub.analyse_eq("-x");
reseq.get("type").show();
reseq.get("operator").show();
reseq.get("rhs").show();
reseq = EricDub.analyse_eq("(x)");
reseq.get("type").show();
reseq.get("exp").show();
reseq = EricDub.analyse_eq("x*a");
reseq.get("type").show();
reseq.get("operator").show();
reseq.get("lhs").show();
reseq.get("rhs").show();
reseq = EricDub.analyse_eq("y- exp(-b1*x)/(b2+b3*x)");
reseq.show();
EricDub.let("eq", "y - exp(-b1*x)/(b2+b3*x)");
var an_eq = EricDub.analyse_eq(EricDub.get("eq"));
EricDub.let("an_eq", an_eq);
EricDub.run("[eqd,reseq_d]=deriv_eq(an_eq,'b1');");
EricDub.get("eqd").show();
EricDub.let("x", 2);
EricDub.let("b1", 0.1);
EricDub.let("b2", 1);
EricDub.let("b3", 2);
EricDub.run("-(-x)    .*exp(-b1      .*x)   ./(b2 +b3     .*x)");
EricDub.add_derivative("myfunc", "myderiv");
