// cadf_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// an example for cadf; note that the results are not exactly
// the same as in James Le Sage book; this is due to the use
// of the function inv by Le Sage, instead of the [q,r]
// decomposition. It is especially true for the adf tests,
// because there is a great amont of multicollinearity
// (see the cond indexes), but it also the case for the cadf
// test (where is the multicollinearity at the first stage
// see it by executing "r=cadf_d();" and then
// "prtuniv(r('cointrel'))"

EricDub.load("datajpl");
System.out.println();
System.out.println("--------------------------------------------------");
System.out.println("first test if the variable illinos has a unit root");
System.out.println("--------------------------------------------------");
System.out.println();
EricDub.adf("illinos", 0, 6);

System.out.println();
System.out.println("-------------------------------------------------");
System.out.println("then test if the variable indiana has a unit root");
System.out.println("-------------------------------------------------");
System.out.println();
EricDub.adf("indiana", 0, 6);

System.out.println();
System.out.println("-----------------------------------------------------------------");
System.out.println("lastly test if the variables illinos and indiana are cointegrated");
System.out.println("-----------------------------------------------------------------");
System.out.println();
var r = EricDub.cadf(0, 6, "illinos", "indiana");
r.show();
