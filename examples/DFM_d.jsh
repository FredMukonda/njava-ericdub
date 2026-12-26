// DFM_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 6 minutes.
EricDub.clear();   // an empty workspace

EricDub.load("fra_bs_sept25");
var data = EricDub.dblist(EricDub.eval("GROCERDIR+'\\data\\fra_bs_sept25.dat'"));
data.show();
EricDub.let("data", data);
EricDub.run("data_dfm=['growthr(PIB_7CH)' ; data(3:28) ]");
EricDub.bounds("1980m1", "2019m12");
EricDub.run("""
transf=list()
transf(1)=[1,2,3,2,1]
for i=2:27
   transf(i)=[]
end
i_idio=[0;ones(26,1)]
""");
var Res = EricDub.DFM_estimate(EricDub.get("data_dfm"), 1, 4, 1.0E-6, EricDub.get("transf"), EricDub.get("i_idio"));
Res.show();
