// xlinfo: Test if file is an Excel workbook file and get info
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
filename = GROCERDIR+'/data/bdhenderic.xls';
[status,sheets,wbformat] = xlinfo(filename)
filename = GROCERDIR+'/data/bdhenderic.xlsx';
[status,sheets,wbformat] = xlinfo(filename)
""");
