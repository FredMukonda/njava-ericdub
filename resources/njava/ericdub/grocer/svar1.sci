function [grocer_A,grocer_B,grocer_param]=svar1(rvar,def_A,def_B,grocer_init)

// PURPOSE: Switch from a VAR estimated in reduced form to a 
// structural VAR, such as:
// B*u=A*eps
// with:
// * u = (correlated) residuals from the reduced form
// * eps = (uncorrelated) structural residuals
// ------------------------------------------------------------
// INPUT:
// * rvar = rvar tlist returned by VAR
// * def_A = a string matrix, defining its non-zero elements as
//   constants or functions of the vector or parameters
//   - 'A(i,j) = numerical value (e.g: 'B(1,1)=1')
//   - 'A(i,j) = param(k)' (e.g: 'B(4,2)=param(3)')
// * Def_B = a string matrix, defining its non-zero elements as
//   constants or functions of the vector or parameters as for
//   A
//-------------------------------------------------------------
// OUTPUT:
// * grocer_A = a (nvar x nvar) matrix, the estimated A matrix
// * grocer_B = a (nvar x nvar) matrix, the estimated A matrix
// * grocer_param = a (n x 1) vector, collecting the estimated
//   parametrs of matrices A and B
//-------------------------------------------------------------
// Copyright Eric Dubois 2026
// http://grocer.toolbox.free.fr/grocer.html


[nargout,nargin]=argn(0)
global GROCERDIR ;
if ~isdir(GROCERDIR+'\tmp') then
    createdir(GROCERDIR+'\tmp')
end

global grocer_variables
// collect useful informations from the VAR results tlist
neqs=rvar('neqs')
sigma_u=rvar('sigma')
nparam=neqs*(neqs+1)/2

// tarnsform the definition of the B and A matrices 
def_A=strsubst(def_A,' ','')
def_A='grocer_'+strsubst(def_A,'param','grocer_param')
def_B=strsubst(def_B,' ','')
def_B='grocer_'+strsubst(def_B,'param','grocer_param')

grocer_def_B=def_B
grocer_def_A=def_A
for grocer_i=1:nparam
    grocer_def_B=strsubst(grocer_def_B,'('+string(grocer_i)+')','_'+string(grocer_i))
    grocer_def_A=strsubst(grocer_def_A,'('+string(grocer_i)+')','_'+string(grocer_i))
end
// define the function to minimize
textf=['function grocer_f=grocer_func(grocer_param)'; 'grocer_A=eye(neqs,neqs)'; 'grocer_B=zeros(neqs,neqs)';...
def_A;
def_B;
'grocer_f=vech(grocer_A*sigma_u*grocer_A''-grocer_B*grocer_B'')';
'endfunction'
]

mputl(textf,GROCERDIR+'\tmp\grocer_func.sci')
exec(GROCERDIR+'\tmp\grocer_func.sci',-1)

defj=['grocer_dA'+string(1:nparam)'+'=zeros('+string(neqs)+','+string(neqs)+')';
'grocer_dB'+string(1:nparam)'+'=zeros('+string(neqs)+','+string(neqs)+')']
grocer_ind=[]

for ind_A=1:size(grocer_def_A,'*')
   def_Ai=grocer_def_A(ind_A)
   indeq=strindex(def_Ai,'=')
   left_Ai=part(def_Ai,1:indeq-1)
   grocer_right=part(def_Ai,indeq+1:length(def_Ai))
   indp=find(grocer_right == 'grocer_param_'+string(1:nparam))
   if ~isempty(indp) then
       derivi=strsubst(left_Ai,'_A','_dA'+string(indp))
       defj=[defj;derivi+'='+derivi+'+1']
       grocer_ind=[grocer_ind ; indp]
   else
      grocer_indleft=strindex(grocer_right,'(')
      grocer_indright=strindex(grocer_right,')')
      grocer_right=strsubst(grocer_right,'(','_')
      grocer_right=strsubst(grocer_right,')','')
      grocer_ana=analyse_eq(grocer_right)
      for grocer_j=1:size(grocer_indleft,2)
         indp=part(grocer_right,grocer_indleft(grocer_j)+1:grocer_indright(grocer_j)-1)
         grocer_ind=[grocer_ind ; indp]
         derivj=deriv_eq(grocer_ana,'grocer_param_'+string(indp))
         defj=defj+''''+strsubst(left_Ai,'_A','_dA'+string(indp))+'='+strsubst(left_Ai,'_A','_dA'+string(indp))+'+'+derivj+''';'
      end
   end
end

for ind_B=1:size(grocer_def_B,'*')
   def_Bi=grocer_def_B(ind_B)
   indeq=strindex(def_Bi,'=')
   left_Bi=part(def_Bi,1:indeq-1)
   grocer_right=part(def_Bi,indeq+1:length(def_Bi))
   indp=find(grocer_right == 'grocer_param_'+string(1:nparam))
   if ~isempty(indp) then
       derivi=strsubst(left_Bi,'_B','_dB'+string(indp))
       defj=[defj ;  derivi+'='+derivi+'+1']
       grocer_ind=[grocer_ind ; indp]
   else
      grocer_indleft=strindex(grocer_right,'(')
      grocer_indright=strindex(grocer_right,')')
      grocer_right=strsubst(grocer_right,'(','_')
      grocer_right=strsubst(grocer_right,')','')
      grocer_ana=analyse_eq(grocer_right)
      for grocer_j=1:size(grocer_indleft,2)
         indp=part(grocer_right,grocer_indleft(grocer_j)+1:grocer_indright(grocer_j)-1)
         derivi=strsubst(left_Bi,'_B','_dB'+string(indp))
         derivj=deriv_eq(grocer_ana,'grocer_param_'+string(indp))
         defj=[defj;derivi+'='+derivi+'+'+derivj]
         grocer_ind=[grocer_ind ; indp]
      end
   end
end

grocer_indef=unique(grocer_ind)
nind=size(grocer_indef,1)
if nind ~= max(grocer_indef) then
    error('index of param vector greater than its size')
end

if nargin < 4 then
    grocer_init=0.01*ones(nind,1)
end

if nind > nparam then
   error('too many parameters ('+string(nind)+'): model is not identifed')

elseif nind == nparam then
   grocer_J_txt=['function grocer_J=grocer_Jac(grocer_param)'; 'grocer_A=eye(neqs,neqs)'; 'grocer_B=zeros(neqs,neqs)'; 'grocer_J=zeros('+string(nparam)+','+string(nparam)+')';
                def_A;def_B;defj; 'grocer_J(:,'+string(1:nparam)'+')='+ 'vech(grocer_dA'+string(1:nparam)'+'*sigma_u*grocer_A'''+ '-grocer_dB'+string(1:nparam)'+'*grocer_B'''+ '+grocer_A*sigma_u*grocer_dA'+string(1:nparam)'+ '''-grocer_B*grocer_dB'+string(1:nparam)'+''')';
               'endfunction']
     mputl(grocer_J_txt,GROCERDIR+'\tmp\grocer_Jac.sci')
      exec(GROCERDIR+'\tmp\grocer_Jac.sci',-1)
   [grocer_param,grocer_fsol,maxfsol]=newton_GS(grocer_init,grocer_func,grocer_Jac,sqrt(%eps),1e-10,0.02)

else
   for grocer_i=1:nind
      defj=[defj;'grocer_dinvB=-grocer_invB*grocer_dB'+string(grocer_i)+'*grocer_invB'';'; 'grocer_g('+string(grocer_i)+')=real(trace(grocer_invB*grocer_dB'+string(grocer_i)+ ')-trace(grocer_invA*grocer_dA'+string(grocer_i)+ ')+0.5*trace(grocer_dA'+string(grocer_i)+'''*grocer_invB''*grocer_invB*grocer_A*sigma_u)+'+ '+0.5*trace(grocer_A''*grocer_dinvB''*grocer_invB*grocer_A*sigma_u)'+ '+0.5*trace(grocer_A''*grocer_invB''*grocer_dinvB*grocer_A*sigma_u)'+ '+0.5*trace(grocer_A''*grocer_invB''*grocer_invB*grocer_dA'+string(grocer_i)+'*sigma_u))']
   end
   logL_txt=['function [grocer_f,grocer_g,ind]=grocer_logL(grocer_param,ind)'; 'grocer_A=eye(neqs,neqs)'; 'grocer_B=zeros(neqs,neqs)'; 'grocer_J=zeros('+string(nparam)+','+string(nparam)+')';
                def_A;def_B; 'grocer_g=zeros('+string(nind)+',1)'; 'grocer_invA=inv(grocer_A)'; 'grocer_invB=inv(grocer_B)'; 'grocer_f=real(log(det(grocer_B))-log(det(grocer_A))+'+ '0.5*trace(grocer_A''*grocer_invB''*grocer_invB*grocer_A*sigma_u))';...
                 defj;
                 'endfunction' ]
    mputl(logL_txt,GROCERDIR+'\tmp\grocer_logL.sci')
    exec(GROCERDIR+'\tmp\grocer_logL.sci',-1)
    

   [grocer_L0,grocer_param]=optim(grocer_logL,grocer_init)
               
end
grocer_A=eye(neqs,neqs)
execstr(def_A)
grocer_B=zeros(neqs,neqs)
execstr(def_B)

endfunction
// Modified for EricDub, NJava project, December 2026: continued lines joined
