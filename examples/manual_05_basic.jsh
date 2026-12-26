// The commands of chapter 5 of the manual of Grocer (basic)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

var S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'/data/CPB-World-Trade-Monitor-June-2020.xlsx'"));
S.show();
EricDub.let("S", S);
EricDub.run("""
S1=S.sheets(1);
S1_val=S1.value;
S1_txt=S1.text;
""");
S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'/data/CPB-World-Trade-Monitor-June-2020.xlsx'"), "inpro_out");
S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'/data/CPB-World-Trade-Monitor-June-2020.xlsx'"), 2);
EricDub.readxls2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.xls'"), EricDub.eval("TMPDIR+'/he.dat'"));
EricDub.dblist(EricDub.eval("TMPDIR+'/he.dat'")).show();
EricDub.dblist(EricDub.eval("TMPDIR+'/he.dat'"), "l>").show();
EricDub.dblist(EricDub.eval("TMPDIR+'/he.dat'"), "l**").show();
EricDub.dblist(EricDub.eval("TMPDIR+'/he.dat'"), ">m>").show();
EricDub.run("""
load(TMPDIR+'/he.dat')
sep=';'; mkdir(TMPDIR+'/myfolder');
""");
EricDub.impexc2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.csv'"), EricDub.get("sep"),
    EricDub.eval("TMPDIR+'/myfolder/bdhenderic.dat'"));
EricDub.impexc2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.csv'"), ";",
    EricDub.eval("TMPDIR+'/myfolder/bdhenderic.dat'"));
EricDub.run("load(TMPDIR+'/myfolder/bdhenderic.dat')");
EricDub.dblist(EricDub.eval("TMPDIR+'/myfolder/bdhenderic.dat'")).show();
EricDub.expbd2xls(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"),
    EricDub.eval("TMPDIR+'/tmp/bdhenderic.xls'"), "data");
EricDub.load("bdhenderic");
EricDub.expbd2xls(new String[][]{{"lm1", "lp", "ly", "rnet", "const", "trend"}},
    EricDub.eval("TMPDIR+'/tmp/bdhenderic.xls'"), "data2", true,
    new String[][]{{"log(m1)", "log(p)", "log(y)", "rnet", "constant", "trend"}});
EricDub.expbd2csv(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"),
    EricDub.eval("TMPDIR+'/myfolder/mydata.txt'"));
EricDub.load("bdhenderic");
EricDub.expbd2csv(List.of("rnet", "ly", "lp"), EricDub.eval("TMPDIR+'/myfolder/mydata.txt'"));
EricDub.load("bdhenderic");
EricDub.expbd2csv(List.of("rnet", "ly", "lp", "lm1"), EricDub.eval("TMPDIR+'/myfolder/mydata.txt'"), ",");
EricDub.run("""
strindex('x+ax1-y','x')
[truex,indx]=findobject('x+ax1-y','x',['+';'-';'*';'/';' ';'^';'('],...
['+' ;'-';'*';'/';' ';'^';')'])
[truex,indx,newstring]=findobject('x +ax1-y','x',['+' ;'-';'*';'/';' ';'^';'('],...
['+' ;'-';'*';'/';' ';'^';')'],%t)
[newstr,truevar]=strsubst_trueobj('x+ax1-y','x','z',['+';'-';'*';'/';'                        ';'^';'('],...
['+';'-';'*';'/';' ';'^';')'])
a=['a' ; 'b' ;'c'] ;b=['x' ; 'y'; 'z'];joinstr(a,'1=',b,'2;')+'2;'
""");
var nb_mondays_pm = EricDub.nb_days_permonth(new double[]{2025, 2026}, 1);
nb_mondays_pm.show();
