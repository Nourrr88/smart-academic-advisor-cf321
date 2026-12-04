# Live discussion runbook (4–5 minutes)

Rehearse on the baseline before opening the presentation. Roles below are a suggestion, not a record of contribution. Every member should be able to explain and repeat the reasoning step.

| Presenter | What to show |
|---|---|
| Nour | Introduce the question and display the course catalog. Explain the difference between a claimed result and one inferred by the reasoner. |
| Rahma | Open the candidate and class definitions. Show that Introduction to AI requires both Programming II and Discrete Mathematics. |
| Ahmed | Run HermiT and the DL query before and after one fact changes. Explain the expected versus actual test output. |

## Exact sequence

1. Open only `SmartAcademicAdvisor.owl`. Show **Mina** completed Programming I and Programming II, then point to candidates named **Mina_IntroAI** and **Mina_DataStructures**. Neither candidate has eligibility asserted.
2. Explain the required pair for Introduction to AI. Start HermiT and run `EligibleCandidate and (hasStudent value Mina)` with **Instances** enabled. You will see only `Mina_DataStructures`.
3. Add exactly one assertion to Mina: **completedCourse → DiscreteMath**. Synchronize the reasoner, then run the same query again. `Mina_IntroAI` appears while `Mina_DataStructures` stays.
4. Negative control: query `EligibleForIntroAI and (hasStudent value Sara)`. It stays empty. Sara's recorded Discrete Mathematics completion cannot fill Mina's record, nor is it enough on its own for Sara.
5. Conclude with the CSV. A missing answer is “not inferred,” not proof the student failed a prerequisite. Finish by showing the repository and README. Restore the baseline after the demo.

### لو اتسألتوا بالمصري

- **الـReasoner عمل إيه؟** «قرأ الحقايق والتعريفات اللي حطيناها. ما قلناش إن Mina مؤهل للـAI؛ هو استنتجها بعد ما ظهر إن عنده المتطلبين.»
- **ليه ما ظهرتش من الأول؟** «كان عندنا دليل على Programming II بس. لما ضفنا Discrete Math تحقق الشرط التاني.»
- **لو الطالب ما ظهرش يبقى مش مؤهل؟** «مش بالضرورة. معناه إن المعلومات الحالية مش كفاية عشان نستنتج إنه مؤهل.»
- **ليه فيه Candidate منفصل؟** «عشان النتيجة تخص طالب ومادة محددة، مش الطالب لوحده أو المادة لوحدها.»

### Backup

If the live edit takes too long, open the baseline and after snapshots one at a time in Protégé. This reproduces the same single-fact comparison. Do not replace a real live demonstration with screenshots if the instructor asks for one.

Official checklist: [CF321 Project 2 Discussion](https://lms.iu.edu.eg/mod/resource/view.php?id=10623)

