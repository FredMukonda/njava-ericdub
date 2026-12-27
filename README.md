# ÉricDub

**The econometrics of Grocer, in Java.** ÉricDub is a package for [NJava](https://github.com/FredMukonda), the pure-Java
econometrics platform. It is named after Éric Dubois, who wrote [Grocer](http://dubois.ensae.net/grocer.html), the
econometric toolbox for Scilab, with Emmanuel Michaux and others. Scilab is not needed.

> **Grocer inside (c) Eric Dubois, Emmanuel Michaux et al.**
> ÉricDub is derived from Grocer and distributed under Grocer's licence: free of charge, for **non-commercial** use.
> A commercial use needs an authorisation of the authors of Grocer. See [LICENSE.txt](LICENSE.txt).

## Install

```java
xenoInstall("ericdub");                    // the name is typed without the accent
example("ericdub", "ericdub_first");       // a first tour
```

## A first regression

```java
EricDub.load("bdhenderic");                // UK money demand, Hendry and Ericsson (1991)
EricDub.bounds("1964q3", "1989q2");
var r = EricDub.ols("delts(lm1-lp)", "delts(lp)", "delts(lagts(1,lm1-lp-ly))", "rnet", "lagts(1,lm1-lp-ly)", "const");
r.vec("beta");                             // the coefficients, as double[]
r.num("rsqr");                             // one number
r.show();                                  // everything the result holds
```

Functions have the names and the arguments they have in Grocer, so its manual can be read next to this package. Variables
are given by name, with transformations if needed (`"delts(4,log(gdp))"`), or as Java arrays.

## Your own data

```java
Table t = Data.excel("C:/Users/me/Documents/file.xlsx");
EricDub.use(t, "1990q1");                  // each column becomes a time series: 1990a, 1990q1, 1990m1
EricDub.ols("log(gdp)", "log(cpi)", "const");
EricDub.let("x", new double[]{1, 2, 3});   // or one variable at a time
```

## What there is

| chapter | functions |
|---|---|
| Time series | `a2m` `a2q` `b2m` `car2freq` `da2m` `da2q` `date2fq` `date2num` `date2num_fq` `date2num_m` `datelf2hf` `datelf2hf0` `datets` `def0_basets` and 30 more |
| Matrices of Time series | `addts2tsmat` `db2tsmat` `ts2tsmat` `tsmat2ts` `tsmat_extrap` `set_tsmat_names` |
| Basic functions | `autocum` `cols` `com_size` `commutation` `crlag` `dblist` `defaultcoef` `detrend` `dmult` `duplication` `easter_date` `elimination` `expbd2csv` `expbd2exc` and 64 more |
| General Functions for estimation | `bounds` `explolist` `explon` `explone` `explots` `explouniv` `explovars` `lagbounds` `res2ts` |
| Optimisation | `hessian` `maxlik` `newton_GGN11` `newton_GGN11_sp` `newton_U15` `newton_U15_sp` `newton_WKG11` `newton_WKG11_sp` `newton_XY16` `newton_XY16_sp` `numz0` `optimg` |
| Single equation regressions | `ar1_grad` `ar1_like` `define_func2inv` `deming` `deming1` `dynfore` `gls` `gls1` `hwhite` `hwhitemod` `invxpx` `iv` `iv1` `ivmod` and 41 more |
| Econometric tests and diagnostics | `AndPlob` `archz` `archz0` `arlm` `arlm0` `arlm0_multi` `bkw` `bkw_scale` `bkwols` `bpagan` `bpagan0` `chowtest` `chowtest0` `clwest` and 29 more |
| Unit roots and cointegration | `adf` `cadf` `critecm` `ers` `kpss` `olsecm` `phil_perr` `rztcrit` `schmiphi` `schmiphi_tab` |
| Johansen cointegration method | `c_sja` `c_sjt` `johansen` `johansen_beta_part` `johansen_common_beta` `johansen_eigen` `johansen_known_alpha` `johansen_known_beta` `johansen_normalize` `johansen_test_exo_lt` `johansen_test_lr_weakexo` |
| Multivariate regressions | `eq2xcol` `eqlist` `exploeqs` `explosys` `sur` `surmod` `syslist` `threesls` `twosls` |
| VAR estimation | `becm` `bvar` `bvar1` `ecm` `Hetero_TVP_VAR` `Hetero_TVP_VAR1` `Hetero_TVP_VAR_irf` `Hetero_TVP_VAR_stdresid` `irf` `irf0` `irf_asy` `irf_bs` `rolirf` `rolvar` and 15 more |
| ARMA and VARMA estimation | `acf` `arma2param` `arma_dv` `mak` `makts` `maok` `maokts` `pacf` `theta2arm2` `theta2arma` `transf_roots` `varma` `varmaf` |
| GARCH models | `garch` `garch_grad` `garch_grad2` `garch_like` `garch_sigt` `garch_trans` |
| Automatic estimation | `auto_test` `automatic` `automatic_signed` `autovar2var` `test_spec0` `test_varspec0` |
| Kalman filter estimation | `filter` `filter_like` `kalman` `smoothing` `tvp` `tvp_param1` `tvp_param1a` `tvp_param1ad` `tvp_param1d` `tvp_param2` `tvp_param2a` `tvp_param2ad` |
| Supplementary distribution functions | `beta` `beta_pdf` `beta_rnd` `bincoef` `bino_rnd` `chis_pdf` `chis_rnd` `fdis_pdf` `fdis_rnd` `gamm_pdf` `gamm_rnd` `hypg_cdf` `hypg_inv` `hypg_pdf` and 19 more |
| Business cycle tools | `agf` `banerji` `bkfilter` `boosted_HP` `brybos` `cffilter` `define_recession` `hpfilter` `hpofilter` `spectral` `specvarma` |
| Contributions | `balance_identity` `contrib` `contrib_logq2gra` `mainf` |
| Panel econometrics | `cdtest` `cdtest_he0` `cdtest_lmadj_he0` `cdtest_lmadj_ho0` `movblockboot` `paneldb` `panelfit` `pbetween` `pbetween1` `pcce` `pccemg1` `pccep1` `pdccemg1` `pdccemg_jkn1` and 10 more |
| Panel unit root tests | `ADF_Individual` `BNG_ur` `BNG_ur1` `Chang_IV` `Chang_IV1` `Choi` `Choi1` `IPS` `IPS1` `Levin_Lin` `Levin_Lin1` `Maddala_Wu` `Maddala_Wu1` `Moon_Perron` and 3 more |
| Time series disaggregation | `aggreg1` `bfl` `bfl1` `chowlin` `chowlin1` `denton` `denton1` `difonzo` `difonzo1` `etalcalinsee` `fernandez` `fernandez1` `litterman` `litterman1` |
| Markov-switching models | `cod_kern` `ms_estimate` `ms_forecast` `ms_mean` `ms_mean_oos` `ms_quali` `ms_reg` `ms_reg_oos` `ms_var` `ms_var_oos` `msvar_draw` `msvar_irf` `msvar_irf_cb` `MSVAR_stderr` |
| Bayesian Model Averaging | `bintodec` `bma_g` `bma_g1` `bma_g_signed` `bmapost_g` `pltdensbma_g` `DMA` `DMA1` `find_new` `jump_g` `mc3_g` |
| Generalized Method of Moments | `gmm` `gmm1` `gmmAndMon` `gmmCcapmJ` `gmmCcapmM` `gmmDiagW` `gmmDtest` `gmmLinJ` `gmmLinM` `gmmLM` `gmmLsFunc` `gmmLsGrad` `gmmMomtRestr` `gmmMsdJ` and 5 more |
| Factor Analysis | `DFM_estimate` `fac_density_boot` `fac_density_boot1` `fac_density_lko` `fac_density_lko1` `fac_kalman` `fac_ml` `fac_ml1` `fac_pca` `fac_pca1` `fac_pca_unbal` `fac_pca_unbal1` |
| Qualitative Econometrics | `logit` `multilogit` `multilogit1` `ologit` `ologit1` `oprobit` `oprobit1` `probit` `tobit` |
| Gauss to Scilab translation | `gauss2sci` |
| Symbolic Analysis | `add_derivative` `analyse_eq` `deriv_eq` `rebuild_eq` |
| Creation and simulation of macroeconometric models | `addeq` `addsym` `bounds_db4model` `changeq` `changesym` `create_emptymodel` `create_model` `create_model_eq` `deleq` `delsym` `find_in_equations` `model_setval` `rhs_minus_lhs` `set_residuals2zero` and 3 more |
| Tools for NSI data | `add_ann_overlap` `ann_overlap_2_baseprice` `ann_overlap_2_lastyvol` `carryover` `chained_Laspeyres` `contrichution` `lastyvol_2_ann_overlap` `lastyvol_2_baseprice` |
| Printings and graphs | `dealyna` `drawx` `drawy` `fan_chart` `font_title` `histg` `histo_ts` `mat2latex` `mpltseries` `ndigits` `param_g` `pltcusum` `plt_dfb` `plt_dff` and 45 more |
| Xlsx read and write | `xlinfo` `xlread` `xlread_data` `xlread_scan` `xlwrite` |

`EricDub.functions()` lists all 618 functions with what they do, `EricDub.functions("panel")` those that mention a word,
`EricDub.doc("ols")` explains one of them.

## What ÉricDub adds

| function | what it does |
|---|---|
| `ols_robust` | OLS with HC0 to HC4 or clustered standard errors |
| `wild_bootstrap` | test of one coefficient by a wild bootstrap under the null |
| `ardl_bounds` | ARDL bounds test (Pesaran, Shin and Smith), with bounds simulated for your sample size, not the asymptotic ones |
| `dols` `fmols` `ccr` | long-run relations by dynamic OLS, fully modified OLS and canonical cointegrating regression |
| `toda_yamamoto` | causality between variables in levels |
| `zivot_andrews` | unit root test with one break at an unknown date |
| `bai_perron` | several breaks at unknown dates |
| `threshold` | regression with two regimes (Hansen), with a bootstrap test |
| `volatility` | GARCH, GJR and EGARCH, normal or Student errors |
| `elastic_net` | lasso and elastic net, penalty chosen by cross-validation |
| `fevd` | forecast error variance decomposition of a VAR or structural VAR, table and chart |

Also new: results that Java code can use, charts in the Plots pane of the Workbench, tables of NJava as data, reproducible
random numbers (`EricDub.seed(1)`), and examples that run as they are.

## Examples

Every example of Grocer's help pages, every demonstration and the commands of the chapters of its manual are in
[examples](examples), 796 scripts in all, listed by chapter in [examples/INDEX.md](examples/INDEX.md).

```java
example("ericdub", "johansen");              // the examples of the help page of johansen
example("ericdub", "johansen_d");            // the demonstration
example("ericdub", "manual_11_Johansen");    // the chapter of the manual
```

A few estimate large models and take minutes; their first lines say so.

## How it works

The methods are Grocer's own programs. They come with the package as text, corrected where they had to be (see
[MODIFICATIONS.md](MODIFICATIONS.md)), and are run by an engine written in Java for this package (`src/njava/ericdub/sci`),
which also draws the charts. What you type is Java. `EricDub.run("""...""")` runs commands exactly as they are typed in
Scilab; the examples use it for loops and matrix algebra.

The loops over dates of the dynamic factor models and of the qualitative Markov-switching models are written directly in Java,
and the numerical searches stop once twenty steps no longer change the first ten digits of the function.
A function that gives nothing back in Grocer gives `null` here.

## Checked against

- **Grocer in Scilab 6.1.1.** The examples were run there and here. Of the 514 that run in Scilab without a correction, 421
  print the same numbers; the others differ for the reasons below.
- **statsmodels, arch and scikit-learn** for the added estimators: HC0 to HC3 and clustered errors, ARDL lag choice, DOLS, FMOLS,
  CCR, Toda-Yamamoto, Zivot-Andrews statistics, GARCH, GJR and elastic net agree to at least four digits.

## Where results differ from Grocer

- **Division at the end of a line.** Scilab 6 reads `a/...` at the end of a line as another operator, so some statistics of
  Grocer are wrong there, such as the causality tests of `VAR`. ÉricDub divides.
- **Unit root and error correction tables.** The tables of MacKinnon and of Ericsson and MacKinnon may only be passed on
  with the consent of their authors, so they are not here. The tables were simulated again (500,000 draws for 12 sample
  sizes). Critical values agree to about three digits (-3.143 instead of -3.144 for `olsecm`).
- **Impulse responses.** Grocer's asymptotic bands (`irf`, `meth=asym`) divide the variances twice by the number of
  observations and take the coefficients in another order, so they are much too narrow. With `mres=chol2` it scales the rows,
  not the columns, so a shock is not one unit. Both are corrected; responses, bands and `fevd` agree with statsmodels.
  The bands of a structural VAR come from the bootstrap.
  The bands of rolling responses (`rolirf`, `meth=asym`) stopped with an error and are repaired.
- **Charts.** The bands of confidence are shaded, legends stand below the chart, and labels that would overlap are left out.
  A series that is constant up to rounding is drawn as a constant, on an axis that starts at zero.
- **Repaired functions.** Functions that stopped with an error or used the wrong variable were corrected:
  [MODIFICATIONS.md](MODIFICATIONS.md) lists each change.
- **Random numbers and optimisers.** Simulated examples and models found by a numerical search can differ in the last digits.
- **Data that Grocer does not include.** Two demonstrations used private files of the author; another data set of Grocer
  takes their place, and the script says which one.

## Rebuild

`build.bat` or `build.sh` builds `jar/ericdub.jar` from `src` and `resources`. Tests: `tests/run_tests.jsh`.

## Credits

Econometric methods, reports, examples and data: Grocer, by Éric Dubois, Emmanuel Michaux and the authors named in each
file, among them James P. LeSage, whose Econometrics Toolbox Grocer builds on. Original source:
<http://dubois.ensae.net/grocer.html> and the [Grocer page at Scilab ATOMS](https://atoms.scilab.org/toolboxes/grocer).
`zambia_1966_2024.csv`: World Bank, World Development Indicators (CC BY 4.0).
Java engine, charts, tables and added estimators: NJava project, 2026. ÉricDub is not affiliated with the authors of Grocer.
