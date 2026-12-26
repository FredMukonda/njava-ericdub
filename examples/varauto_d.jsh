// varauto_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("varauto_d");

var gr_PIB = EricDub.growthr(EricDub.get("PIB_7CH"));
var gr_P3 = EricDub.growthr(EricDub.get("P3_D_7CH"));
var gr_P51 = EricDub.growthr(EricDub.get("P51_D_7CH"));
gr_P51.show();
var gr_P7 = EricDub.growthr(EricDub.get("P7_D_7CH"));
gr_P7.show();

var i1 = EricDub.date2num("2007q1");
var i2 = EricDub.date2num("2011q2");
EricDub.let("i1", i1);
EricDub.let("i2", i2);
EricDub.run("""
err1=zeros(i2-i1+1,4);
err2=err1;
rmse=zeros(2,4);
""");
EricDub.let("gr_PIB", gr_PIB);
EricDub.let("gr_P3", gr_P3);
EricDub.let("gr_P7", gr_P7);
EricDub.let("gr_P51", gr_P51);
EricDub.run("""
for i=i1:i2
   bounds('1977q1',num2date(i,4));
   rvar1=VAR(2,'endo=gr_PIB;gr_P3;gr_P51;gr_P7');
   rfvar1=varf(rvar1,num2date(i+4,4));
   fore1=rfvar1('prev_gr_PIB');
   err1(i-i1+1,:)=series(gr_PIB-fore1)';

   rautov=automatic(2,'estim=var','endo=gr_PIB;gr_P3;gr_P51;gr_P7');
   rvar2=autovar2var(rautov,'final model');
   rfvar2=varf(rvar2,num2date(i+4,4));
   fore2=rfvar2('prev_gr_PIB');
   err2(i-i1+1,:)=series(gr_PIB-fore2)';
end

rmse(1,1)=sqrt(mean0(err1(:,1).^2));
rmse(1,2)=sqrt(mean0(err1(:,2).^2));
rmse(1,3)=sqrt(mean0(err1(:,3).^2));
rmse(1,4)=sqrt(mean0(err1(:,4).^2));
rmse(2,1)=sqrt(mean0(err2(:,1).^2));
rmse(2,2)=sqrt(mean0(err2(:,2).^2));
rmse(2,3)=sqrt(mean0(err2(:,3).^2));
rmse(2,4)=sqrt(mean0(err2(:,4).^2));
""");
EricDub.let("mat2prt1_1", new String[]{"horizon", "standard VAR", "VAR automatically estimated"});
EricDub.run("""
mat2prt1_2='Q'+string(1:4);
mat2prt=[mat2prt1_1 [mat2prt1_2 ;string(rmse)]];
""");
EricDub.printmat(EricDub.get("mat2prt"), EricDub.eval("%io(2)"));
EricDub.get("rmse").show();
