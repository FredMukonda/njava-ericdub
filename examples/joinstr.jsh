// joinstr: (similar to the one with the same name in portable troll) concatenate elements which can be strings or matrix of strings; when some arguments are vectors of string, then the function creates a string 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("namex", new String[][]{{"x1", "x2"}});
EricDub.let("namec", new String[][]{{"a1", "(a2-a1)"}});
var str = EricDub.joinstr(EricDub.get("namec"), "*", EricDub.get("namex"), "+");
str.show();
// returns str='a1*x1+(a2-a1)*x2'

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var res = EricDub.ols("lm1", "ly", "lp", "rnet", "const", "noprint");
EricDub.let("res", res);
EricDub.joinstr("(", EricDub.eval("res('namex')"), ")*(", EricDub.eval("string(res('beta'))"), ")+").show();
// takes the names of variables from, say, an ols regression, multiply each name by the value of the corresponding estimated coefficient and them adds all.
