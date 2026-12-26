// theilbv: do Theil-Goldberger for bvar model (called by bvar.sci)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("""
y=explone(['lm1';'ly';'lp']); [nobs,neqs]=size(y); nlag=2; nx=1; i=1; tight=0.1; weight=1; decay=0.5;
for j=1:neqs do scale(j,1)=scstd(y(:,j),nobs,nlag); end
scale2=(ones(neqs,1)*scale')./(scale*ones(1,neqs))
ylag=mlagb(y,nlag); ymat=[ylag(nlag+1:nobs,:) ones(nobs-nlag,1)]; yvec=y(nlag+1:nobs,i);
""");
var bresult = EricDub.theilbv(EricDub.get("yvec"), EricDub.get("ymat"), EricDub.get("nlag"), EricDub.get("neqs"),
    EricDub.get("i"), EricDub.get("tight"), EricDub.get("weight"), EricDub.get("decay"), EricDub.get("scale2"),
    EricDub.get("scale"), EricDub.get("nx"));
bresult.show();
// Example taken from function bvar1. Should not have many other uses!
