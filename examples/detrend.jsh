// detrend: removes a polynomial trend of order p from the columns of y (called by an example of Grocer, but absent from it) * y = a (n x k) matrix * p = the order of the trend (-1: y is returned as it is)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x=grand(15,1,'nor',0,0.1)+[1:15]'");
var xdt = EricDub.detrend(EricDub.get("x"), 0);
xdt.show();
// simply demeans x

xdt = EricDub.detrend(EricDub.get("x"), 1);
xdt.show();
// detrends it by a linear trend

var dx = EricDub.tdiff(EricDub.eval("grand(50,2,'nor',0,1)"), 1);
EricDub.let("grocer_k", 2);
EricDub.let("f", 1);
EricDub.let("dx", dx);
var r0t = EricDub.detrend(EricDub.eval("trimr(dx,grocer_k,0)"), EricDub.get("f"));
r0t.show();
// taken from the function johansen detrends variable trimr(dx,grocer_k,0) by a trend of order f.
