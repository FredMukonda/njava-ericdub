// ericdub_your_data: your own data: growth and inflation of Zambia (World Bank)
// EricDub, a package of NJava, December 2026.
EricDub.clear();   // an empty workspace

// ===== Step 1: read a table; your own file works the same way =====
Table t = Table.read().csv(Pkg.dataDir("ericdub").resolve("zambia_1966_2024.csv").toString());
EricDub.use(t.selectColumns("growth", "inflation", "kwacha"), "1966a");      // time series that start in 1966

// ===== Step 2: work with them by name, as with any data base =====
EricDub.bounds("1970a", "2023a");
EricDub.pltseries("growth", "inflation", "title=Zambia: growth and inflation");
var u = EricDub.adf("growth", 1, 2);
var r = EricDub.ols("growth", "lagts(1,growth)", "lagts(1,delts(log(kwacha)))", "const");

// ===== Step 3: does the past of one variable help to predict the other? =====
var ty = EricDub.toda_yamamoto(1, 1, "growth", "log(kwacha)");   // kwacha per US dollar

// ===== Step 4: did the average growth rate change, and when? =====
var bp = EricDub.bai_perron(3, 0.15, "growth", "const");
bp.words("break_dates");

// ===== Step 5: one series typed by hand =====
var s = EricDub.timeSeries("mine", "2020q1", 1.2, 1.4, 1.1, 1.6, 1.9, 1.7);
s.show();
