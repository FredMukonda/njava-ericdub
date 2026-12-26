// mat2latex_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// PURPOSE: Creates a LaTex table and store it
// demo proposed by Emmaunel Michaux
// http://grocer.toolbox.free.fr/grocer.html

EricDub.let("n", 5);
EricDub.let("k", 3);
EricDub.run("mat=rand(n,k);");
// defines properties of the table
EricDub.let("caption", "My beautiful LaTex table (\\%)");
EricDub.let("digits", new double[][]{{2, 2, 2}});
EricDub.run("""
rowtit='r'+string(1:n);
coltit='c'+string(1:k);
""");
EricDub.let("align", new String[][]{{"l", "c", "c", "c"}});
EricDub.run("float='!ht';");
EricDub.let("path", "SCI\\macros\\grocer\\db\\mlatex.tex");

var mlatex = EricDub.mat2latex(EricDub.get("mat"), "caption=caption", "rowtit=rowtit", "coltit=coltit", "align=align",
    "digits=digits", "path=path");

EricDub.run("write(%io(2),'The resulting file is located in+ '+path,'(a)');");
