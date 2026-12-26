// tsmat_extrap: extrapolates variables of a tsmat
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the database small_db:
EricDub.load("small_db");
// extrapolate variables demmon with a 1% growth rate, time with a 1 increment and trim1
// (first quarter), with the values [1;0;0;0] over period ['2007q1';'2007q4']:
var small_ext = EricDub.tsmat_extrap(EricDub.get("small_db"), "demmon", new String[]{"2007q1", "2007q4"}, "growth rate", 0.01,
    "time", new String[]{"2007q1", "2007q4"}, "delta rate", 1, "trim1", new String[]{"2007q1", "2007q4"},
    "level", new double[]{1, 0, 0, 0}, "petfx", new String[]{"2007q1", "2007q4"}, "av growth rate", 8, "petfm",
    new String[]{"2007q1", "2007q4"}, "series", "petfx");
// note here that the values of one variable can be exatrapolated by the values of an extrapolated variable
// provided that variable used for extrapolation has itself been put before the one to extrapolate
// check that the new values have been taken into account in the new database and that
// this is not the case for variable trim2:
EricDub.let("small_ext", small_ext);
EricDub.prt_tsmat("level", new String[]{"2006q1", "2007q4"}, List.of("small_ext"),
    new String[]{"demmon", "time", "trim1", "petfx", "petfm", "trim2"});
