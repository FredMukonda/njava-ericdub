// recresid: compute recursive residuals
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(40,3,'nor',0,1);
y=x*ones(3,1)+grand(40,1,'nor',0,1);
""");
var vv = EricDub.recresid(EricDub.get("y"), EricDub.get("x"));
vv.show();
