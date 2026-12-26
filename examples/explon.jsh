// explon: explode n lists of variables into matrices, names and define corresponding bounds
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("""
[mats,names,prests,b]=explon(list('delts(lm1-lp)',list('delts(lp)','cte'),list('rnet','lagts(1,lm1-lp-ly)')),['endogenous' 'exogenous' 'instruments'])
y=mats(1)
x=mats(2)
z=mats(3)
namey=names(1)
namex=names(2)
namez=names(3)
""");
// See how the matrices and names are recovered after the call to explon (functions iv, ms_reg and many others work so)
