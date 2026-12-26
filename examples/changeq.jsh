// changeq: replace equations with other ones in a model
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

// load the model small:
EricDub.load("small");
// remove the error correction term from equation 'td_p3m_d1':
var small2 = EricDub.changeq(EricDub.get("small"), "td_p3m_d1",
    EricDub.eval("(((((('delts(log(td_p3m_d1)) = '+'+c1p3md1''c*delts(log(td_b6_s143/td_p3m_d5))')+'+c2p3md1''c*delts(log(lagts(1,td_b6_s143)/lagts(1,td_p3m_d5)))')+'+c3p3md1''c*delts(log(lagts(2,td_b6_s143)/lagts(2,td_p3m_d5)))')+'+c4p3md1''c*delts(log(lagts(3,td_b6_s143)/lagts(3,td_p3m_d5)))')+'+c5p3md1''c*delts(lagts(2,r3m)-(lagts(2,td_p3m_d5)/lagts(6,td_p3m_d5)-1)*100)')+'+c6p3md1''c*delts(tcho)')+'+c0p3md1''c+p3m_d1_cale'"));
