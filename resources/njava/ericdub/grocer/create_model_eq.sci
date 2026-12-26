function model_eq=create_model_eq(model,name_eq,name_endo)
 
// PURPOSE: create the model from an equation of a model
// ------------------------------------------------------------
// INPUT:
// * model = a model typed list created by the function
//   create_model
// * name_eq =  the name of the equation
// * name_endo = the name of the variable in the equation
//   that will be considered as endogenous
// ------------------------------------------------------------
// OUTPUT:
// * model_eq = a model tlist, the model created from the
//   selected equation
// ------------------------------------------------------------
// Copyright: Eric Dubois 2018
// http://grocer.toolbox.free.fr/grocer.html
 
 
[nargout,nargin]=argn(0)
 
ind_eq=find(model('name eq') == name_eq)
eq=model('equations')(ind_eq)
model_eq=create_emptymodel('name_endo')
model_eq('name eq')=name_eq
model_eq('equations')=eq
model_eq('name endo')=name_endo
 
if ~isempty(model('eq coeffs')) then
   ind_coeffs=find(model('eq coeffs')(:,ind_eq) ~= 0)
   model_eq('name coeff')=model('name coeff')(ind_coeffs)
   coeffs=tlist(['coeffs';model_eq('name coeff')])
   for i=1:size(ind_coeffs,2)
      coeffs(i+1)=model('coeffs')(ind_coeffs(i)+1);
   end
   model_eq('coeffs')=coeffs
else
   model_eq('name coeff')=[]
   model_eq('coeffs')=tlist(['coeffs'])
end
 
if ~isempty(model('eq params')) then
   ind_params=find(model('eq params')(:,ind_eq) ~= 0)
   model_eq('name param')=model('name param')(ind_params)
   params=tlist(['params';model_eq('name param')])
   for i=1:size(ind_params,2)
      params(i+1)=model('params')(ind_params(i)+1);
   end
   model_eq('params')=params
else
   model_eq('name param')=[]
   model_eq('params')=tlist(['params'])
end
 
ind_endos=find(model('eq endos')(:,ind_eq) ~= 0)
name_endos=model('name endo')(ind_endos)
name_exos_eq=name_endos(name_endos ~= name_endo)
 
ind_exos=find(model('eq exos')(:,ind_eq) ~= 0)
name_exos=model('name exo')(ind_exos)
name_exos_eq=[name_exos_eq ; name_exos(name_exos ~= name_endo)]
 
ind_resids=find(model('eq resids')(:,ind_eq) ~= 0)
name_resids=model('name resid')(ind_resids)
name_resids_eq=name_resids(name_resids ~= name_endo)
 
if isempty([name_endos(name_endos == name_endo) , name_exos(name_exos == name_endo) , name_resids(name_resids == name_endo)]) then
   error('variable '+name_endo+' is not in equation '+name_eq)
end
 
model_eq('name exo')=name_exos_eq
model_eq('name resid')=name_resids_eq
pause
model_eq=model_transf(model_eq)
 
endfunction
