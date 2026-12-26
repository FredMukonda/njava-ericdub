function remNaNs_spline_d()
    
global GROCERDIR ;
load(GROCERDIR+'/data/xnan.dat')

// replace NA values in X with a digital filter of order 5 (=2*2+1) 
// in the numerator
X_new1=remNaNs_spline(X,1,2)

// remove NA values in the last 2 rows and replace other NA values in X with 
// a digital filter of order 5 (=2*2+1) in the numerator applied to
// interpolated data
X_new2=remNaNs_spline(X,2,2)

// only remove NA values in the last 2 rows 
X_new3=remNaNs_spline(X,3)

// replace other NA values in X with 
// a digital filter of order 5 (=2*2+1) in the numerator applied to
// interpolated data
X_new4=remNaNs_spline(X,4,2)


endfunction
// Modified for EricDub, NJava project, December 2026: file paths for every system
