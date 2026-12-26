// remNaNs_spline: fills missing values (%nan) in an matrix using
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("xnan");

// replace NA values in X with a digital filter of order 5 (=2*2+1)
// in the numerator
var X_new1 = EricDub.remNaNs_spline(EricDub.get("X"), 1, 2);
X_new1.show();

// remove NA values in the last 2 rows and replace other NA values in X with
// a digital filter of order 5 (=2*2+1) in the numerator applied to
// interpolated data
var X_new2 = EricDub.remNaNs_spline(EricDub.get("X"), 2, 2);
X_new2.show();

// only remove NA values in the last 2 rows
var X_new3 = EricDub.remNaNs_spline(EricDub.get("X"), 3);
X_new3.show();

// replace other NA values in X with
// a digital filter of order 5 (=2*2+1) in the numerator applied to
// interpolated data
var X_new4 = EricDub.remNaNs_spline(EricDub.get("X"), 4, 2);
X_new4.show();
