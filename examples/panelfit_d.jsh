// panelfit_d: a demonstration of Grocer
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// The followig program uses the data from " Introduction to the Theory and Practice of
// Econometrics "(Judge, Hill, Griffiths, Ltkepohl and Lee) Second Edition.
// Chapter 11 pages 476-479 and pages 487-488, as an example to test the procedures for
// panel data estimation and display adjustement.

EricDub.load("judgepanel");   // Judge Example with Balanced Panel

// Fixed Effects Estimation
var r1 = EricDub.pfixed("y", EricDub.get("judgepanel"));

// Compute adjustement
var rfit = EricDub.panelfit(r1, EricDub.get("judgepanel"));
