// The commands of chapter 26 of the manual of Grocer (factors)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
// This example takes about 8 minutes.
EricDub.clear();   // an empty workspace

EricDub.run("""
f=grand(100,2,'nor',0,1);
y1=f(:,1)+0.3*grand(100,1,'nor',0,1); y2=f(:,1)-f(:,2)+0.3*grand(100,1,'nor',0,1); y3=f(:,2)+0.3*grand(100,1,'nor',0,1);
""");
var r = EricDub.fac_pca(EricDub.eval("[y1,y2,y3]"), "snum=1:2", "pnum=2");
r = EricDub.fac_pca(EricDub.eval("[y1,y2,y3]"), "snum=1:2", "pnum=2", "stan");
EricDub.run("global GROCERDIR ; load(GROCERDIR+'/data/esp_yields.dat')");
var res = EricDub.fac_density_lko(EricDub.eval("esp_yields"), "stan");
EricDub.run("global GROCERDIR ; load(GROCERDIR+'/data/esp_yields.dat')");
res = EricDub.fac_density_lko(EricDub.eval("esp_yields"), "stan");
EricDub.run("global GROCERDIR ; load(GROCERDIR+'/data/esp_yields_unb.dat')");
res = EricDub.fac_pca_unbal(EricDub.eval("esp_yields_unb"), "stan");
EricDub.run("global GROCERDIR ; load(GROCERDIR+'/data/esp_yields.dat')");
res = EricDub.fac_ml(EricDub.eval("esp_yields"), "snum=3", "maxiter=100", "convcrit=1e-4");
EricDub.load("eu_survey");
r = EricDub.fac_kalman(new String[][]{{"EU_TOTA_1_BS_M", "EU_TOTA_2_BS_M", "EU_TOTA_4_BS_M", "EU_TOTA_5_BS_M"}},
    EricDub.eval("string([0.9;0])"), "0", List.of("0.1", "0.1", "0.1", "0.1"));
EricDub.pltfac_kalm(r, "stud");
EricDub.load("fra_bs_sept25");
// data now contains the names of the variables in the database
var data = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/fra_bs_sept25.dat'"));
data.show();
// the data_dfm vector contains the growth rate of GDP and the business survey balances
EricDub.let("data", data);
EricDub.run("data_dfm=['growthr(PIB_7CH)' ; data(3:28) ]");
// set the weight of the factors lags into GDP growth
EricDub.run("""
transf=list()
transf(1)=[1,2,3,2,1]
for i=2:27
   transf(i)=[]
end
""");
EricDub.bounds("1980m1", "2019m12");
res = EricDub.DFM_estimate(EricDub.get("data_dfm"), 1, 4, 1.0E-6, EricDub.get("transf"),
    EricDub.eval("[0;ones(26,1)]"));
var fac = EricDub.res2ts(res, "factors");
EricDub.let("fac", fac);
EricDub.ols("climate", "fac", "const");
EricDub.let("res", res);
EricDub.run("fac_sers=res('factors')(:,1)");
var fac_bounds = res.get("bounds");
fac_bounds.show();
EricDub.let("fac_bounds", fac_bounds);
fac = EricDub.reshape(EricDub.get("fac_sers"), EricDub.eval("fac_bounds(1)"));
fac.show();
EricDub.run("forec=DFM_forecast(res,'2020m3')");
