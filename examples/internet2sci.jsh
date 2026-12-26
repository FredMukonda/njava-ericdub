// internet2sci: download a file from internet
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// internet2sci downloads a file from its address and gives it a name on the computer:
// OSNAME=getconfig()
// internet2sci('https://.../namq_gdp_k.tsv.gz','C:\data\namq_gdp_k.tsv.gz',OSNAME)
// the address printed in Grocer's help page (Eurostat's old bulk download) is closed; here a file of the package is copied instead
EricDub.internet2sci(EricDub.eval("('file:'+GROCERDIR)+'/data/bdhenderic.csv'"),
    EricDub.eval("TMPDIR+'/bdhenderic.csv'"), EricDub.eval("getconfig()")).show();
EricDub.run("disp(mgetl(TMPDIR+'/bdhenderic.csv',2))");
