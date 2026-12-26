// readxlsx: read xls or xlsx files into Scilab
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// read the CPB World Trade monitor for June 2020 (downloaded from the CPB website)
// available in Grocer data folder
var S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'\\data\\CPB-World-Trade-Monitor-June-2020.xlsx'"));
// recover the content of the first sheet of the xlxs file
EricDub.let("S", S);
EricDub.run("S1=S.sheets(1);");
// recover the text cells
EricDub.run("S1_txt=S1.text;");
// recover the value cells
EricDub.run("S1_val=S1.value;");
// read only the inpro_out sheet
S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'\\data\\CPB-World-Trade-Monitor-June-2020.xlsx'"), "inpro_out");
// which can be done also as follows
S = EricDub.readxlsx(EricDub.eval("GROCERDIR+'\\data\\CPB-World-Trade-Monitor-June-2020.xlsx'"), 2);
S.show();
