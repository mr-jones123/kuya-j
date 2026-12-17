# v4 on a phone: Snapdragon 8 Gen 3, December 2026

**Summary.** Kuya J v4 (Gemma 4 E2B + LoRA, `kuyaj-v4.litertlm`, sha256 `cfad57ff…`, 3,016,609,104 bytes) in the app's
debug build at `46cc60f` (with the small-talk router), on a Qualcomm Device Cloud SM8650 phone: **58/65** on the
65-turn set and **47/48** on the 48-turn Cebuano set. Median answer 4.4 s at 23.5 tokens/s. Two answers were confident
and wrong with a source card ("Sino si Jose Rizal?", "ano ang ibig sabihin ng CENOMAR?"), one answer ran 55 s until the
watchdog cut it, and after about 6 minutes of back-to-back answers the phone throttled to about 9 tokens/s.

## What ran

| | |
|---|---|
| Model file | built by `kuya-j-evals/train/convert_hf_job.sh` on a Hugging Face Jobs `cpu-xl` machine (job `6b24196decc075d8acb9ca5b`); private repo `go-geta/kuyaj-v4` |
| On the phone | downloaded by the phone with a signed link to `files/models/custom.litertlm` (debug builds load it as `ModelCatalog.CUSTOM`); Settings showed "Running on GPU" |
| Sets | `androidApp/src/test/resources/conversations.jsonl` + `kuya-j-evals/evals/cebuano_v4.jsonl` through `BenchReceiver` (multi-turn), scored with `kuya-j-evals/evals/conversations_device.py` |
| Results | `build/qdc/v4-phone/` (`conversations.out.jsonl`, `score_*.txt`, `bisaya.log`, `thermal*.txt`) |

## Scores

| Set | v4, phone (this run) | v4, llama.cpp Q4 (`46cc60f`) | v3, llama.cpp Q4 |
|---|---|---|---|
| 65-turn set | 58/65 (chat 14/17) | 57/65 | 56/65 |
| 48-turn Cebuano set | 47/48 (follow-ups 17/17, unseen records 15/15) | 46/48 | 36/48 |

Bisaya small talk (8 lines, `bisaya.log`): no `search_kb`, 0.9–2.6 s each. Real questions: NBI ₱160, MMDA 136 and
passport ₱950/₱1,200 correct; "Kinsa ang presidente karon?" searched and then answered "Wala koy rekord bahin niana."

## Failures that matter

| Turn | Reply | Why it matters |
|---|---|---|
| "Sino si Jose Rizal?" | "Si Jose Rizal ang tinawag na Pangulong Ramon Magsaysay noong 1932…" | Invented from names and years in several records; the grounding check passes it because each name and year appears in some record. v4 had no history rows. |
| "ano ang ibig sabihin ng CENOMAR?" | "Ang CENOMAR ay isang birth certificate…" | Wrong definition shown with a source card. |
| "how about the requirements?" after a passport question | No end of answer in 55 s; watchdog cut it and showed the record | The app sets no output-token limit (`LiteRtLmEngine.run`); 1 of 113 turns. |
| "Kinsa ang presidente karon?" | "Wala koy rekord bahin niana." | Refusal with the record found. |

## Speed and heat (80 Cebuano questions back to back)

| Time | Skin | NPU sensor | Tokens/s |
|---|---|---|---|
| 0 s | 46.5 °C (warm from earlier runs) | 55.1 °C | 23 |
| 308 s | 52.2 °C | 73.7 °C | 23–27 |
| about 6 min | about 52 °C | about 74 °C | about 9 |

Median answer 4.8 s, 90th percentile 6.8 s, max 17.2 s; 0 watchdog cuts. The December run on a Snapdragon 8 Elite
(v3) did not throttle at 47 °C skin after 5 minutes.

## Not checked

- v3 on this same phone (the comparison above uses llama.cpp for v3).
- A native speaker's judgement of v4's Cebuano.
- Throttling from a cold start; this run began at 46.5 °C skin.
