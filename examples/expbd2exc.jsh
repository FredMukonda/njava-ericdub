// expbd2exc: export the content of a data base or a list of variables bd to a file that Excel can read
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.expbd2exc(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"), EricDub.eval("TMPDIR+'/mydata.txt'"));
// save on a file TMPDIR+'/mydata.txt' the variables 'rnet','ly', 'lp' and 'lm1' contained in the scilab file GROCERDIR+'data/bdhenderic.dat'

EricDub.load("bdhenderic");
EricDub.expbd2exc(List.of("rnet", "ly", "lp", "lm1"), EricDub.eval("TMPDIR+'/mydata.txt'"));
// same thing as previous example

EricDub.expbd2exc(EricDub.eval("GROCERDIR+'/data/bdhenderic.dat'"), EricDub.eval("TMPDIR+'/mydata.txt'"), ",",
    "transp");
// same thing as previous example, expect that decimal sperator is ',' instead of '.' and series are exported in columns and not in rows
