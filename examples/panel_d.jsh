// panel_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// The followig program uses the data from " Introduction to the Theory and Practice of
// Econometrics "(Judge, Hill, Griffiths, Lutkepohl and Lee) Second Edition.
// Chapter 11 pages 476-479 and pages 487-488, as an example to test the procedures for
// panel data estimation.

EricDub.load("judgepanel");   // Judge Example with Balanced Panel

EricDub.run("judgepanel('id')=evstr(judgepanel('id'));");
// Pooled Estimation
var r0 = EricDub.ppooled("y", EricDub.get("judgepanel"), "const");
r0 = EricDub.ppooled("y", EricDub.get("judgepanel"), "const", "hac=ccm");
r0 = EricDub.ppooled("y", EricDub.get("judgepanel"), "const", "hac=nw");

// Fixed Effects Estimation
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"));
var r1b = EricDub.pfixed("y", EricDub.get("judgepanel"), "hac=ccm");
var r1c = EricDub.pfixed("y", EricDub.get("judgepanel"), "hac=nw");
var r1m = EricDub.pfixed("y", EricDub.get("judgepanel"), "hac=mbb");

// Between Estimation
var r2 = EricDub.pbetween("y", EricDub.get("judgepanel"));

// Random Effects Estimation
var r3 = EricDub.prandom("y", EricDub.get("judgepanel"));

// Haussman Test
EricDub.phaussman(r1, r3);
r0.show();
