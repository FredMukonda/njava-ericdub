// xlwrite: Write to Microsoft Excel spreadsheet file using Java
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("sheetName", "this_is_sheetname");
// Generate XLS file: titles, then numbers under them
EricDub.xlwrite(EricDub.eval("TMPDIR+'/test.xls'"),
    new String[][]{{"A Number", "Strings"}, {"1", "String Text"}, {"5", "Another very descriptive text"}},
    EricDub.get("sheetName"), "B3");
EricDub.xlwrite(EricDub.eval("TMPDIR+'/test.xls'"), new double[][]{{1, 2}, {5, 6}, {-6.26, 7}, {100000000, 8}},
    EricDub.get("sheetName"), "E4");
// Generate XLSX file
EricDub.xlwrite(EricDub.eval("TMPDIR+'/test.xlsx'"),
    new double[][]{{1, 2}, {5, 6}, {-6.26, 7}, {100000000, 8}}, EricDub.get("sheetName"), "B3");
EricDub.run("[numbers,text]=xlread(TMPDIR+'/test.xls',sheetName)");
