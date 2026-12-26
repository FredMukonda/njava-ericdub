function DFM_estimate_d()
    
global GROCERDIR ;    
// load the French GDP and business surveys available in September 2025
load(GROCERDIR+'/data/fra_bs_sept25.dat')
data=dblist(GROCERDIR+'\data\fra_bs_sept25.dat')
// recover the data: the growth rate of GDP and the 26 baalnces used by
// Insee to build the French business climate
data_dfm=['growthr(PIB_7CH)' ; data(3:28) ]

bounds('1980m1','2019m12')
transf=list()
// set the weight of the current and lagged factor in the GDP equation
transf(1)=[1,2,3,2,1]
// no wieghting scheme for the other variables
for i=2:27
   transf(i)=[]
end
// perform the DFM estimation using the data listed above, one factor, 4 lags for the 
// factor equation, the weight defined above, 1e-6 as convergence criterion and AR(1)
// for all monthly residuals
Res=DFM_estimate(data_dfm,1,4,1e-6,transf,[0;ones(26,1)])


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
