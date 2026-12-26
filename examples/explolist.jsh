// explolist: splits the list l1 in 2 lists containing the elements that do (l3) or do not (l1) verify the conditions contained in list l2
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
grocer_lx=list('ly','lp','noprint')
[grocer_lx,grocer_lnp]=explolist(grocer_lx,list('grocer_lx(i)==''noprint'''))
""");
