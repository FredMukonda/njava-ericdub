// drawx: draw an x axis for a graph which is readable whatever number of values it contains
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.run("""
scf()
plot2d([1:100],sin([1:100]/10),axesflag=0)
""");
EricDub.drawx(EricDub.eval("string([1:100])"), 1, 20, 3, -1, 1, 0, 6, 16).show();
// Example draws an x axis with range going from 1 to 100,
// a maximum number of chars on the axis equal to 20,
// a font size of 3 and at the axis is located at y=0.
