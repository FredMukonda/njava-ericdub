// xlread: Read Microsoft Excel spreadsheet file using Java
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// read first sheet
EricDub.run("""
filename = GROCERDIR+'/data/bdhenderic.xls';
[numbers,text,raw] = xlread(filename)
""");
// a range of the first sheet
EricDub.run("[numbers,text,raw] = xlread(filename,\"A1:D4\")");
// read specified range of a sheet of an xlsx file
EricDub.run("filename = GROCERDIR+'/data/bdhenderic.xlsx';");
var numbers = EricDub.xlread(EricDub.get("filename"), 1, "B3:D6");
numbers.show();
// read specified range of a sheet given by its name
EricDub.run("[status,sheets] = xlinfo(filename);");
numbers = EricDub.xlread(EricDub.get("filename"), EricDub.eval("sheets(1)"), "B4:D14");
numbers.show();
// apply a function to the data
EricDub.run("deff('d=convert(d)','d=floor(100*d)')");
EricDub.let("numbers", numbers);
EricDub.run("numbers = convert(xlread(filename,sheets(1),'B4:D14'))");
