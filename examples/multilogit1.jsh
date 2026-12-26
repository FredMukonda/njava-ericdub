// multilogit1: implements multinomial logistic regression Pr(y_i=j) = exp(x_i''bet_j)/sum_l[exp(x_i''bet_l)] where: i = 1,2,...,nobs j,l = 0,1,2,...,ncat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// the multilogit demo: 5 categories, a constant and 14 covariates
EricDub.let("nobs", 1000);
EricDub.let("nvar", 15);
EricDub.let("numcat", 5);
EricDub.run("""
x=[ones(nobs,1) rand(nobs,nvar-1,'normal')];
bet=[zeros(nvar,1),ones(nvar,numcat-1)];
P=exp(x*bet+0.1*rand(nobs,numcat,'normal'));
P=P./(sum(P,'c').*.ones(1,numcat));
cum_P=cumsum(P,'c'); u=rand(nobs,1,'uniform');
y=sum(bool2s(u*ones(1,numcat)>cum_P),'c');   // y takes values in (0,1,2,...,numcat-1)
grocer_init=zeros(nvar,numcat); grocer_maxit=100; grocer_tol=1e-6;
""");
var res = EricDub.multilogit1(EricDub.get("y"), EricDub.get("x"), EricDub.get("grocer_init"),
    EricDub.get("grocer_maxit"), EricDub.get("grocer_tol"));
res.show();
// Example taken from multilogit.
