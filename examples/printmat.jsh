// printmat: prints a matrix with aligned columns
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("x= grand(4,3,'nor',0,1)");
EricDub.let("labels", new String[][]{{"date\\variable", "junk", "variable", "unknown"}});
EricDub.run("mat2=[string(1:4)' string(x)]");
EricDub.printmat(EricDub.eval("[labels;mat2]"), EricDub.eval("%io(2)"));
