// dblist: gives the content of a database (simple but not elegant and, I presume, not efficient)
// The examples of its help page in Grocer.
// Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.; adapted for NJava in December 2026.
EricDub.clear();   // an empty workspace

EricDub.dblist(EricDub.eval("GROCERDIR+'/data/datajpl.dat'")).show();

// returns the content of James Le Sage database:

// !westvirginia  !
// !              !
// !tennesse      !
// !                !
// !pennsyvlania  !
// !                !
// !ohio          !
// !                !
// !michigan      !
// !                !
// !kentucky      !
// !                !
// !indiana       !

EricDub.dblist(EricDub.eval("GROCERDIR+'/data/datajpl.dat'"), ">enn>").show();

// returns the names in James Le Sage database that contain the string 'enn' in the middle of the name:

// !tennesse      !
// !              !
// !pennsyvlania  !

EricDub.dblist(EricDub.eval("GROCERDIR+'/data/datajpl.dat'"), "*enn****").show();

// returns the names in James Le Sage database that  has exactly 8 characters and contain the string 'enn' from the second character until the fourth:

// !tennesse      !
