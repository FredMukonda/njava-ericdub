// lagbounds: lag bounds in a regression
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.lagbounds(new String[]{"1985q2", "1997q4"}, 3).show();
// Provides the (2x1) vector:
// ['1986q1'
// '1997q4']

EricDub.let("grocer_boundsvarb", new String[]{"1985q2", "1997q4"});
EricDub.let("grocer_l", 2);
var grocer_boundsvar = EricDub.lagbounds(EricDub.get("grocer_boundsvarb"), EricDub.eval("(-grocer_l)-1"));
grocer_boundsvar.show();
EricDub.let("grocer_boundsvar", grocer_boundsvar);
// taken from function cadf
