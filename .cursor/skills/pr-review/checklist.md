# Learning Tracker review checklist

Mark Pass / Fail / N/A with `file:line`. Run **A. Always**, then only the sections that match the diff.

Do not fail a review for missing tests or coverage.

## A. Always

- [ ] Description explains why, what, and how to review
- [ ] No secrets, `.env`, `application-local.properties`, or AI keys in the diff
- [ ] React still calls only Spring Boot through `frontend/src/api.ts`
- [ ] No workarounds that hide the real bug
- [ ] Documented AI fallback to the local adapter is allowed. A fallback that invents required missing study data is not
- [ ] Loading, empty, and error states exist on changed screens

## B. Auth

Use when login, signup, JWT, or security config changed.

- [ ] Signed-out pages show only Log in and Sign up
- [ ] Study APIs still require a JWT
- [ ] A learner cannot read or change another learner's `aimId`
- [ ] Passwords and tokens are not logged

## C. Plan

Use when goal create, plan review, confirm, or remaining topics changed.

- [ ] Topic-only create still drafts a plan
- [ ] Defaults stay end date today+14 and 20 minutes unless the learner sent values
- [ ] Before confirm, topics can be edited, dragged, or moved with the keyboard
- [ ] After start, only remaining topics can be reordered or split
- [ ] The unfinished topic stays first
- [ ] Advanced topics and past calendar days stay unchanged

## D. Study loop

Use when session, quiz, notes, `StudyService`, or `StudyRules` changed.

- [ ] Quiz stays locked until Finish
- [ ] `/quiz` before Finish returns to the timer
- [ ] `/notes` before a pass returns to the quiz
- [ ] Score is computed in Spring Boot. 60% or higher passes
- [ ] Flagged questions stay out of the score. An attempt needs at least 3 valid questions
- [ ] Quiz GET does not return the correct option
- [ ] Fail does not open notes. Requiz returns a new 3 to 5 question set
- [ ] Quiz load keeps the latest question IDs if the page fetches twice
- [ ] Notes are required after a pass. Empty notes are rejected
- [ ] Saving notes advances to the next topic
- [ ] Two active goals do not share session, quiz, or notes
- [ ] A VAGUE note after a pass still advances

## E. History

Use when dashboard, calendar, archive, share, or notifications changed.

- [ ] Dashboard lists active and past goals
- [ ] Archived goals stay readable: plan, calendar, notes history
- [ ] Archived goals cannot Continue into study or edit the plan
- [ ] Calendar stays separate from the study session
- [ ] Progress share still has the topic, score, and one note sentence

## F. AI

Use when plan, quiz, note review, or Python AI changed.

- [ ] Generation stays behind `IAIService`
- [ ] React never receives a provider key
- [ ] The model does not decide the score or whether to advance
- [ ] If Gemini or Python fails, the local adapter can still draft, quiz, and review

## G. Data and API

Use when entities, queries, or endpoints changed.

- [ ] Existing rows still load after a schema change
- [ ] Dashboard, calendar, and plan lists do not N+1
- [ ] Endpoint changes are reflected in `docs/API.md`

## H. Manual check

Walk only the changed screens:

- [ ] Backend health is `UP` if backend code changed
- [ ] The changed learner step works in the browser
- [ ] The next route is the correct one
- [ ] Docs match the behavior if the learner flow changed
