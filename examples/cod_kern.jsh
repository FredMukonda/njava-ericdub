// cod_kern: divides the data into quantiles with a kernel method
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("BusinessSurvey");
var list_enq = EricDub.dblist(EricDub.eval("GROCERDIR+'/data/BusinessSurvey.dat'"));
list_enq.show();
EricDub.let("list_enq", list_enq);
var mat_enq = EricDub.explone(EricDub.eval("list_enq(1:($-1))"));
mat_enq.show();
var res = EricDub.cod_kern(mat_enq, new double[][]{{3, 0}});
res.show();
// This example takes the variables contained in the database BusinessSurvey
// (except for the last one, which is a summary of all others)
// and codes them into 3 quantiles.
