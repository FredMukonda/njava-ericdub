// nb_days_permonth: Calculates the number of a peculiar day (Monday, Tuesday...) of the week in selected months
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// performs the ts of the number of Mondays per month from 2000 to 2026
var nb_mondays_pm = EricDub.nb_days_permonth(new double[]{2000, 2026}, 1);
nb_mondays_pm.show();
