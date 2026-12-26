// The commands of chapter 3 of the manual of Grocer (ts)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.def_basets(new double[][]{{1, 1}, {2, 1}, {4, 1}, {12, 1}, {1, 10}},
    new String[]{"da", "w", "a", "h", "q", "m", "d"});
EricDub.def_basets(new double[][]{{1, 1}, {2, 1}, {4, 1}, {12, 1}, {1, 10}, {1, 5}},
    new String[]{"da", "w", "a", "h", "t", "m", "d", "g"});
EricDub.def_dailyform(3, 2, 1, "-");
EricDub.def_dailyform(1, 2, 3, "/");
EricDub.run("vec=[1:15]; date='2000/07/01';");
EricDub.def_dailyform(3, 2, 1, "/");
var ts = EricDub.reshape(EricDub.get("vec"), EricDub.get("date"));
ts = EricDub.reshape(EricDub.get("vec"), EricDub.get("date"), "w");
EricDub.let("ts", ts);
EricDub.run("vec=[1:15];date='2000/07/01';ts=reshape(vec,date,'w');");
ts = EricDub.reshape(EricDub.get("vec"), EricDub.get("date"), "my beautiful time series");
ts = EricDub.reshape(EricDub.eval("[1:20]"), "2000a", "my beautiful time series");
ts.show();
EricDub.run("""
ts1=reshape([1:24],'1a'); ts2=reshape(2*[1:10],'18a');tsr=ts1+ts2
tsr4=ts1/ts2
tsr8=ts2/2
tsr9=ts2^0.5
""");
EricDub.lagts(EricDub.get("tsr")).show();
EricDub.delts(EricDub.get("tsr")).show();
EricDub.lagts(4, EricDub.get("tsr")).show();
EricDub.subper(EricDub.get("tsr"), new String[]{"19a", "23a"}).show();
EricDub.def_basets(new double[][]{{1, 1}, {2, 1}, {4, 1}, {6, 1}, {12, 1}, {1, 10}},
    new String[]{"da", "w", "a", "h", "q", "b", "m", "d"});
var x = EricDub.reshape(EricDub.eval("[1:10]"), "1978q1");
x.show();
var y = EricDub.q2m(x);
y.show();
y = EricDub.q2m(x, 0);
y.show();
y = EricDub.q2m(x, 2);
y.show();
EricDub.load("Fra_GDP");
var GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "level", EricDub.eval("1775.9922*cumprod(1.01*ones(5,1))"));
GDP_new.show();
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "growth rate", new double[]{1.02, 1.01, 1.015, 1.015, 1.02});
GDP_new.show();
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "delta rate", EricDub.eval("15*ones(5,1)"));
GDP_new.show();
EricDub.load("ire_gdp");
GDP_new = EricDub.ts_extrap(EricDub.get("Fra_GDP"), "2015a", "series", EricDub.get("IRE_GDP"));
GDP_new.show();
EricDub.dummy(new String[]{"1980q1", "1983q4"}, "1982q2").show();
EricDub.dummy(new String[]{"1980q1", "1983q4"}, new String[]{"1982q1", "1982q4"}).show();
EricDub.seasdummy(new String[]{"1980q1", "1983q4"}, 1).show();
EricDub.values(EricDub.get("tsr"), "20a").show();
EricDub.values(EricDub.get("tsr"), new String[]{"20a", "22a"}).show();
EricDub.ts2vec(EricDub.get("tsr"), "19a", "20a", "22a", "23a").show();
EricDub.prtts(EricDub.get("ts1"), EricDub.get("ts2"), EricDub.get("tsr"));
EricDub.run("""
[dn,fq]=date2num_fq('1985q1')
[dn,fq]=date2num_fq('1985/04/12')
[dn,fq]=date2num_fq('1985/04/12','w')
""");
EricDub.num2date(725109, new double[][]{{365, 1}}).show();
EricDub.overlay(EricDub.get("ts1"), EricDub.get("ts2")).show();
EricDub.overlay(EricDub.get("ts2"), EricDub.get("ts1")).show();
EricDub.extrap(EricDub.get("ts1"), EricDub.get("ts2")).show();
