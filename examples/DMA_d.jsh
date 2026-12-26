// DMA_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("us_modinf");
EricDub.run("""
lGDPDEFL=100*log(GDPDEFL)
lPCECC96=100*log(PCECC96)
lPRFI=100*log(PRFI)
lGDPC96=100*log(GDPC96)
lHOUST=log(HOUST)
""");
EricDub.bounds("1960q4", "2008q3");

var resdma = EricDub.DMA("delts(lGDPDEFL)", new String[]{"const", "delts(lagts(lGDPDEFL))", "delts(lagts(2,lGDPDEFL))"},
    new String[]{"lagts(UNRATE)", "delts(lagts(lPCECC96))", "delts(lagts(lPRFI))", "delts(lagts(lGDPC96))", "lagts(lHOUST)"},
    0.99, 0.99);
resdma.show();

// plot the number of expected variables
EricDub.let("resdma", resdma);
EricDub.run("pltdma_expnbvar(resdma)");
// plot the probabilities and expected coefficients
// of all variables
EricDub.run("pltdma_probvar(resdma,'all')");
// display the best model at some dates
EricDub.run("prtdma_bestmodel(resdma,['1988q3';'1993q3';'1998q3';'2003q3';'2008q3'],%io(2))");
resdma.show();
