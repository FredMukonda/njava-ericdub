// The commands of chapter 4 of the manual of Grocer (tsmat)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var tsm1 = EricDub.db2tsmat(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"));
tsm1.show();
EricDub.load("bdhenderic");
var tsm2 = EricDub.ts2tsmat("lm1", "ly", "lp", "rnet", "const");
tsm2.show();
var ts1 = EricDub.reshape(EricDub.eval("[1:10]"), "1a");
var ts2 = EricDub.reshape(EricDub.eval("2*[1:10]"), "1a");
EricDub.let("ts1", ts1);
EricDub.let("ts2", ts2);
var tsmat1 = EricDub.ts2tsmat("ts1", "ts2");
tsmat1.show();
tsmat1 = EricDub.reshape(EricDub.eval("[(1:10)',2*((1:10)')]"), "1a");
tsmat1.show();
EricDub.let("tsmat1", tsmat1);
EricDub.run("tsmat1('names')=['ts1';'ts2']");
var ts3 = EricDub.reshape(EricDub.eval("[1:10]^2"), "1a");
var ts4 = EricDub.reshape(EricDub.eval("log([2:11])"), "1a");
EricDub.let("ts3", ts3);
EricDub.let("ts4", ts4);
var tsmat2 = EricDub.ts2tsmat("ts3", "ts4");
tsmat2.show();
EricDub.let("tsmat2", tsmat2);
EricDub.run("""
tsmr=tsmat1/tsmat2
tsmr2=tsmat1/2
tsmr3=tsmat1^0.5
""");
EricDub.lagts(EricDub.get("tsmat1")).show();
EricDub.delts(EricDub.get("tsmat1")).show();
EricDub.lagts(4, EricDub.get("tsmat1")).show();
EricDub.subper(EricDub.get("tsmat1"), new String[]{"3a", "9a"}).show();
EricDub.run("tsmat1(3:9,:)");
EricDub.values(EricDub.get("tsmat1"), "4a").show();
EricDub.run("tsmat1(4,:)");
EricDub.tsmat2ts(tsm1);
EricDub.run("lm1");
EricDub.load("small_db");
EricDub.run("""
GDP = small_db('td_pib1',:)
GDP = small_db('td_pib1',['1990q1';'1999q4'])
""");
EricDub.load("small_db");
var small_ext = EricDub.tsmat_extrap(EricDub.get("small_db"), "demmon", new String[]{"2007q1", "2007q4"}, "growth rate", 0.01,
    "time", new String[]{"2007q1", "2007q4"}, "delta rate", 1, "trim1", new String[]{"2007q1", "2007q4"},
    "level", new double[]{1, 0, 0, 0});
EricDub.let("small_ext", small_ext);
EricDub.prt_tsmat("level", new String[]{"2006q1", "2007q4"}, List.of("small_ext"),
    new String[]{"demmon", "time", "trim1", "trim2"});
