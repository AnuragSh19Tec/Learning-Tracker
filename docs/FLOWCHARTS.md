# Learning Tracker flowcharts

These charts show how the application works now. React draws the screens. Spring Boot applies the rules and stores the result.

## 1. System

```mermaid
flowchart LR
  Learner[Learner] --> React[React Vite TypeScript]
  React -->|JWT and REST| Api[Spring Boot]
  Api --> Rules[Study rules and scoring]
  Api --> Db[(MySQL)]
  Api --> Notify[Console email WhatsApp link]
  Api --> Ai[AI interface]
  Ai --> Local[Local adapter]
  Ai --> Gemini[Gemini or Groq]
  Ai -.-> Python[Optional Python service]
```

React never calls Gemini, Groq, or Python. Spring Boot does that.

## 2. Start the app

```mermaid
flowchart TD
  Need[Install Java Node and MySQL] --> Db[Create learning_tracker database]
  Db --> Props[Copy application-local.properties and set the password]
  Props --> Back[Start Spring Boot on port 8081]
  Back --> Health{Health check UP?}
  Health -->|No| Back
  Health -->|Yes| Front[Start Vite on port 5173]
  Front --> Open[Open the browser]
```

## 3. Login

```mermaid
flowchart TD
  Start[Open the app] --> Signed{Already signed in?}
  Signed -->|Yes| Dash[Open the dashboard]
  Signed -->|No| Choice{Log in or sign up}
  Choice -->|Sign up| Register[Create account]
  Register --> Login[Log in]
  Choice -->|Log in| Login
  Login --> Auth{Email and password valid?}
  Auth -->|No| Login
  Auth -->|Yes| Jwt[Backend returns a JWT]
  Jwt --> Dash
```

## 4. Dashboard

```mermaid
flowchart TD
  Open[Open dashboard] --> List[Load every goal]
  List --> Split{Active or past?}
  Split -->|Active| Active[Show next topic and Continue]
  Split -->|Past| Past[Show plan calendar and notes history]
  Active --> Create[Create a goal]
  Active --> Study[Continue into the study session]
  Past --> Read[Open read-only history]
```

## 5. Create a goal and confirm the plan

```mermaid
flowchart TD
  Dash[Dashboard] --> Create[Create a goal]
  Create --> Topic[Type the topic only]
  Topic --> Draft[Backend drafts ordered topics]
  Draft --> Edit[Edit titles minutes add or remove]
  Edit --> Order[Drag to reorder or use arrow keys on the drag handle]
  Order --> Confirm{Confirm and start?}
  Confirm -->|No| Edit
  Confirm -->|Yes| First[Create the first daily task]
  First --> Session[Open the study session]
```

The default end date is today plus 14 days. The default study time is 20 minutes a day.

## 6. Study session, quiz, notes, next topic

```mermaid
flowchart TD
  Session[Open the current topic] --> Timer[Timer starts]
  Timer --> Stop[Stop or Resume]
  Stop --> Finish[Finish]
  Finish --> Quiz[AI quiz with 3 to 5 questions]
  Quiz --> Score[Backend scores valid questions]
  Score --> Pass{Score at least 60%?}
  Pass -->|No| Requiz[Requiz with a new question set]
  Requiz --> Quiz
  Pass -->|Yes| Notes[Write notes for this topic]
  Notes --> Empty{Notes empty?}
  Empty -->|Yes| Notes
  Empty -->|No| Save[Save notes]
  Save --> Next{Another topic left?}
  Next -->|Yes| Session
  Next -->|No| Dash[Back to the dashboard]
```

The quiz stays locked until Finish. A failed quiz does not open notes.

## 7. Quiz scoring

```mermaid
flowchart TD
  Answers[Learner answers or flags each question] --> Valid{At least 3 valid questions?}
  Valid -->|No| Reject[Reject the attempt]
  Valid -->|Yes| Ignore[Leave flagged questions out of the score]
  Ignore --> Percent[Score = correct valid answers]
  Percent --> Gate{Score at least 60%?}
  Gate -->|No| Fail[Show Requiz]
  Gate -->|Yes| OpenNotes[Open the notes page]
```

## 8. Notes and advance

```mermaid
flowchart TD
  Pass[Latest quiz passed] --> Write[Learner writes notes]
  Write --> Required{Notes present?}
  Required -->|No| Write
  Required -->|Yes| Review[Backend marks CLEAR or VAGUE]
  Review --> Advance[Advance to the next topic]
  Advance --> Line[Store the day and the progress line]
```

A VAGUE note is stored. After a pass, it still advances.

## 9. Topics still left

```mermaid
flowchart TD
  Start[Goal has started] --> Open[Open topics still left]
  Open --> Change{Reorder or split?}
  Change -->|Reorder| Order[Save the new remaining order]
  Change -->|Split| Split[Replace one remaining topic with two or more]
  Order --> Guard[Unfinished topic stays first]
  Split --> Minutes[Each new topic fits the daily minutes]
  Minutes --> Guard
  Guard --> Keep[Advanced topics and past calendar days stay unchanged]
```

## 10. Past goals

```mermaid
flowchart TD
  Archive[Archive a goal] --> Past[Goal moves to Past goals]
  Past --> Plan[Plan stays visible and read-only]
  Past --> Cal[Calendar stays visible]
  Past --> Notes[Notes history stays visible]
  Past --> Closed[Study and plan edits stay closed]
```

## 11. Progress share

```mermaid
flowchart TD
  Saved[Notes saved] --> Build[Backend builds one progress line]
  Build --> Parts[Topic quiz score and one note sentence]
  Parts --> Choice{Copy or share?}
  Choice -->|Copy| Copy[Copy the line]
  Choice -->|WhatsApp| Link[Open wa.me with the encoded line]
```

## 12. Missed day

```mermaid
flowchart TD
  Miss[A calendar day is missed] --> Keep[Keep the unfinished topic]
  Keep --> Session[The next session is still that topic]
```
