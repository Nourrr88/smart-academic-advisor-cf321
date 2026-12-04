# Reproducing the validation

The ordinary reproduction path is the `DL_QUERIES.md` instructions in Protégé Desktop, using HermiT. Run the same queries on the baseline and the changed snapshot, one at a time. Results produced by the automated verifier are in `RESULTS.csv`.

The Windows test harness `tools/check-reasoner.ps1` uses Protégé 5.6.9's bundled HermiT 1.4.3.456 and OWL API. It downloads the Eclipse Java compiler and Trove library into a temporary test directory from Maven Central if needed. You do not need this harness or an internet connection for the manual Protégé demo once Protégé is installed.

From the repository folder in PowerShell:

```powershell
.\tools\check-reasoner.ps1 -ProtegeDir 'C:\path\to\Protege-5.6.9'
```

The harness checks OWL 2 DL profile membership, consistency, named-class satisfiability, the absence of manually asserted eligibility, eight Manchester queries in each snapshot, and that the changed ontology has exactly one new logical assertion. It also checks that lack of completion evidence does not prove ineligibility. Pass rows are generated from actual HermiT results; no GUI screenshots are used as test evidence.

At the close of the demo, upload the repository contents, not this outer ZIP as a lone file. Keep the README at the repository top level. Use the course's agreed visibility and submission channel, and keep real student records out of the repository.
