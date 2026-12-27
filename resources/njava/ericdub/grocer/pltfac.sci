function pltfac(res,win,notitle)

// PURPOSE: Factor density estimation using leave k-out
// (rejection prob.=tau)
//---------------------------------------------------------
// INPUT:
// * res = a 'factor density via leave k-out resampling' or
//   'Factor density estimation via bootstrapping' result 
//   tlist
// * win = the name of the graphic window (optional: if not
//   given, open a new window with the number next after 
//   the maximum one of alraedy open windows)
// * notitle = a boolean, at %t if the user does not want
//   any title (optionla: if not given, a default title is
//   displayed)
//---------------------------------------------------------
// OUTPUT: 
// nothing: results are plotted
//---------------------------------------------------------
// REFERENCE:  Knez, J., Litterman, R.B. y Scheinkman, J. (1994)
// """"Explorations into factors explaining money market returns"""",
// Journal of Finance, vol. 49, n. 5, p. 1861-1882.
//---------------------------------------------------------
// Copyright: Eric Dubois 2022
// http://grocer.toolbox.free.fr/grocer.html
 
global GROCERDIR ;
 
// load the parameters that determines the fonts
load(GROCERDIR+'/param/param_g.dat')
[nargout,nargin]=argn(0)
if nargin == 1 then
   win=[]
end
if isempty(win)
   nw=winsid()
   if isempty(nw) then
      win=1
   else
      win=max(nw)+1
   end
end

if nargin <=2 then
    notitle=%f
end

sers=res('factors')
if res('prests') then
   b=res('bounds')
   [d1,fq]=date2num_fq(b(1))
   [d2]=date2num_fq(b(2))
   scale=num2date([d1:d2]',fq)
else
   scale=[1:size(sers,1)]'
end

if notitle then
   tit=[]
else 
   tit=res('meth')
end

nfactors=size(sers,2)
if size(sers,2) == 1 then
   pltseries0(sers,0,tit,scale,win,'thickn=2')
else
   pltseries0(sers,0,tit,scale,win,'leg='+strcat('factor '+string(1:nfactors),';'),'thickn=2*ones(nfactors,1)')
    
end


endfunction
// Modified for EricDub, NJava project, December 2026: without dates the observations are numbered, not all called 0
