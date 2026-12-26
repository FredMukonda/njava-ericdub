// prtvarf: prints the results of a var forecast on the file out
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");
var illinos = EricDub.reshape(EricDub.get("illinos"), "1982m1");
illinos.show();
var indiana = EricDub.reshape(EricDub.get("indiana"), "1982m1");
indiana.show();
var kentucky = EricDub.reshape(EricDub.get("kentucky"), "1982m1");
kentucky.show();
var michigan = EricDub.reshape(EricDub.get("michigan"), "1982m1");
michigan.show();
var ohio = EricDub.reshape(EricDub.get("ohio"), "1982m1");
ohio.show();
var pennsyvlania = EricDub.reshape(EricDub.get("pennsyvlania"), "1982m1");
pennsyvlania.show();
var tennesse = EricDub.reshape(EricDub.get("tennesse"), "1982m1");
tennesse.show();
var westvirginia = EricDub.reshape(EricDub.get("westvirginia"), "1982m1");
westvirginia.show();
EricDub.bounds("1982m7", "1994m12");
EricDub.let("tennesse", tennesse);
EricDub.let("michigan", michigan);
EricDub.let("westvirginia", westvirginia);
EricDub.let("ohio", ohio);
EricDub.let("pennsyvlania", pennsyvlania);
EricDub.let("kentucky", kentucky);
EricDub.let("illinos", illinos);
EricDub.let("indiana", indiana);
var varjls = EricDub.VAR(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "noprint");
EricDub.let("varjls", varjls);
EricDub.run("save(TMPDIR+'/varjls.dat','varjls')");
var rf = EricDub.varf(varjls, "1995m12", "noprint");

EricDub.prtvarf(rf, EricDub.eval("%io(2)"));
