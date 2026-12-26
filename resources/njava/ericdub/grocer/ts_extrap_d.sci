function ts_extrap_d()
    

global GROCERDIR
// load annual French GDP series from 1949 to 2010
load(GROCERDIR+'/data/Fra_GDP.dat')
// extrapolate the ts until year 2015 with values that start from the 2010 value (1775.9922) 
// and grow at a 1% rate 
GDP_new=ts_extrap(Fra_GDP,'2015a','level',1775.9922*cumprod(1.01*ones(5,1)))
// check the result running growthr(GDP_new)
disp(growthr(GDP_new))
// extrapolate the ts a at predefined growth rates (check the result by running: growthr(GDP_new))
GDP_new=ts_extrap(Fra_GDP,'2015a','growth rate',[1.02;1.01;1.015;1.015;1.02])
// extrapolate the ts adding 15 at each date (check the result by running: delts(GDP_new))
disp(growthr(GDP_new))
GDP_new=ts_extrap(Fra_GDP,'2015a','delta rate',15*ones(5,1))
disp(delts(GDP_new))
// load the Irish GDP from 1981 to 2016 and extrapolate Fench GDP until year
// with the Irish GDP growth rate (ok it does not make much sense on economic grounds!)
load(GROCERDIR+'/data/ire_gdp.dat')
GDP_new=ts_extrap(Fra_GDP,'2015a','series',IRE_GDP)
// check the result by running: growthr(GDP_new)-growthr(IRE_GDP))
disp(growthr(GDP_new)-growthr(IRE_GDP))

endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
