// paneldb: Build a panel tlist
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
var pdb = EricDub.paneldb(new String[]{"ze", "jp", "ca", "uk", "sw", "nw", "sd", "dk", "us"},
    new String[]{"lxrate", "money_s", "rmmkt_s", "pic_s"}, "bounds=['1994m1' '2002m12']");
// Example taken from function paneldb_d(): construct a panel tlist for 4 macroeconomic data observed on 9 countries.
