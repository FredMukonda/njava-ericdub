// readxls2bd: importation of an excel file saved under csv format
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.readxls2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.xls'"), "mylibrary/bdhenderic.dat");
// provides the importation of data in file GROCERDIR+'/data/bdhenderic.xls into the Scilab file mylibrary/bdhenderic.dat.
