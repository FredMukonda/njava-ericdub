function plt_crossvalid(res,win,errorbars,varargin)
    
global GROCERDIR ;
 
// load the parameters that determines the fonts
load(GROCERDIR+'/param/param_g.dat')
y=res('y')

nargin=length(varargin)
[nobs,ny]=size(y)
// set default values
secondaxis=%f
style=[1:ny]
styleg=6
bars=zeros(ny,1)
x0=[1 nobs]
x0given=%f
ydeb=[]
just_scale=%f
thickn=ones(ny,1)
xlab=[]
ylab=[]
font_axis=3
font_xlabel=2
font_ylabel=2
style_title=6
reverse=zeros(ny,1)
ntics=[]
ninter=[]
wsize=[]
y0=[]
y_1=[1:ny]
y_2=[]
sep='.'
shade=[]
grid=%T
miny1=[]
maxy1=[]
miny2=[]
maxy2=[]
leg=%f

cv=res('cross validation')
lambda=res('lambda')
nlambda=size(lambda,1)
cve=cv('cve')
min_x0=int(min(x0))
max_x0=int(max(x0))

if size(cv('cve'),2) == 1 then
    scf(win)
    drawlater()
    plot2d([1:nlambda]',cve,2,axesflag=0)
    y_axis=[min(cve-cv('cvse')),max(cve+cv('cvse'))]
    
    if errorbars == 'on'  then
       errbar([1:nlambda]',cve,cv('cvse'),cv('cvse'))
    end
    g=gcf()
    gc=g.children
    seg=gc.children(1)
//    seg.segs_color=2*ones(1,nlambda)
    [y0,scale]=drawy(y_axis,font_axis,y0,1,'l',%f,reverse(1),sep,grid,miny1,maxy1)
    drawx(string(lambda),1,ref_nbinter,font_axis,y0,0,0)
    ga=gca()
    hx=ga.x_label
    hx.text='$\lambda$'
    hx.font_size=4
    hx.auto_position='off'
    hx.position=[nlambda/2,1.12*scale(1)-0.12*scale($)]
    
    hy=ga.y_label
    hy.text='cross-validated deviance'
    hy.font_size=4
    hy.auto_position='off'
    hy.position=[-nlambda/20,(2*scale(1)+scale($))/3]
    
//    ga=gca()
//    arect=ga.margins;
//    xmin=arect(1);xmax=1-arect(2);ymin=-1+arect(4);ymax=-arect(3);
//    dy = ymax-ymin ;
//    yOffset = dy / 60 ;
//    ga.margins=[xmin;arect(2);arect(4);arect(3)+0.05+ 2 * yOffset ]
    drawnow()

end

endfunction
