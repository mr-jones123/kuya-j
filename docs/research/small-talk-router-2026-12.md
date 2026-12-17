# Small-talk router: v4 on llama.cpp and v3 on a Snapdragon 8 Gen 3 phone, December 2026

**Summary (updated for `46cc60f`: v4 57/65 with chat 14/17, Cebuano 46/48, 29 of 30 Bisaya chat lines skip the search).** A code check before the model (`Orchestrator.isSmallTalk`, commit `d5b8266`) sends messages that the
records have nothing on and that ask for no fact to the chat prompt without the `search_kb` tool. With the v4 model
it fixes the turns it was built for ("turuan moko", "ng bisaya") and changes no real question: the 65-turn set goes
55 → 56, the 48-turn Cebuano set 45 → 46, free chat 12 → 13 of 17. On a phone, routed messages answered in 1.1–1.4 s
against 2.9–5.4 s for questions that search. Four chat turns still search; they need training data (v4.1) or longer
word lists.

## Why

v4 (Gemma 4 E2B + LoRA on `kuya-j-evals/data/train_v4_mixed.jsonl`) was trained only on rows that search, so it calls
`search_kb` for every message. Through the app it dropped free chat from 15/17 (v3) to 12/17: "turuan moko" got DTI
business-name registration steps. Adding a list of things not to search to `TOOL_SYSTEM_PROMPT` scored 11/17 (tried
and reverted; the prompt must stay identical to the training prompt anyway).

## What ran

| Run | Model | Engine | Set | Command |
|---|---|---|---|---|
| A | v4, `kuyaj-v4-Q4_K_M.gguf` (sha256 `d581c02a…`) | llama.cpp `llama-server --jinja -c 8192 -np 4` on an Apple M4 | `androidApp/src/test/resources/conversations.jsonl` (65 turns) and `kuya-j-evals/evals/cebuano_v4.jsonl` (48 turns) | `ConversationEval` (the app's `Orchestrator`), before and after `d5b8266` |
| B | v3, `kuyaj-v3.litertlm` | LiteRT-LM 0.20, GPU | 10 single questions | `BenchReceiver` on a Qualcomm Device Cloud Snapdragon 8 Gen 3 (SM8650) phone, debug build of `d5b8266` |

Before the code change, the rule was replayed on both sets with the Python port of the app's search
(`kuya-j-evals/evals/retrieval.py`): of 101 real questions it would send 1 to chat ("what if it already expired?",
fixed by the follow-up check above); of 12 chat turns it catches 8.

## Findings

| | v4 without router | v4 with router |
|---|---|---|
| 65-turn set | 55/65 | 56/65 |
| ↳ free chat | 12/17 | 13/17 |
| 48-turn Cebuano set | 45/48 | 46/48 |

Phone, run B (`build/qdc/router-phone/router_phone.log`):

| Message | `search_kb` | Model calls | Time |
|---|---|---|---|
| turuan moko | none | 1 | 3.3 s (first call after load) |
| tell me a joke | none | 1 | 1.1 s |
| ano kaya mong gawin? | none | 1 | 1.4 s |
| salamat kuya | none | 1 | 1.3 s |
| pagod na ako sa pila sa gobyerno | "government service queue …" | 1 | 2.2 s |
| Pila ang bayad sa NBI clearance? | "NBI clearance fee amount" | 1 | 5.4 s |
| Unsa ang hotline sa MMDA? | "MMDA hotline" | 1 | 2.9 s |
| Kinsa ang presidente karon? | "current president" | 1 | 3.2 s |
| Unsaon pag-renew sa akong driver's license? | "Driver's license renewal …" | 1 | 13.1 s |

All four real questions answered with the record's value (₱160, 136, Marcos, renewal steps).

## Still searching, and why

| Message | Why the router lets it through |
|---|---|
| "salamat kuya" right after an answer | The follow-up check searches it with the previous question and finds records |
| "pagod na ako sa pila sa gobyerno" | *pila* and *gobyerno* match records |
| "ano ang ibig sabihin ng CENOMAR?" | The records have CENOMAR (fees, not a definition) |
| "what is 15% of 2000?" | Took the search path; the model then refused |

## Bisaya small talk (commit `46cc60f`)

The first version (`d5b8266`) still searched 6 of 30 everyday Bisaya, Hiligaynon and Waray chat lines, for two reasons:
a match one letter off counted ("imong" ~ "Church **Among** The Palms", "naa" ~ "NEA"), and "pila" counted as a fee
question ("Pila na imong edad?", "Kapoy kaayo ang pila sa munisipyo"). Changes:

- Only an exact or prefix word match counts (`Hit.words >= 1`), the rule the search already applies to one-word questions.
- Fee words alone don't make a fact question; hotline, office-holder and history words still do ("Kinsa ang presidente?"
  only matches "president" one letter off).
- A message after another one is always searched together with it, whether or not the first was answered from the
  records (the replay showed "what if it already expired?" going to chat after a first answer without sources).

| Check | `d5b8266` | `46cc60f` |
|---|---|---|
| 30 Bisaya/Hiligaynon/Waray chat lines, real Kotlin router | 24 skip the search | 29 (the last: "pag-ingon" matches Pag-IBIG) |
| Real questions in both eval sets sent to chat (replay, real router) | — | 0 of 93 (87 search, 6 fixed replies) |
| v4, 65-turn set | 56/65, chat 13/17 | **57/65, chat 14/17** |
| v4, 48-turn Cebuano set | 46/48 | 46/48 |
| Phone (SM8650, v3): 8 Bisaya chat lines | — | no `search_kb`, 1 model call, 0.96–3.05 s |
| Phone: 4 real questions | — | searched, answered with the record's value, 2.9–5.4 s |

Phone log: `build/qdc/router-phone/bisaya_phone.log`. v3's chat replies under `CHAT_SYSTEM_PROMPT` are uneven: "Naa ka
ba diha?" got a Tagalog "no record", "Kapoy kaayo ang pila sa munisipyo" a reply about political opinions, and one
reply named "BetterGov.pw". That is the chat prompt and model, not the routing.

## Not checked

- v4 on the phone: it has no `.litertlm` yet (the converter has no Linux arm64 build).
- Run B used v3's chat replies; the routing is model-independent, the reply wording is not.
- One run each; llama.cpp results move by about ±3 turns between runs of the same model.
