// olspec1: perform ordinary least-squares and standard specification test (Chow in-sample stability tests computed at 50% and 90% of the sample; Doornik and Hansen normality test; heteroskedasticity test called 
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.run("""
[y,namey,x]=explouniv('delts(lm1-lp)',['delts(lp)','delts(lagts(1,lm1-lp-ly))','rnet','lagts(1,lm1-lp-ly)','cte'],['1964q3';'1989q2'])
names=tlist(['names';'jbnorm';'doornhans';'hetero_sq';...
     'chowtest';'predfailin';'arlm';'reset'],'Jarque and Bera',...
     'Doornik and Hansen','hetero x_squared','Chow',...
     'Chow pred. fail. ','AR','reset');
""");
var r = EricDub.olspec1(EricDub.get("y"), EricDub.get("x"), EricDub.get("names"), EricDub.eval("list()"),
    EricDub.eval("test_spec0"));
r.show();
// diplay the estimated parameters
r.get("beta").show();
// display the specifiaction tests results and the corresponding p-values
// note the olspec1 should be used only in other programs or for testing: olspec is the program to use if you want
// a more user-friendly function
r.get("spec_test").show();
