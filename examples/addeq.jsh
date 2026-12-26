// addeq: add equations to a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small
EricDub.load("small");

// add the equation 'cb' to the model small, without recalculating all
// stuff needed to simulate the model and save the result in a new model
// called small2
var small2 = EricDub.addeq(EricDub.get("small"), "bottom", "cb", "cb=td_p6_d3-td_p7_d3", "notransf");
small2.show();
