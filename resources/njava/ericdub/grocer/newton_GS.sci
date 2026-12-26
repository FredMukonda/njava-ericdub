function [x0,f0,maxf0]=newton_GS(x0,func,Jac,ftol,delx_tol,alphamin)

// PURPOSE: find the 0 of an equation using a variant of the
// Newton method
// ------------------------------------------------------------
// INPUT:
// * x0 = a (n x 1) vector of starting values
// * func = a function, whose 0 is searched
// * Jac = a function, performing the Jacobian of this function
// * ftol = the convergence criterion for the function value
// * delx_tol = the convergence criterion for the variation of
//   the input to the function
// ------------------------------------------------------------
// OUTPUT:
// * x0 = the value of the parameter at solution
// * f0 = the value of the function at solution
// ------------------------------------------------------------
// Copyright: Eric Dubois 2016
// http://dubois.ensae.net/grocer.html 
    
k=size(x0,1)    
f0=func(x0)
delx=1
delf=-1
maxf0=max(abs(f0))
maxf1=maxf0
xsol=x0
warning('off')
delf=0

while maxf1 > ftol & max(abs(delx)) > delx_tol 
   J0=Jac(x0);
   IJ0=inv(J0)
   IJ0_f0=IJ0*f0;
   y1=x0-IJ0_f0;
   Jy1=Jac(y1)
   IJy1=inv(Jy1)
   
   z1=x0-0.5*(IJ0_f0+IJy1*f0);
   x1=z1-IJy1*func(z1);
   try
      fx1=func(x1)
   
      maxf1=max(abs(fx1))
      if maxf1 < maxf0 then
         maxf0=maxf1
         delx=x1-x0
         x0=x1

      elseif max(abs(func(y1))) < maxf0 then
         maxf0=max(abs(func(y1)))
         delx=y1-x0
         x0=y1

      elseif max(abs(func(z1))) < maxf0 then
         maxf0=max(abs(func(z1)))
         delx=z1-x0
         x0=z1

      else 
         lambda=0.9
         while lambda > alphamin & maxf1 >= maxf0 then
            y1=x0-lambda*IJ0_f0
            maxf1=max(abs(func(y1)))
            lambda=lambda/2
         end
         maxf0=maxf1
         delx=y1-x0
         x0=y1
      end   
      f0=func(x0)

   catch
      alpha=0.5
      while alpha > alphamin
         try
            x1=x0-alpha*IJ0_f0
            f0=func(x1)
         catch
            alpha=alpha/2
         end
      end
      if alpha <= alphamin
         error('cannot improve convergence ')
      else
         maxf0=max(abs(f0))
         delx=x1-x0
         x0=x1

      end
   end
end
warning('on')

endfunction
