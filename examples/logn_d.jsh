// logn_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of log-normal distribution functions
// prints mean and variance of 1000 draws
// plots pdf,cdf,inverse

EricDub.let("n", 1000);
EricDub.let("a", 10);
EricDub.let("b", 2);

var tst = EricDub.logn_rnd(EricDub.get("a"), EricDub.get("b"), EricDub.get("n"), 1);

EricDub.let("tst", tst);
EricDub.run("ltst = log(tst);");
// mean should equal a
EricDub.run("""
write(%io(2),'mean should = '+string(a),'(a)');

write(%io(2),'mean of draws = '+string(mean(ltst)),'(a)');
""");
// variance should equal b
EricDub.run("""
write(%io(2),'variance should = '+string(b*b),'(a)');
write(%io(2),'variance of draws = '+string(stdev(ltst)^2),'(a)');
""");

tst = EricDub.unif_rnd(EricDub.get("n"), 0.1, 3);
EricDub.let("tst", tst);
EricDub.run("tsort=gsort(tst,'g','i')");
var pdf = EricDub.logn_pdf(EricDub.get("tsort"));
EricDub.let("pdf", pdf);
EricDub.run("""
mtlb_plot(tsort,pdf);
xtitle('log-normal pdf with mean=1, var=1',' ',' ');
halt();
""");

var cdf = EricDub.logn_cdf(EricDub.get("tsort"));
EricDub.let("cdf", cdf);
EricDub.run("""
mtlb_plot(tsort,cdf);
xtitle('log-normal cdf with mean=1, var=1',' ',' ');
halt();
""");
EricDub.run("""
tst = rand(n,1,'u');
tsort=gsort(tst,'g','i')
""");

var x = EricDub.logn_inv(EricDub.get("tsort"));
EricDub.let("x", x);
EricDub.run("""
mtlb_plot(tsort,x);
xtitle('log-normal quantiles with mean=1, var=1',' ',' ');
""");
