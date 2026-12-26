// DFM_estimate: estimate a dynamic factor model (DFM) with series of potential different frequencies
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 6 minutes.
EricDub.clear();   // an empty workspace

// load the French GDP and business surveys available in September 2025
EricDub.load("fra_bs_sept25");
var data = EricDub.dblist(EricDub.eval("GROCERDIR+'\\data\\fra_bs_sept25.dat'"));
data.show();
// recover the data: the growth rate of GDP and the 26 baalnces used by
// Insee to build the French business climate
EricDub.let("data", data);
EricDub.run("data_dfm=['growthr(PIB_7CH)' ; data(3:28) ]");
EricDub.bounds("1980m1", "2019m12");
EricDub.run("transf=list()");
// set the weight of the current and lagged factor in the GDP equation
EricDub.run("transf(1)=[1,2,3,2,1]");
// no wieghting scheme for the other variables
EricDub.run("""
for i=2:27
   transf(i)=[]
end
""");
// perform the DFM estimation using the data listed above, one factor, 4 lags for the
// factor equation, the weight defined above, 1e-6 as convergence criterion and AR(1)
// for all monthly residuals
var Res = EricDub.DFM_estimate(EricDub.get("data_dfm"), 1, 4, 1.0E-6, EricDub.get("transf"),
    EricDub.eval("[0;ones(26,1)]"));
