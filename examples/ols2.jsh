// ols2: least-squares regression when variables looks like in the textbook more efficient than ols (but less user-friendly)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(15,3,'nor',0,1)
y=x*ones(3,1)+grand(15,1,'nor',0,1)
""");
var rols = EricDub.ols2(EricDub.get("y"), EricDub.get("x"));
rols.show();
