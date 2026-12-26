// mat2latex: LaTex matrix or LaTex table representation of a scilab matrix
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.let("caption", "My beautiful LaTex table (\\%)");
EricDub.let("digits", new double[][]{{1, 2, 3}});
EricDub.run("""
n=4; k=3; mat=rand(n,k);
rowtit='r'+string(1:n)
 coltit='c'+string(1:k)
""");
EricDub.let("align", new String[][]{{"l", "c", "c", "r"}});
EricDub.run("""
float='!ht'
 path=TMPDIR+'/mlatex.tex'
""");
var mlatex = EricDub.mat2latex(EricDub.get("mat"), "caption=caption", "rowtit=rowtit", "coltit=coltit", "align=align",
    "digits=2", "path=path");

// Example taken from function mat2latex()
// Note that the alignment vector contains more elements than the matrix to convert as the first element is
// used to specify the alignment of the row title columns. When no row titles, column titles, caption are
// specified then a simple matrix is created. If the label option is used then the converted matrix is
// be numbered by LaTex.
