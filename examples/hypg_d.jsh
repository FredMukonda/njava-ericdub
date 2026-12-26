// hypg_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: demo of Hypergeometric distribution functions
// prints mean and variance of 1000 draws
// plots pdf,cdf,inverse

EricDub.let("nobs", 1000);
EricDub.let("n", 10);
EricDub.let("K", 10);
EricDub.let("N", 50);
EricDub.run("timer();");
var tst = EricDub.hypg_rnd(EricDub.get("nobs"), EricDub.get("n"), EricDub.get("K"), EricDub.get("N"));
// mean should equal (n/N)*K
EricDub.run("write(%io(2),'mean should   = '+string(n/N*K),'(a)');");
EricDub.let("tst", tst);
EricDub.run("write(%io(2),'mean of draws = '+string(mean(tst)),'(a)');");
EricDub.run("hmean = n/N*K;");
// variance should equal ((nK)/N^2*(N-1))*(N-K)*(N-n)
EricDub.run("""
term1 = n*K;
term2 = N*N*(N-1);
term3 = (N-K)*(N-n);
""");
EricDub.run("""
write(%io(2),'variance should = '+string(term1/term2*term3),'(a)');
write(%io(2),'variance of draws = '+string(stdev(tst)^2),'(a)');
""");

EricDub.run("tsort=gsort(tst,'g','i')");
var pdf = EricDub.hypg_pdf(EricDub.get("tsort"), EricDub.get("n"), EricDub.get("K"), EricDub.get("N"));
EricDub.let("pdf", pdf);
EricDub.run("""
mtlb_plot(tsort,pdf);
xtitle('hyperg pdf, mean='+string(hmean),' ',' ');
halt();
""");

var cdf = EricDub.hypg_cdf(EricDub.get("tsort"), EricDub.get("n"), EricDub.get("K"), EricDub.get("N"));
EricDub.let("cdf", cdf);
EricDub.run("""
mtlb_plot(tsort,cdf);
xtitle('hyperg cdf,  mean='+string(hmean),' ',' ');
halt();
""");
EricDub.run("""
tst = rand(n,1,'u');
tsort = gsort(tst,'g','i');
""");

var x = EricDub.hypg_inv(EricDub.get("tsort"), EricDub.get("n"), EricDub.get("K"), EricDub.get("N"));
EricDub.let("x", x);
EricDub.run("""
mtlb_plot(tsort,x);
xtitle('hyperg quantiles, mean='+string(hmean),' ',' ');
""");
