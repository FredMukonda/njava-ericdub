// The commands of chapter 32 of the manual of Grocer (print graph)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
var rols = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "cte",
    "noprint");
EricDub.let("a", 4);
EricDub.prtres(rols);
EricDub.run("foutput=file('open',TMPDIR+'/he.txt','unknown');");
EricDub.prtres(rols, EricDub.get("foutput"));
EricDub.run("""
file('close',foutput);
mat=rand(5,3); [n,k]=size(mat);
""");
EricDub.let("caption", "My beautiful LaTex table (\\%)");
EricDub.let("digits", new double[][]{{1, 1, 1}});
EricDub.run("""
rowtit='r'+string(1:n);
coltit='c'+string(1:k);
""");
EricDub.let("align", new String[][]{{"l", "c", "c", "c"}});
EricDub.run("""
float='!ht';
path=TMPDIR+'/mlatex.tex';
""");
var mlatex = EricDub.mat2latex(EricDub.get("mat"), "caption=caption", "rowtit=rowtit", "coltit=coltit", "align=align",
    "digits=2", "path=path");
EricDub.run("""
scf(1)
plot2d([1:12], [sqrt([1:12])' log([1:12])'])
clf(); plot2d([1:12],[sqrt([1:12])' log([1:12])'],axesflag=0);
drawaxis(x=1:12,y=0,dir='d',val=['jan' 'feb' 'mar' 'apr' 'may' 'jun' 'jul' 'aug' 'sep' 'oct' 'nov' 'dec']) ; drawaxis(x=1,y=[0:0.4:3.6],dir='l')
""");
EricDub.load("bdhenderic");
EricDub.histg("delts(ly)", 10, 2, 1);
EricDub.histg(EricDub.eval("delts(ly)"), 15, new double[][]{{0.8, 0.8, 0.8}});
EricDub.pltseries0(EricDub.eval("[sqrt([1:12])',log([1:12])']"), 0, "",
    new String[][]{{"jan", "feb", "mar", "apr", "may", "jun"}, {"jul", "aug", "sep", "oct", "nov", "dec"}}, 1);
EricDub.load("bdhenderic");
EricDub.pltseries("ly+lp-lm1", "rnet");
EricDub.pltseries("ly+lp-lm1", "rnet", "yaxis=[1 2]");
EricDub.pltseries("ly+lp-lm1", "rnet", "yaxis=[1 2]", "thickn=[2 3]", "color=[2 5]");
EricDub.pltseries("ly+lp-lm1", "rnet", "yaxis=[1                      2]", "thickn=[2    3]", "color=[2    5]",
    "bars=[0 1]");
EricDub.load("bdhenderic");
EricDub.load("DataFex");
EricDub.mpltseries("zermmkt", "delts(12,log(zecpic))", "jprmmkt", "delts(12,log(jpcpic))", "ukrmmkt",
    "delts(12,log(ukcpic))", "usrmmkt", "delts(12,log(uscpic))", "nseries=2", "ncol=2", "yaxis=[1,2]",
    "window=1");
EricDub.histo_ts("delts(lm1)", 2, "M1 growth rate", 1);
EricDub.histo_ts("delts(lm1)", EricDub.eval("2+(3*bool2s(series(delts(lm1)<0)))"), "M1 growth rate", 1);
EricDub.let("x0", new double[][]{{0.1, 0.1, 0.3}});
EricDub.let("x", EricDub.EMPTY);
EricDub.run("""
for i=1:19
n=cdfnor('X',0,1,0.05*i,1-0.05*i)
   x=[x ; x0+[0.28 0.33 0.37] * n]
end
x=[0.64*ones(19,1) x]
""");
EricDub.fan_chart(EricDub.get("x"), EricDub.eval("['2008T'+string(1:4)]"), 15, "blue");
EricDub.pltseries("ly+lp-lm1", "rnet");
EricDub.run("""
h1=gcf()
h1.background=5
h1.background=-2
h2=h1.children(1)
h3=h1.children($)
h4=h3.children($)
h5=h4.children(1)
h5.foreground=5
""");
EricDub.pltseries("ly+lp-lm1", "rnet", "color=[1 5]");
EricDub.run("""
h5.mark_style=1;h5.mark_foreground=5
h6=h2.children
h7=h6.children($)
h7.foreground=5; h7.mark_style=1;h7.mark_foreground=5
""");
EricDub.font_title(4);
