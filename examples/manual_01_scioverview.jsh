// The commands of chapter 1 of the manual of Grocer (scioverview)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("v=2+2");
EricDub.let("v", new double[][]{{1, 2, 3, 5}});
EricDub.let("a", 2);
EricDub.run("""
2+2
ans+2
""");
EricDub.let("v", new double[][]{{1, 2, 3, 5}});
EricDub.let("a", new double[][]{{4, 5, 1}, {-2, 0.5, 140}});
EricDub.run("""
%pi/2:%pi/4:%pi
linspace(%pi/2,%pi,3)
""");
EricDub.let("A", new double[][]{{1, 2, 3}, {4, 5, 6}});
EricDub.let("B", new double[][]{{2, 0, 1}, {1, 3, 5}});
EricDub.run("""
A*B'
A.*B
A .* B
A+1.5
""");
EricDub.let("s", "this is a string");
EricDub.let("m", new String[][]{{"a", "b"}, {"c", "d"}});
EricDub.let("s", "let's go!");
EricDub.run("""
M=evstr('B ./ A')
execstr(' M=B ./ A')
chap1_list=list(A,B,v,M,s)
T=tlist(['portfolio';'bonds';'shares'],25000,12234)
T('bonds')
A=[1:3;4:6];A(2,3)
A(2,3)=18
v=[1 2 3 5];v(3)=%e
v(5)=0
v=[v 0]
v=ones(1,5);v(1:4)=[1 2 %e 5];v(5)=0
v(2:4)=[]
v($)
v($+1)=3
chap1_list(3)
chap1_list($)
chap1_list(4)($,$)
chap1_list(7)=part(chap1_list(5),10:16)
chap1_list($+1)=part(chap1_list(5),10:16)
a=[%t %f %t ;%t %f %f]
[1:3;4:6]==ones(2,3)
[1:3;4:6] >3
resid=grand(50,1,'nor',0,1);
nw=0; for j=1:10; nw=nw+2*(1-j/11)*(resid(1:50-j)'*resid(j+1:50)); end
ls=list('apple','pear','apricot','plum');
l=length(ls); for i=l:-1:1; if part(ls(i),1)=='a' then; ls(i)=null(); end; end
""");
EricDub.get("ls").show();
EricDub.run("f=50; j=49 ; while j>0 then ; f=f*j; j=j-1; end");
EricDub.get("f").show();
EricDub.run("""
a=1;b=5;c=6;delta=b^2-4*a*c;
if delta >= 0 then v='the roots of a*x^2+b*x+c=0 are: '+string((-b-sqrt(delta))/2/a)+' and '+string((-b+sqrt(delta))/2/a);
else v='there is no real root to a*x^2+b*x+c=0';
end
""");
EricDub.get("v").show();
EricDub.let("traffic_light", "green");
EricDub.run("""
select traffic_light;
case 'green' then v='you may go on' ;
case 'yellow' then v='you must stop unless you are too close to the crossroad';
case 'red' then v='you must stop';
else v=' error: this is not the color for a traffic light'; end;
""");
EricDub.get("v").show();
EricDub.run("""
if delta > 0 then v='the roots of a*x^2+b*x+c=0 are: '+string((-b-sqrt(delta))/2/a)+' and '+string((-b+sqrt(delta))/2/a);
elseif delta == 0 then v='the only root of a*x^2+b*x+c=0 is: '+string(-b/2/a) ;
else v='there is no real root to a*x^2+b*x+c=0' ;
end
""");
EricDub.get("v").show();
EricDub.run("""
save(TMPDIR+'/mat.dat','A','B')
clear A
load(TMPDIR+'/mat.dat')
""");
EricDub.get("A").show();
EricDub.run("""
x=ones(500,500);
size(x)
""");
