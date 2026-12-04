# DL queries in Protégé (Manchester syntax)

Start HermiT first and show **Instances**. Paste only the line in the code block.

1. **Everything the model can recommend**

```text
EligibleCandidate
```

2. **Mina's candidate courses that meet the modeled prerequisites**

```text
EligibleCandidate and (hasStudent value Mina)
```

3. **All eligible Introduction to AI candidate records**

```text
EligibleForIntroAI
```

4. **All eligible Programming II candidate records**

```text
EligibleForProgrammingII
```

5. **Negative control: Sara's Introduction to AI candidate**

```text
EligibleForIntroAI and (hasStudent value Sara)
```

6. **Find students with both required completions for Introduction to AI**

```text
Student and (completedCourse value ProgrammingII) and (completedCourse value DiscreteMath)
```

See **RESULTS.csv** for expected and actual results. `NONE` means the reasoner returned no entailed named instances.

