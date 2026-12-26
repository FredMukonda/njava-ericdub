// easter_date: gives the Esater date for any year after 1583
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// get Easter date in year 2000
EricDub.run("[m_2000,d_2000]=easter_date(2000)");
// get Easter date in current year
EricDub.run("""
d=getdate()
[m_current,d_current]=easter_date(d(1))
""");
