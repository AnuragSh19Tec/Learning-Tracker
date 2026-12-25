# Learning Tracker flowcharts

These flows follow the project plan. React shows the screens. Spring Boot applies the rules and stores the result.

## 1. System

```mermaid
flowchart LR
  Learner[Learner] --> React[React Vite TypeScript]
  React -->|JWT and REST| Api[Spring Boot]
  Api --> Rules[Rules]
  Api --> Db[(SQL database)]
  Api --> Notify[Email and WhatsApp link]
  Api --> Ai[AI interface]
  Ai --> Providers[Gemini or Groq]
  Ai -.-> Python[Python later]
```

## 2. Login

```mermaid
flowchart TD
  Start[Open the app] --> Choice{Login, sign up, or exit}
  Choice -->|Sign up| Register[Create account]
  Choice -->|Login| Login[Send email and password]
  Choice -->|Exit| Close[Leave the app]
  Register --> Login
  Login --> Auth{Credentials valid?}
  Auth -->|No| Choice
  Auth -->|Yes| Jwt[Spring Boot returns a JWT]
  Jwt --> Dash[Open the dashboard]
```

## 3. Aim setup

```mermaid
flowchart TD
  Dash[Dashboard] --> Create[Create an aim]
  Create --> Fields[Title, end date, daily minutes]
  Fields --> Valid{Aim valid?}
  Valid -->|No| Create
  Valid -->|Yes| Plan[Backend proposes ordered topics]
  Plan --> Edit[Learner may edit the plan]
  Edit --> Confirm{Confirm plan?}
  Confirm -->|No| Edit
  Confirm -->|Yes| First[Create the first daily task]
  First --> Dash
```

## 4. Dashboard

```mermaid
flowchart TD
  Open[Open dashboard] --> Aims{Any active aims?}
  Aims -->|No| Setup[Go to aim setup]
  Aims -->|Yes| List[List every active aim]
  List --> History{That aim already has study days?}
  History -->|Yes| ShowHistory[Show that aim history]
  History -->|No| TodayOnly[Show the new aim]
  ShowHistory --> Card[Show that aim's today task]
  TodayOnly --> Card
  Card --> Actions[Open quiz, calendar, remaining topics, or progress line]
```

## 5. Daily study

```mermaid
flowchart TD
  Card[Open today's task] --> Repeat{Repeat day?}
  Repeat -->|Yes| Missed[Show shorter task and questions missed last time]
  Repeat -->|No| Normal[Show topic, task, and 3 to 5 questions]
  Missed --> Quiz[Learner submits answers]
  Normal --> Quiz
  Quiz --> Score[Backend scores valid questions]
  Score --> Note[Learner writes what they understood]
  Note --> Review[Backend marks the note CLEAR or VAGUE]
  Review --> Decide{Pass and CLEAR?}
  Decide -->|Yes| Advance[Advance to the next topic]
  Decide -->|No| RepeatNext[Repeat the topic with a shorter task]
  Advance --> Line[Store the day and the progress line]
  RepeatNext --> Line
```

## 6. Progress decision

```mermaid
flowchart TD
  Score[Quiz score] --> Pass{Score at least 60%?}
  Note[Note result] --> Clear{Note CLEAR?}
  Pass -->|No| Repeat[REPEAT]
  Clear -->|No| Repeat
  Pass -->|Yes| Both{Note also CLEAR?}
  Both -->|No| Repeat
  Both -->|Yes| Advance[ADVANCE]
  Repeat --> NextRepeat[Next study day: same topic, shorter task, missed questions]
  Advance --> NextTopic[Next study day: next topic]
  Missed[Missed day] --> Keep[Keep the unfinished topic and the missed questions]
```

## 7. Outcome calendar

```mermaid
flowchart TD
  Dash[Dashboard] --> Open[Open the calendar]
  Open --> Days[Show each past day]
  Days --> Cell[Topic and one outcome: advanced, repeated, or missed]
  Cell --> Separate[Today's task card stays on the dashboard]
```

## 8. Topics still left

```mermaid
flowchart TD
  Start[Aim has started] --> Open[Open topics still left]
  Open --> Change{Reorder or split?}
  Change -->|Reorder| Order[Save the new order of remaining topics]
  Change -->|Split| Split[Replace one remaining topic with two or more]
  Order --> Guard[Unfinished topic stays next]
  Split --> Minutes[Each new topic fits the daily minutes]
  Minutes --> Guard
  Guard --> Keep[Advanced topics and past calendar days stay unchanged]
```

## 9. Progress share

```mermaid
flowchart TD
  Ask[Learner asks for today's progress] --> Build[Backend builds one line]
  Build --> Parts[Topic, quiz score, one sentence from the note]
  Parts --> Choice{Copy or share?}
  Choice -->|Copy| Copy[Copy the line]
  Choice -->|WhatsApp| Link[Open wa.me with the encoded line]
```

## 10. Later Python step

```mermaid
flowchart TD
  Ready[Spring Boot and React daily loop works] --> Ai[Add the AI interface]
  Ai --> Now[Gemini or Groq adapter]
  Now --> Stable[Plan, quiz, and note review work]
  Stable --> Python[Add a Python service behind the same interface]
  Python --> Keep[Spring Boot still scores the quiz and decides advance or repeat]
```
