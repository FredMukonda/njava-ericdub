// The commands of chapter 20 of the manual of Grocer (panel)
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("judgepanel");
EricDub.run("judgepanel");
EricDub.load("DataFex");
var pdb = EricDub.paneldb(new String[]{"ze", "jp", "uk"}, new String[]{"rmmkt", "cpic"}, "bounds=['1994m1' '2002m12']");
EricDub.load("judgepanel");
EricDub.pfixed("y", EricDub.get("judgepanel"));
EricDub.pfixed("y", EricDub.get("judgepanel"), "x=x");
EricDub.pfixed("y", EricDub.get("judgepanel"),
    EricDub.eval("'nameid='+strcat('individual # '+string(1:size(unique(judgepanel('id')),'*')),';')"));
EricDub.run("yy=judgepanel('x')(:,1); xx=judgepanel('x')(:,2); ind=judgepanel('id')");
EricDub.pfixed("yy", "xx", "id=ind");
EricDub.pfixed("yy", "xx", "id=ind", "defname=paul;john;georges;ringo");
EricDub.pbetween("y", EricDub.get("judgepanel"));
EricDub.prandom("y", EricDub.get("judgepanel"));
EricDub.prandom("y", EricDub.get("judgepanel"), "glsmeth=swamy");
EricDub.prandom("y", EricDub.get("judgepanel"), "glsmeth=nerlove");
EricDub.ppooled("y", EricDub.get("judgepanel"), "cte");
var r1m = EricDub.pfixed("y", EricDub.get("judgepanel"), "hac=mbb");
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"), "noprint");
var r2 = EricDub.prandom("y", EricDub.get("judgepanel"), "noprint");
var rfit = EricDub.panelfit(r1, EricDub.get("judgepanel"));
EricDub.load("DataFex");
EricDub.let("lco", new String[]{"ze", "jp", "ca", "uk", "sw", "nw", "sd", "dk"});   // names of countries
var uspic = EricDub.delts(12, EricDub.get("uscpic"));
EricDub.let("r2", r2);
EricDub.let("rfit", rfit);
EricDub.let("uspic", uspic);
EricDub.let("pdb", pdb);
EricDub.let("r1m", r1m);
EricDub.let("r1", r1);
EricDub.run("""
for i=1:size(lco,1)
    execstr(lco(i)+'pic = delts(12,log('+lco(i)+'cpic))')
    execstr(lco(i)+'dlxrate =delts(log('+lco(i)+'xrate))')
    execstr(lco(i)+'dlxrate1 =delts(lagts(log('+lco(i)+'xrate)))')
end
""");
EricDub.let("lvar", new String[]{"money", "rmmkt", "pic"});   // list of name of variable
EricDub.run("""
for n=1:size(lco,1)
  for l = 1:size(lvar,1)
    if lvar(l) == 'money' then
      execstr(lco(n)+lvar(l)+'_s = log('+lco(n)+lvar(l)+'/us'+lvar(l)+')') ;
    elseif lvar(l) == 'pic' | lvar(l) == 'rmmkt' then
      execstr(lco(n)+lvar(l)+'_s = '+lco(n)+lvar(l)+'-us'+lvar(l)) ;
    end
  end
end
""");
EricDub.let("lvar", new String[]{"dlxrate", "dlxrate1", "money_s", "rmmkt_s", "pic_s"});   // list of  new variables
pdb = EricDub.paneldb(EricDub.get("lco"), EricDub.get("lvar"), "bounds=['1994m1';'2002m12']");
EricDub.cdtest("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "lm_homo");
EricDub.cdtest("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "lm_hetero");
EricDub.cdtest("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "cd_hetero");
var rp1 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "cce=meang");
var rp2 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "cce=pooled");
var rp3 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang");
var rp4 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang", "mglag=4");
var rp5 = EricDub.pcce("dlxrate", pdb, "x=[money_s;rmmkt_s;pic_s]", "yar=dlxrate1", "cce=meang", "mglag=4", "jackkn");
