// expbd2xls: export the content of a data base or a list of variables bd to a xls or xlxs Excel file
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// export data form the Hendry and Ericsson databse in the sheet data of
// file bdhenderic.xls in the floder tmp of GROCER distribution
EricDub.expbd2xls(EricDub.eval("GROCERDIR+'\\data\\bdhenderic.dat'"), EricDub.eval("TMPDIR+'/bdhenderic.xls'"),
    "data");

EricDub.load("bdhenderic");
EricDub.expbd2xls(new String[][]{{"lm1", "lp", "ly", "rnet", "const", "trend"}},
    EricDub.eval("TMPDIR+'/bdhenderic.xls'"), "data2", true,
    new String[][]{{"log(m1)", "log(p)", "log(y)", "rnet", "constant", "trend"}});
