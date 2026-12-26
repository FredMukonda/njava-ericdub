// chained_Laspeyres: perform the aggregation of monthly series that are Laspeyres-type price indices and are computed as annual chain-indices with weights changing each year
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the data on French CPI
EricDub.load("fra_cpi");
// calculate the food CPI incdes as the aggregate of unprocessed food and processed food
var fra_cpi_food2 = EricDub.chained_Laspeyres(new String[][]{{"fra_cpi_unprocfood", "fra_cpi_procfood"}},
    new String[][]{{"fra_cpi_w_unprocfood", "fra_cpi_w_procfood"}}, 2015);
fra_cpi_food2.show();
// compare the result with the true index (note that because Insee pubslishes only rounded figures
// there amy be small differences between the 2 series)
System.out.println("error in % between the reconstructed and true food cpi");
EricDub.let("fra_cpi_food2", fra_cpi_food2);
EricDub.run("disp(100*(fra_cpi_food2/fra_cpi_food-1))");
