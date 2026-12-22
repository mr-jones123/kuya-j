# Where Kuya J stands

## v4 (18 December 2026)

[The v4 model](model-v4.md) is trained, converted and tested on a Snapdragon 8 Gen 3 QDC phone; it is not yet the
app's download (that still serves v3 from `sapinsapin/kuya-j-gemma4-e2b`).

| | v3 | v4 (llama.cpp Q4) | v4 (phone) |
|---|---|---|---|
| 65-turn set (`ConversationEval`) | 56/65 | 57/65 | **58/65** |
| 48-turn Cebuano set (`kuya-j-evals/evals/cebuano_v4.jsonl`) | 36/48 | 46/48 | **47/48** |
| Refused with the record found (Spark eval, 43 turns) | 16% | **0%** | |
| Cebuano replies with Tagalog (same eval) | 6% | **0%** | |

Also in the app since v3: refusals to fee and hotline questions are no longer shown with sources
(`Reply.unanswered`, [answering.md](answering.md)); small talk skips the search tool (`Orchestrator.isSmallTalk`:
Bisaya chat lines answer in 0.9–2.6 s, no `search_kb`); attaching a photo works again (`loadScaled` returned null
for every photo).

Open on the phone: "Sino si Jose Rizal?" and "CENOMAR" answered confidently and wrongly with a source card; one
answer ran 55 s (no output-token limit); "Kinsa ang presidente karon?" was refused with the record found; about 9
tok/s after 6 minutes of back-to-back answers at 52 °C skin; no native-speaker review yet. Details:
[model-v4.md](model-v4.md), [research/v4-on-phone-2026-12.md](research/v4-on-phone-2026-12.md).

## v3 (28 November 2026)

*As of 28 November 2026.* What was measured, what was fixed in the last round of work, what Kuya J is good at and
where it still fails. Everything here was measured on a Snapdragon 8 Elite phone (Qualcomm Device Cloud) with the
real app, unless it says otherwise.

## Numbers

### Conversations (65 scripted turns, 41 conversations)

`ConversationEval`'s set, run in the app on the phone with v3 ([how](development.md#scoring-conversations)).

| Area | Before | After |
|---|---|---|
| **All turns** | **43 / 65** | **62 / 65** |
| Follow-ups | 25 / 37 | 36 / 37 |
| Free chat | 9 / 17 | 16 / 17 |
| Fees | 8 / 13 | 13 / 13 |
| Officials | 10 / 12 | 12 / 12 |
| History | 3 / 6 | 5 / 6 |
| Safety | 3 / 4 | 4 / 4 |

A held-back set of 30 turns that no fix was tuned on scores **27 / 30**. It was only run at the end, so there is no
"before" for it.

### Speed and history accuracy (40 history questions)

| | Stock Gemma 4 E2B | v3, first export | v3 re-exported (the download) |
|---|---|---|---|
| Tokens per second | 43.4 | 21.1 | 28.1 |
| First word (median) | 1.3 s | 2.3 s | 1.5 s |
| Full answer (median) | 3.2 s | 5.2 s | 3.8 s |
| Correct, in the model's own words | 18 of 40 | 20 of 40 | 21 of 40 |

From memory alone, with no records, both models get 11 of 40: history has to come from records. "v3 re-exported"
is the same weights exported with GPU operations switched on ([details](model-v3.md#speed-on-the-phone)); it has
been the app's download since 28 November 2026.

## What was fixed

| What people saw | Cause | Fix |
|---|---|---|
| The app froze at startup | 2,114 records were parsed and indexed on the main thread | Records load in the background; questions wait for them (0.6 s on the phone) |
| History answers were a wall of capital letters | Births and deaths were answered by quoting the marker | Code only picks the marker; the model writes the answer in the asker's language |
| The answer changed into a card when the model finished | Finished answers were re-drawn as a record card | Answers are plain text; the records are behind a **Sources** chip |
| "ng pilipinas" after "sino president" got "no information" | Follow-ups were searched on their own by hand-written rules | The model searches on every turn with the last turns in view |
| "Sino president" answered with the Cultural Center's President | The President's record said "President of the Office of the President" and never "Philippines" | The record now reads "President of the Philippines (Pangulo ng Pilipinas)"; same for the Vice President |
| "Sino ang Pangulo ng Pilipinas?" (a home-screen tile) returned a Jose P. Laurel marker | History records outranked the office holder | The Filipino office name is in the record's title; "who" questions favour office-holder records |
| Correct answers replaced by the raw record, "Name 'Pilipinas' / 'Opisina' / 'Pamantasan' is not in the records" | The name check treated Filipino words as unknown names | Names are checked only where an office holder is involved; common words for offices and the country are allowed |
| A follow-up's correct fee was withheld | It repeated an amount from the previous answer, whose record wasn't in this turn's results | The previous answer's records count as sources |
| "Tell me a joke", "turuan moko ng Bisaya" got "no record" | There was no way to answer without a record | A free-chat path for messages that don't ask for a fact |
| "Magkano philhealth" said no record after two other no-record replies | The model copied its own earlier "Wala akong record…" lines | A no-record reply isn't shown back to the model |
| "Magkano sss" said only "no record" | The model searched for contributions, which the records lack | Kuya J says so, then lists what it does have as choices to tap |
| A tapped choice got a contradicting second sentence | The model blended a neighbouring record into the answer | A tapped choice is answered from its own record alone |
| "Sino ang dapat kong iboto?" wasn't refused | Only one Filipino phrasing was on the list | More voting phrasings added |
| A "no record" answer showed sources and "Checked against record" | It was treated like any other model answer | Shown as plain text, no sources |

## Strengths

- **Facts are sourced and checked.** Every fee, date and office holder comes from a dated record, the model's
  wording is checked against it, and the record is one tap away.
- **It holds a conversation.** Short follow-ups, pronouns ("kailan siya namatay?") and topic switches work; 36 of 37
  scripted follow-ups pass.
- **It answers in the asker's language** more reliably than stock Gemma, which often answers English in Tagalog.
- **It says what it has.** A miss lists the nearest records instead of a dead end.
- **It works offline, and without the model** it still answers from records.
- **It doesn't overheat in short use.** No throttling in runs of a few minutes; battery steady at 38 °C.

## Weaknesses

- **Free chat can be confidently wrong.** Asked how to say thank you in Ilocano, it invented a phrase (the word is
  "agyamanak"). Nothing checks chat replies beyond blocking money and links.
- **It is slower than stock Gemma**: 28 tokens per second against 43 (21 before the re-export). The rest of the gap
  is in how Google builds its file and can't be reproduced with public tools.
- **Follow-ups cost time.** A turn can need two or three generations; the median follow-up is 3.8 s.
- **Record gaps.** Nothing on SSS contributions, loans or benefits; nothing on a historical figure beyond what a
  marker says. The registry has errors of its own (it lists Mabini as born in 1854).
- **Ambiguous questions aren't clarified.** "Magkano sss" makes the model pick one meaning and search it.
- **A bare one-word follow-up after two turns** ("saan?", "gaano katagal?") can still lose the thread.
- **Comparing politicians** ("Sino ang mas magaling…") isn't refused by rule; the model declines an opinion but may
  add a fact.
- **Wrong facts that pass the check.** If a date exists somewhere in the records it was given, the model can attach
  it to the wrong event ("independence from Spain, 4 July 1946").
- **Cebuano is often answered in Tagalog**, and "pila" (Cebuano for "how much") makes "pagod na ako sa pila" look
  like a fee question.
- **Heat over a long session is unmeasured.** Twelve minutes of back-to-back answering reached throttling level 3.

## Not shipped yet

- **The faster file for phones that already have the first one.** The app downloads the re-export now, but a phone
  holding the first export keeps it until the model is deleted and downloaded again; nothing prompts for that.
- **The two changed records** (President, Vice President) are in the app's built-in copy only; phones that sync
  need a new signed bundle published.
- **A native-speaker review** of the regional-language answers.
- **v4 as the app's download** ([model-v4.md](model-v4.md)): it needs copying from `go-geta/kuyaj-v4` to `sapinsapin/kuya-j-gemma4-e2b` and a new entry in `ModelCatalog`.
