function forec=DFM_forecast(res,date_for)

// PURPOSE: forecast data estimated by a dynamic factor model
// (DFM) 
// ------------------------------------------------------------
// INPUT:
// * res = a DFM results tlist
// * date_for = either a string, the forecast horizon or a 
//  (2 x 1) string vector, collecting the first and last 
//  forecasted dates
// ------------------------------------------------------------
// OUTPUT: 
// * forec = a tsmat, collecting the forecasts
// ------------------------------------------------------------
// Copyright: Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html
// ------------------------------------------------------------
// REFERENCES:
// - Bańbura, M., and Modugno, M. (2014). "Maximum
// likelihood estimation of factor models on datasets with
// arbitrary pattern of missing data”, Journal of Applied
// Econometrics, 29(11), 133–160
// - Delle Chiaie, S., Ferrara, L., and Giannone, D. (2022).
// "Common factors of commodity prices"", Journal of Applied 
// Econometrics, 37(3), 461–476

A=res('A')
C=res('C')
Q=res('Q')
R=res('R')
Z_0=res('Z_0')
V_0=res('V_0')
boundsvar=res('bounds')
[fore$,fq1]=date2num_fq(date_for($))
[bounds$,fq2]=date2num_fq(boundsvar($))
if fq1 ~= fq2 then
   error('forecast frequency not consistent with estimation frequency')
end
if size(date_for,'*') == 1 then
   nfor=fore$-bounds$
   date_for=[num2date(bounds$+1,fq1) ; date_for]
elseif size(date_for,'*') == 2 then
   nfor=fore$-date2num(date_for(1))+1
else 
   error('not an available # of dates in arg # 2: '+string(size(date_for,'*')))
end
X=res('X_est')
y=[X ; %nan*ones(nfor, size(X,2))]

Zsmooth =(DFM_runKF(y',A,C,Q,R,Z_0,V_0))';
x_sm0 = repmat(res('Wx'),nfor,1).*(Zsmooth($+[1-nfor:0],:)*C')+repmat(res('Mx'),nfor,1);
x_sm=x_sm0
idx_notransf=res('idx_notransf')
n_notransf=size(idx_notransf,'*')
x_sm(:,idx_notransf)=x_sm0(:,1:n_notransf)
x_sm(:,res('idx_transf'))=x_sm0(:,n_notransf+1:$)

nb_factors=res('nb_factors')
if nb_factors == 1 then
   names_tsmat=[res('names')','factor']
else
   names_tsmat=[res('names')','factors #'+string(1:res('nb_factors'))]
end
forec=tlist(['tsmat';'freq';'dates';'series';'names'],...
fq1,fore$+[1-nfor:0]',[x_sm,,Zsmooth($+[1-nfor:0],1:res('nb_factors'))],...
names_tsmat)

write(%io(2),'results of the forecast made by DFM_forecast')

if size(names_tsmat,2) > 20 then
   prt_tsmat('level',date_for,'forec','all',4)
end

endfunction
