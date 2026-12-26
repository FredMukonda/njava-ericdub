function svar_d()


// provides a demon for function svar
// date are taken from Breitung J, Br¨uggemann R, and L¨utkepohl H (2004),
// Structural vector autoregressive modeling and  impulse responses,
// Applied Time Series Econometrics, Cambridge University Press

global GROCERDIR ;
load(GROCERDIR+'/data/breitung_et_al.dat')
var_breit=VAR(4,'endo=ly;lm;ir')

Def_A0=['A(2,1)=param(1)';'A(3,1)=param(2)';'A(3,2)=param(3)']
Def_B0=['B(1,1)=param(4)';'B(2,2)=param(5)';'B(3,3)=param(6)']
rsvar1=svar(var_breit,Def_A0,Def_B0)

Def_A0=['A(2,1)=param(1)';'A(2,3)=param(2)';'A(3,1)=param(3)']
Def_B0=['B(1,1)=param(4)';'B(2,2)=param(5)';'B(3,3)=param(6)']
rsvar2=svar(var_breit,Def_A0,Def_B0)

Def_A0=['A(2,3)=param(1)';'A(3,1)=param(2)']
Def_B0=['B(1,1)=param(3)';'B(2,2)=param(4)';'B(3,3)=param(5)']
rsvar3=svar(var_breit,Def_A0,Def_B0)


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
