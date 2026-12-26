// extraptab: from a table (implicitly of stats...) filled for some values for the # of observations, calculate the corresponding values for n observations
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// a table: first column = number of observations, following columns = critical values
EricDub.let("tab1", new double[][]{{25, -3.75, -3, -2.63}, {50, -3.58, -2.93, -2.6}, {100, -3.51, -2.89, -2.58},
    {250, -3.46, -2.88, -2.57}});
EricDub.let("T", 80);
var critical1 = EricDub.extraptab(EricDub.get("tab1"), EricDub.get("T"));
critical1.show();
// (see schmiphi_tab)
