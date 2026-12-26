// explouniv: explode endogenous and exogenous variables into matrices, names and define corresponding bounds
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.load("bdhenderic");
EricDub.bounds("1964q3", "1989q2");
EricDub.run("[y,namey,x,namexos,prests,boundsvarb]=explouniv('delts(lm1)',list('delts(ly)','delts(lp)','const'))");
// Provides:
// boundsvarb  =
// 63q2  !
// !                    !
// !1989q2  !
// prests  =
// T
// namexos  =
// !delts(ly)  !
// !               !
// !delts(lp)  !
// !               !
// !const      !
// x  =
// !   0.0390034    0.0047424    1. !
// !   0.0030870    0.0080163    1. !
// !   0.0209885    0.0138010    1. !
// !   0.0157089    0.0007787    1. !
// !   0.0137243    0.0135667    1. !
// ! - 0.0008068    0.0116560    1. !
// !   0.0229969    0.0083836    1. !
// ! - 0.0128250    0.0142634    1. !
// !   0.0068007    0.0083169    1. !
// !   0.0098162    0.0112869    1. !
// !   0.0112467    0.0060656    1. !
// !   0.0022278    0.0101358    1. !
// !   0.0016613    0.0131184    1. !
// !   0.0061426    0.0104237    1. !
// ! - 0.0007133    0.0085061    1. !
// !   0.0258513  - 0.0013986    1. !
// !   0.0005722    0.0128876    1. !
// !   0.0090065    0.0024707    1. !
// ! - 0.0002298    0.0074279    1. !
// !   0.0392895    0.0175068    1. !
// ! - 0.0156918    0.0192279    1. !
// !   0.0248690    0.0123366    1. !
// !   0.0084429    0.0134938    1. !
// ! - 0.0106325    0.0116452    1. !
// !   0.0074253    0.0079896    1. !
// delts(lm1)
// y  =
// !   0.0219412 !
// !   0.0050507 !
// !   0.0304794 !
