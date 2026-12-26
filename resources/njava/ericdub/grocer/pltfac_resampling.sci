function pltfac_resampling(res,win,notitle)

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
[nargout,nargin]=argn(0)
sers=res('factors percentiles')
b=res('bounds')
[d1,fq]=date2num_fq(b(1))
[d2]=date2num_fq(b(2))
dat=num2date([d1:d2]',fq)

fan_chart(sers,dat,win,'blue')
if ~notitle then
   titl=res('meth')
   f_title=max(1,6  -floor(length(titl)/thresh))
   ga=gca() // get the current axis
   tit = ga.title  // get the handle of the title
   tit.text = titl  // set the title
   tit.font_size = f_title ; // change the font size

end 

endfunction
