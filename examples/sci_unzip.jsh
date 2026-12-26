// sci_unzip: unzip a file from Scilab
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// a zip file is made first with a file of the package, then unzipped
EricDub.run("sci_zip(GROCERDIR+'/data/bdhenderic.csv',TMPDIR+'/bdhenderic.zip')");
EricDub.sci_unzip(EricDub.eval("TMPDIR+'/bdhenderic.zip'"), EricDub.eval("TMPDIR+'/unzipped'")).show();
EricDub.run("mgetl(TMPDIR+'/unzipped/bdhenderic.csv',2)");
