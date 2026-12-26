// The commands of chapter 7 of the manual of Grocer (generalities regression)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("date1", "1964q3");
EricDub.let("date2", "1989q2");
EricDub.bounds(EricDub.get("date1"), EricDub.get("date2"));
EricDub.bounds("1964q3", "1989q2");
EricDub.bounds("1901a", "1913a", "1919a", "1939a", "1946a", "2000a");
EricDub.bounds();
var exo1 = EricDub.reshape(EricDub.eval("grand(101,1,'nor',0,1)"), "1900a");
var exo2 = EricDub.reshape(EricDub.eval("grand(101,1,'nor',0,1)"), "1900a");
EricDub.let("exo2", exo2);
EricDub.let("exo1", exo1);
EricDub.run("endo=1+exo1-exo2+reshape(grand(101,1,'nor',0,1),'1900a');");
EricDub.bounds("1901a", "2000a");
EricDub.ols("endo", "exo1", "exo2");
EricDub.bounds();
EricDub.ols("endo", "exo1", "exo2");
EricDub.bounds();
EricDub.ols("endo", "exo1", "exo2", "dropna");
EricDub.ols("endo", "exo1", "exo2", "dummy(1974a)", "dropna");
var d74 = EricDub.dummy(new String[]{"1900a", "2000a"}, "1974a");
EricDub.let("d74", d74);
EricDub.ols("endo", "exo1", "exo2", "d74", "dropna");
var myresults = EricDub.ols("endo", "exo1", "exo2");
EricDub.let("myresults", myresults);
EricDub.run("myresults(1)");
myresults.get("dw").show();
EricDub.run("""
r=hendryericsson();dw=r('dw')
r=hendryericsson();resid=res2ts(r,'resid')
x=grand(10,3,'nor',0,1);
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars('x','exogenous');namexos
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars(x,'exogenous');namexos
dog=x(:,1);cat=x(:,2);mouse=x(:,3);
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars(['dog';'cat';'mouse'],'exogenous');namexos
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars('[dog cat mouse]','exogenous');namexos
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars('const','exogenous');namexos
[namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars(['dog';'const'],'exogenous');namexos
load(GROCERDIR+'/data/bdhenderic.dat'); [namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars(['lm1';'ly';'const'],'exogenous');namexos
load(GROCERDIR+'/data/bdhenderic.dat'); [namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars('delts(lm1)','exogenous');namexos
load(GROCERDIR+'/data/bdhenderic.dat'); [namexos,listts,vect,indts,indvec,indconst,nvar,listtsmat,indtsmat]=explovars('lagts(1,lm1)','exogenous');namexos
load(GROCERDIR+'/data/bdhenderic.dat'); bounds('1978q1','1978q4'); [y,namey,prests,b]=explone(['lm1' 'ly' 'lp'])
load(GROCERDIR+'/data/bdhenderic.dat'); bounds(); [y,namey,prests,b]=explone(list('lm1','ly',lp),['1979q1' ; '1979q4'],'prices')
""");
