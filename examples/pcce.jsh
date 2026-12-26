// pcce: Pesaran et alii common correlated effects estimators for static and dynamic heterogeneous panel data models
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("DataFex");
EricDub.let("lco", new String[]{"ze", "jp", "ca", "uk", "sw", "nw", "sd", "dk", "us"});   // names of countries
// inflation and exchange rates, then differences with the United States
EricDub.run("""
for i=1:size(lco,1)
   execstr(lco(i)+'pic = delts(12,log('+lco(i)+'cpic))')
   execstr(lco(i)+'lxrate = log('+lco(i)+'xrate)')
   execstr(lco(i)+'dlxrate = delts('+lco(i)+'lxrate)')
   execstr(lco(i)+'dlxrate1 = lagts('+lco(i)+'dlxrate)')
end
for i=1:size(lco,1)
   execstr(lco(i)+'money_s = log('+lco(i)+'money/usmoney)')
   execstr(lco(i)+'rmmkt_s = '+lco(i)+'rmmkt-usrmmkt')
   execstr(lco(i)+'pic_s = '+lco(i)+'pic-uspic')
end
""");
var pdb = EricDub.paneldb(new String[]{"ze", "jp", "ca", "uk", "sw", "nw", "sd", "dk"},
    new String[]{"dlxrate", "dlxrate1", "money_s", "rmmkt_s", "pic_s"}, "bounds=['1994m1' '2002m12']");
// mean group estimator
var rp1 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "cce=meang");
// pooled estimator
var rp2 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "cce=pooled");
// mean group estimator with an AR part
var rp3 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang");
// mean group estimator with an AR part and 4 lags for the cross-sectionnal means of the regressors (to "whiten" residuals)
var rp4 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang", "mglag=12");
// with an AR part, 4 lags for the cross-sectionnal means of the regressors and an half-panel jackknife correction
var rp5 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang", "jackkn");
