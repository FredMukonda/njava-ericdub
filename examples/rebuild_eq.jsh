// rebuild_eq: from an 'equation' tlist, recover the corresponding equation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("load(GROCERDIR+'/param/symb_listfunc.dat')");
EricDub.let("vari", "x");
EricDub.let("eq", "a*x^2+b*sin(0.5*x)");
var an_eq = EricDub.analyse_eq(EricDub.get("eq"));
EricDub.let("an_eq", an_eq);
EricDub.run("deriv=deriv_eq1(an_eq,'x');");
var eqd = EricDub.rebuild_eq(EricDub.get("deriv"));
eqd.show();
// note that the function can be somehow simplified:
var eqds = EricDub.rebuild_eq(EricDub.eval("simplify_eq(deriv)"));
eqds.show();
