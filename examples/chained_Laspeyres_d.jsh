// chained_Laspeyres_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("fra_cpi");
EricDub.bounds();
var fra_cpi_food2 = EricDub.chained_Laspeyres(new String[][]{{"fra_cpi_unprocfood", "fra_cpi_procfood"}},
    new String[][]{{"fra_cpi_w_unprocfood", "fra_cpi_w_procfood"}}, 2015);
fra_cpi_food2.show();
System.out.println("error in % between the reconstructed and true food cpi");
EricDub.let("fra_cpi_food2", fra_cpi_food2);
EricDub.run("disp(100*(fra_cpi_food2/fra_cpi_food-1))");
