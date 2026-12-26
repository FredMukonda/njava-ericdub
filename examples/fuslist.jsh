// fuslist: make the fusion between the vectors of a list
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
vec1=1:2:7;
vec2=0:2:8
""");
var numx3 = EricDub.fuslist(List.of(EricDub.get("vec1"), EricDub.get("vec2")));
numx3.show();
