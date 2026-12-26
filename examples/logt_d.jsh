// logt_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of logistic distribution functions
// prints mean and variance of 1000 draws
// plots pdf,cdf,inverse

EricDub.let("n", 1000);

var tst = EricDub.logt_rnd(EricDub.get("n"), 1);

// mean should equal 0
EricDub.run("write(%io(2),'mean should = '+string(0),'(a)');");
EricDub.let("tst", tst);
EricDub.run("write(%io(2),'mean of draws = '+string(mean(tst)),'(a)');");
tst = EricDub.unif_rnd(EricDub.get("n"), -5, 5);

EricDub.let("tst", tst);
EricDub.run("tsort=gsort(tst,'g','i')");
var pdf = EricDub.logt_pdf(EricDub.get("tsort"));
EricDub.let("pdf", pdf);
EricDub.run("""
mtlb_plot(tsort,pdf);
xtitle('logistic pdf over -5 to 5',' ',' ');
halt();
""");
var cdf = EricDub.logt_cdf(EricDub.get("tsort"));
EricDub.let("cdf", cdf);
EricDub.run("""
mtlb_plot(tsort,cdf);
xtitle('logistic cdf over -5 to 5',' ',' ');
halt();
""");
EricDub.run("""
tst = rand(n,1,'u');
tsort=gsort(tst,'g','i')
""");
var x = EricDub.logt_inv(EricDub.get("tsort"));
EricDub.let("x", x);
EricDub.run("""
mtlb_plot(tsort,x);
xtitle('logistic quantiles',' ',' ');
""");
