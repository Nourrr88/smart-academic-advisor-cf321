# Smart Academic Advisor

CF321 Fundamentals of Artificial Intelligence · Project 2: Knowledge Representation and Reasoning

## What it answers

Given a fictional student and one or more planned courses, which candidate courses have enough recorded completion evidence to satisfy their modeled prerequisites? The result is a recommendation for advising, not registration approval. The sample catalog and student records are synthetic and do not reflect university policy.

| Course | Code | Prerequisites |
|---|---|---|
| Programming I | CS101 | None in the sample catalog |
| Programming II | CS102 | Programming I |
| Discrete Mathematics | MA101 | None in the sample catalog |
| Introduction to AI | AI201 | Programming II **and** Discrete Mathematics |
| Data Structures | CS201 | Programming II |

## Run in Protégé

1. Open `ontology/SmartAcademicAdvisor.owl` in **Protégé Desktop**. Use this baseline unless the demo explicitly calls for the after file.
2. Select **Reasoner → HermiT → Start reasoner**. If it is already running, synchronize it after any edit. Do not use the Structural Reasoner for this demo.
3. Open **DL Query**. If unavailable, enable it from **Window → Tabs → DL Query**. Select **Instances** among the displayed result types.
4. Paste `EligibleCandidate and (hasStudent value Mina)` and execute. Baseline: `Mina_DataStructures` only.
5. Under **Individuals by class**, find **Student → Mina**. In **Object property assertions** add `completedCourse` with the individual `DiscreteMath` as its value. Synchronize or restart HermiT and execute the same query. It now returns **Mina_DataStructures** and **Mina_IntroAI**.
6. To reset, undo the fact or reopen the original without saving. Alternatively, open `ontology/SmartAcademicAdvisor_After.owl` from a separate Protégé session with only that scenario loaded. The two snapshots have the same ontology IRI and must not be combined or imported into one another.

For the complete walkthrough see [Demo guide](demo/DEMO.md). The [query sheet](tests/DL_QUERIES.md) contains other ready-to-run queries, and [RESULTS.csv](tests/RESULTS.csv) records expected versus observed results.

## What was asserted and what was inferred?

`Student`, `Course`, and `CourseCandidate` are distinct classes. A candidate links exactly the selected student and course in the sample data using functional properties `hasStudent` and `forCourse`. `completedCourse` attaches verified example completions to a student. `requiresCourse` records the human-readable prerequisite graph. Candidate rows are input; no eligibility type is asserted. `courseCode` and `courseTitle` are data properties.

For example, `EligibleForIntroAI` is equivalent to:

```text
CourseCandidate
  and (forCourse value IntroAI)
  and (hasStudent some
    (Student and (completedCourse value ProgrammingII)
             and (completedCourse value DiscreteMath)))
```

It is a subclass of `EligibleCandidate`, which makes the general query include it. The conjunction requires **both** facts about the same student. Rules are generated per course from the same catalog as `requiresCourse`; an arbitrary new prerequisite edge added only by hand does not rewrite the decision rule. Update the JSON and regenerate, or update both the catalog edge and the corresponding class definition together. Names are explicitly declared different rather than assuming OWL treats different names as different objects.

Under OWL's open-world semantics, a candidate missing from results means **eligibility was not established**, not that the reasoner proved ineligibility. The model checks directly listed prerequisite completions, not seat capacity, schedules, grades, or administrative rules. It does not infer that a student passed an earlier course from a later completion. Only the preselected plan candidates in the sample appear in the recommendation query.

## Repository files

- `ontology/`: baseline OWL and one-fact changed OWL for the live comparison.
- `data/sample.json`: sample catalog, completions, candidate choices, and demo change.
- `tests/`: Manchester queries, actual HermiT results, and validation notes.
- `demo/DEMO.md`: discussion sequence and suggested presenter roles.
- `tools/generate.py`: reproducibly generate the two files with Python 3. No Python dependencies. Normal use in Protégé requires no Python.
- `tools/AdvisorCheck.java`: automated comparison, using the same HermiT reasoning engine as Protégé. See the validation notes.

## References

- [Course project description, Innovation University](https://lms.iu.edu.eg/mod/resource/view.php?id=10622)
- [W3C OWL 2 Primer](https://www.w3.org/TR/owl2-primer/)
- [Protégé DL Query tab](https://protegewiki.stanford.edu/wiki/DLQueryTab)

