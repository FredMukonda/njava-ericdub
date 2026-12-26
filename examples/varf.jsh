// varf: performs forecasting by the mean of a vector autogressive estimation
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("datajpl");
EricDub.bounds("1982m7", "1994m12");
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
EricDub.let("tennesse", tennesse);
EricDub.let("michigan", michigan);
EricDub.let("westvirginia", westvirginia);
EricDub.let("ohio", ohio);
EricDub.let("pennsyvlania", pennsyvlania);
EricDub.let("kentucky", kentucky);
EricDub.let("illinos", illinos);
EricDub.let("indiana", indiana);
var varjls = EricDub.VAR(2, "endo=illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia", "noprint");
var rf = EricDub.varf(varjls, "1995m12");
// Example taken from function varf_d().
// Forecast is done from the first out-of-sample period (1995m1) until 1995m12.
var ecmjls = EricDub.ecm(2, "endo=[illinos;indiana;kentucky;michigan;ohio;pennsyvlania;tennesse;westvirginia]",
    "exo_st=const", "noprint");
rf = EricDub.varf(ecmjls, new double[][]{{-1, 12}});
// Now, forecast is done from the last but one period (1994m11) until the 12th out-of-sample period (1995m12).
