// seasdummy: transform a date in numerical presentation into its string format
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// creates a seasonal dummy variable on the period going
var m3 = EricDub.seasdummy(new String[]{"1970m1", "2007m3"}, 3);
m3.show();
// from the 1st month of 1970 until the the 3rd month of 2007, equal to 1 every third month
// of the year (on march therefore!) and 0 elsewhere.
// creates a seasonal dummy variable on the period going
var q1 = EricDub.seasdummy(new String[]{"1970q1", "2007q4"}, 1);
q1.show();
// from the 1st quarter of 1970 until the the last quarter of 2007, equal to 1 every first quarter and 0 elsewhere
