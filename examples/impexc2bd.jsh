// impexc2bd: importation of an excel file saved under csv format
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.impexc2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.csv'"), ";", "c:/example/bdhenderic.dat");
// Provided that the folder 'c:/example/' exists on your computer, provides the importation of date in file data/bdhenderic.csv into the Scilab file 'c:/example/bdhenderic.dat'. The separator is here ' ;'.

EricDub.impexc2bd(EricDub.eval("GROCERDIR+'/data/bdhenderic.csv'"), ";", "c:/example/bdhenderic.dat",
    "namena=:; ", "namedat=dates", "prefix=uk_");
// Allows various options: NA can be blanks or ':'; the dates are labelled dates (equivalent here to the default option, but other names are possible); each variable in the database will be prefixed uk_ (giving uk_lm1, uk_lp, uk_ly, uk_rnet).
