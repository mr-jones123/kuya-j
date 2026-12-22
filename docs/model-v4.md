# The v4 model

**Kuya J v4** is Gemma 4 E2B fine-tuned on 5,330 new examples (3,208 Cebuano, 2,122 Tagalog, the rest kept from
v3) so that it answers in Cebuano instead of Tagalog and stops saying "no record" when the record is there. It is
on a Qualcomm Device Cloud Snapdragon 8 Gen 3 phone as `kuyaj-v4.litertlm` (private repo
`go-geta/kuyaj-v4`, sha256 `cfad57ff…`), not yet the app's public download.

## Why v4

Reproduced with the real v3 weights ([repro notes](research/v4-on-phone-2026-12.md) and the small-talk router
research):

- **Refused with the record in front of it:** v3 said "no record" on 7 of 43 answers whose record was found
  (16%); 31% of v3's training examples were refusals.
- **Cebuano came out in Tagalog:** 111 of v3's 1,187 examples were Cebuano; 12 of 40 Cebuano answers on llama.cpp
  came back in Tagalog, and adding "karon" ("now") to the NBI fee question dropped the right answer from 4/4 to 1/4.
- **Follow-ups lost the topic:** no v3 tool-format example contained a follow-up (0 of 423), so "unsa may
  requirements?" after a passport question searched "requirements" alone and answered about the Mayor's permit.

## The data

`kuya-j-evals/data/train_v4_mixed.jsonl`, 6,162 rows (see [The synthetic dataset](dataset.md#versions)).

| | v3 | v4 |
|---|---|---|
| Rows | 1,187 | 6,162 |
| Cebuano | 111 | 3,225 |
| Tool-format follow-ups | 0 | 961 v4 rows (+ kept v3 follow-ups) |
| Questions grounded in the app's real search | partly | every v4 row: the keywords must find the record |
| Refusal or "no record" | 31% | 13% (611 no-record + 192 safety refusals) |

v4 rows came from `google/gemma-4-31b-it` on OpenRouter ($1.88 for 5,330 rows) using
`kuya-j-evals/distill/generate_v4.py`: one of 462 non-history records, a question in Cebuano or Tagalog in a
realistic style, English search keywords that must find the record in the app's search (the Python port of
`SearchIndex.kt`), and an answer from the results. Three kinds: single question, follow-up (in the app's
`RECENT CONVERSATION` layout, bot turns cut to 300 characters), and no-record (the answering record removed).
Code adds the record's own `Source:` line. Rejected: keywords that miss the record or carry the answer ("DSWD
Secretary Rexlon Gatchalian"), numbers not in the results, missing asked fact, Tagalog function words in Cebuano,
invented Cebuano words (not in FineWeb-2 Cebuano, `data/vocab_fw2.json`), answers over 450 characters.

## Training

| | |
|---|---|
| Base | `google/gemma-4-E2B-it` and `aisingapore/Gemma-SEA-LION-v5-E2B` (same architecture, weights and size) |
| Method | LoRA rank 16, alpha 32, dropout 0.05, language layers only, as v3 (`kuya-j-evals/train/train_lora.py --base … --no-merge`) |
| Data | `train_v4_mixed.jsonl` |
| Schedule | 2 epochs (732 steps), lr 1e-4, effective batch 16 |
| Hardware | DGX Spark (GB10), 3.5 h (Gemma base) and 4.0 h (SEA-LION base), 16–17 s/step |
| Eval loss | 0.1944 (Gemma base), 0.1945 (SEA-LION base) |

No-search examples were not included, so v4 searches on every message; the app's small-talk router handles that
([answering.md](answering.md#1-before-any-search)).

## From adapter to phone

The converter (`litert-converter`) ships for x86 Linux and Apple Silicon only; the Spark is aarch64 and the Mac
has 17 GB of RAM. It runs on a Hugging Face Jobs `cpu-xl` machine (16 vCPU, 124 GB, $1/hour), under the
`go-geta` account (`kuya-j-evals/train/convert_hf_job.sh`, about 40 minutes, under $1):

```bash
# adapter: Spark -> Mac -> private repo go-geta/kuyaj-v4 (adapter/ and scripts/)
hf jobs run -d --flavor cpu-xl --timeout 2h --secrets HF_TOKEN python:3.12 bash -c \
  "pip install -q 'huggingface_hub[cli]' && hf download go-geta/kuyaj-v4 scripts/convert_hf_job.sh --local-dir /s && bash /s/scripts/convert_hf_job.sh"
```

The export uses the faster recipe from the v3 re-export (`--apply_gpu_composites=True --prefill_lengths=128,1024`,
`dynamic_wi4b32_afp32`) and the same library pins as `convert_litertlm.sh` (jax 0.12.0.1, litert-lm-builder
0.18.1). It restores 60 shared-KV tensors during the merge, as v3 did. `kuyaj-v4.litertlm` is 3,016,609,104 bytes,
sha256 `cfad57ff4683ba2cf68c32393bcb29afa684eb6d1429f91cf459428f6ee14689`. GGUF for llama.cpp:
`kuya-j-evals/models/kuyaj-v4-Q4_K_M.gguf` (sha256 `d581c02a…`).

Debug builds load it by downloading it to `files/models/custom.litertlm` (`ModelCatalog.CUSTOM`); the QDC phone
has `curl` and fetched it with a signed URL.

## Results

### Five models through the app's search-then-answer flow

`kuya-j-evals/evals/eval_v4.py` on `cebuano_v4.jsonl` (48 turns, 36 Cebuano answerable + 5 no-record, 7 Tagalog),
greedy, full precision on the Spark with the same tool prompt, history layout and search merge as the app:

| Model | Fact right | Refused with record there | Honest no-record | Cebuano replies with Tagalog | Follow-ups | Unseen records |
|---|---|---|---|---|---|---|
| Stock Gemma 4 E2B | 84% | 0% | 2/5 | 78% | 9/10 | 12/14 |
| Stock Gemma-SEA-LION-v5-E2B | 97% | 0% | 3/5 | 81% | 10/10 | 14/14 |
| v3 | 84% | 16% (7/43) | 4/5 | 6% | 9/10 | 13/14 |
| **v4 on Gemma** | **100%** | **0%** | **5/5** | **0%** | **10/10** | **14/14** |
| v4 on SEA-LION | 100% | 0% | 5/5 | 3% | 10/10 | 14/14 |

Same scores, same size: SEA-LION v5 E2B lists Filipino but not Cebuano and answered 1 Cebuano question in Tagalog.
v4 on Gemma is the pick.

### In the app's own code (llama.cpp Q4, and the phone)

`ConversationEval` / `BenchReceiver`, 113 turns:

| | 65-turn set | 48-turn Cebuano set |
|---|---|---|
| v3, llama.cpp | 56/65 | 36/48 |
| v4, llama.cpp, before the router | 55/65 (chat 12/17) | 45/48 |
| **v4, llama.cpp, with the router** | **57/65 (chat 14/17)** | **46/48** |
| **v4, Snapdragon 8 Gen 3 phone, with the router** | **58/65** | **47/48** |

Phone speed: median answer 4.4–5.1 s, 23.5 tok/s; Bisaya small talk 0.9–2.6 s with no search. After about 6
minutes of back-to-back answers at 52 °C skin the phone throttled to about 9 tok/s.

### Known problems on the phone

- **Confident wrong answers pass the grounding check:** "Sino si Jose Rizal?" got an invented biography from
  names and years in several records; "CENOMAR" was called a birth certificate. v4 had no history rows.
- **One answer ran 55 s** (passport requirements) until the watchdog cut it: the app sets no output-token limit.
- **One refusal with the record found:** "Kinsa ang presidente karon?" → "Wala koy rekord bahin niana."
- **No native-speaker review yet;** Tagalog was counted by word list, not by a person.

## Files

- Data, generator, eval set and harness: `kuya-j-evals/data/train_v4_mixed.jsonl`,
  `distill/generate_v4.py`, `evals/cebuano_v4.jsonl`, `evals/eval_v4.py`, `evals/summarize_v4.py`,
  `train/convert_hf_job.sh` (that repository is a local git repo without a remote).
- Phone results: `build/qdc/v4-phone/` (git-ignored), summaries in
  [research/v4-on-phone-2026-12.md](research/v4-on-phone-2026-12.md).
- Research behind the choices: [research/low-resource-languages-2026-12](research/low-resource-languages-2026-12/REPORT.md).
