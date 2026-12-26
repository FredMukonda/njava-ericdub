function Res=DFM_d()

global GROCERDIR ;    
load(GROCERDIR+'/data/fra_bs_sept25.dat')
data=dblist(GROCERDIR+'\data\fra_bs_sept25.dat')
data_dfm=['growthr(PIB_7CH)' ; data(3:28) ]

bounds('1980m1','2019m12')
transf=list()
transf(1)=[1,2,3,2,1]
for i=2:27
   transf(i)=[]
end
i_idio=[0;ones(26,1)]
Res=DFM_estimate(data_dfm,1,4,1e-6,transf,i_idio)

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
