// inxpx: 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
x=grand(30,3,'nor',0,1)
y=x*[0.2;0.4;0.35]+grand(30,1,'nor',0,1)
""");
var m = EricDub.invxpx(EricDub.get("x"));
m.show();
