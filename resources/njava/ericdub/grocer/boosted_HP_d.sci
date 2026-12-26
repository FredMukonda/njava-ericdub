function boosted_HP_d()
 
 
// this demo reproduces the upper panel of figure 7 in Phillips
// and Shi (2019): Boosting the Hodrick-Prescott Filter, 
// Cowles Foundation Discussion Paper NCowles Foundation Discussion Paper N° 2192  

global GROCERDIR
load(GROCERDIR+'/data/ire_gdp.dat')

// the standard hp filter 
[hpy1]=hpfilter(IRE_GDP,100)

// the boosted hp filter with adf option
[hpy2]=boosted_HP(IRE_GDP,100,'adf',1000,0.05)

// the boosted hp filter with bic option
[hpy3]=boosted_HP(IRE_GDP,100,'bic',1000)

pltseries('IRE_GDP-hpy1','IRE_GDP-hpy2','IRE_GDP-hpy3','leg=HP;ADF;BIC','thickn=[3;4;4]')

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
