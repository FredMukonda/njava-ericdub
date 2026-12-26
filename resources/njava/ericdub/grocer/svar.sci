function res=svar(rvar,Def_A,Def_B,varargin)

// PURPOSE: Switch from a VAR estimated in reduced form to a 
// sttuctural VAR, such as:
// B*u=A*eps
// with:
// * u = (correlated) residuals from the reduced form
// * eps = (uncorrelated) structural residuals
// ------------------------------------------------------------
// INPUT:
// * rvar = rvar tlist returned by VAR
// * Def_A = a string matrix, defining its non-zero elements as
//   constants or functions of the vector or parameters
//   - 'A(i,j) = numerical value (e.g: 'B(1,1)=1')
//   - 'A(i,j) = param(k)' (e.g: 'B(4,2)=param(3)')
// * Def_B = a string matrix, defining its non-zero elements as
//   constants or functions of the vector or parameters as for
//   A
//-------------------------------------------------------------
// OUTPUT:
// res = a results tlists with
// - res('meth') = 'structural var'
// - all results fieds of the original VAR results tlist
// - res('B matrix') = the calculated B matrix
// - res('A matrix') = the calculated A matrix
// - res('def B matrix') = the matrix defining B non-zero elements as
//   constants or functions of the vector or parameters
// - res('def A matrix') = the matrix defining A non-zero elements as
//   constants or functions of the vector or parameters
// - res('structural parameters') = the parameters that define the
//   calculated A and B matrices
//-------------------------------------------------------------
// Copyright Eric Dubois 2018
// http://dubois.ensae.net/grocer.html

grocer_prt=%t
grocer_nargin=length(varargin)
for grocer_i=1:grocer_nargin
 
   if typeof(varargin(grocer_i)) == 'string' then
      grocer_st=strsubst(varargin(grocer_i),' ','')
 
      if part(grocer_st,1:5) == 'init=' then
         grocer_init=str2vec(grocer_st)
  
      elseif grocer_st == 'noprint' then
         grocer_prt=%f
      end
   end
          
end
if exists('grocer_init','local') then
   [A,B,param]=svar1(rvar,Def_A,Def_B,grocer_init)
else
   [A,B,param]=svar1(rvar,Def_A,Def_B)
end

res=rvar
res('meth')='structural var'
res(1)($+1:$+6)=['B matrix';'A matrix';'structural parameters'; 'def A matrix';'def B matrix' ; 'contemporaneous impact matrix']
res('A matrix')=A
res('B matrix')=B
res('def A matrix')=Def_A
res('def B matrix')=Def_B
res('structural parameters')=param
res('contemporaneous impact matrix')=inv(A)*B

if grocer_prt then
   prt_svar(res,%io(2))
end

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
