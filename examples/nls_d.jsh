// nls_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("smpt");
EricDub.run("timer();");
EricDub.bounds("1980a", "1999a");
// first example where intial values are given by the user, coefficient not
// (so nls determines that a1 and a2 are the coefficient to estimate)
// and an option ('maximum # of calls to the function and iterations 100) is set
// (see maxlik for a list of options)
var r = EricDub.nls("smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)", "init=[0.5;0.5]",
    "opt_optim=,'ar',200,100");
EricDub.run("t=timer();");
System.out.println();
EricDub.run("write(%io(2),'time elapsed: '+string(t)+' seconds','(a)')");
// now an example which shows the time lost with ts
// there are then -at least!- 3 solutions to improve the speed of nls
// when dealing with ts:
// 1) improve the representation of ts (but I don't know how!)
// 2) add an option in nls to let the user define the names of the
// ts used (here it would look like:
// [r]=nls('smptr/lagts(smptr)-1=a1+a2*(lagts(smptr)/lagts(2,smptr)-1-a1)',...
// 'init=[0.5;0.5]','ts=smptr')) and then let nls transform
// ts in vectors (that is automation of what is done below);
// it is feasible (it will need dealing with lagts, growthr, del and
// other funtions which use lags), but a little cumbersome and not elegant
// 3) perform a syntaxic analysis, which should moreover have the advantage to
// allow the achievment of an analytic derivation instead of a numerical one;
// very elegant, but cumbersome indeed!

var s = EricDub.series(EricDub.get("smptr"));
s.show();
EricDub.let("s", s);
EricDub.run("""
s0=s(3:22)
s1=s(2:21)
s2=s(1:20)
""");
r = EricDub.nls("s0 ./s1-1=a1+a2*(s1 ./s2-1-a1)", "init=[0.5;0.5]");
EricDub.run("t=timer();");
System.out.println();
EricDub.run("write(%io(2),'time elapsed: '+string(t)+' seconds','(a)')");
r.show();
