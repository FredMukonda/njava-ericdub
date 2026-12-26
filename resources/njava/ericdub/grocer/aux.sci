function [vecQ] = aux(Q)

// Initialisation des variables de sortie (non trouvée dans les variables d'entrée)
vecQ = [];

// ! L.2: reshape(mtlb_double(Q),[4,1]) peut être remplacé par :
// !    --> reshape(Q,[4,1]) si Q n'est pas une matrice de chaînes de caractères.
// !! L.2: Attention : La fonction Matlab reshape() supprime les dimensions supérieures singletons, ce n'est pas le cas pour une matrice.
vecQ = matrix(mtlb_double(Q),[4,1]);
endfunction
