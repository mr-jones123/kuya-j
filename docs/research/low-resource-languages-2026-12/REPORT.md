# Deep Research: Tagalog and Cebuano for a 2B on-device assistant (Kuya J)

*December 2026. Synthesis of four sub-reports in this folder, each with its own fully cited source list:
[datasets.md](datasets.md), [methods.md](methods.md), [evals.md](evals.md), [models.md](models.md).
Every number below is cited there; links here are the primary ones.*

## Executive summary

**Cebuano is not missing from models; it is missing from measurement and from clean data.** No public benchmark asks a
model to *write* Cebuano: SEA-HELM covers Filipino only, and FilBench's Cebuano tasks are classification, reading and
Cebuano→English translation. Every "this model is good at Bisaya" claim, including SEA-LION's, is therefore inference.
FilBench documents the exact failure we see: models translate Cebuano *aso* ("smoke") as Tagalog *aso* ("dog").

**The problem we see, Cebuano drifting into Tagalog and English, is a known phenomenon called *language confusion*, with
cheap, measured fixes at 2B.** The fixes are multilingual SFT and, above all, preference tuning: monolingual replies
chosen, code-mixed replies rejected. That took a 1.7B model's line-level pass rate from 71% to 99.9% without hurting
accuracy. Script-level tools can't see Cebuano→Tagalog drift, because both use the same letters. So we need our own
Cebuano-vs-Tagalog detector, both to filter data and to measure.

**The recipe the evidence supports:**
- **Base model:** stay on Gemma 4 E2B, or swap in Gemma-SEA-LION-v5-E2B (same architecture, MIT license), but only after
  an A/B test on Cebuano fidelity.
- **What to skip:** vocabulary extension (Gemma's tokenizer is already as efficient on Cebuano as on Tagalog) and
  continued pretraining (LoRA can't do it well, and usable Cebuano text is only about 0.5B tokens).
- **Where to spend the effort:**
  1. grounded, language-filtered, Cebuano-balanced SFT data from an open same-family teacher (gemma-4-31B-it);
  2. a preference or on-policy stage that punishes language mixing and refusals when the record is present;
  3. our own eval with a native-speaker gate.

## Key findings

**Measurement**
1. **No benchmark measures Cebuano generation.**
   - SEA-HELM: Filipino only.
   - FilBench: Cebuano only for classification, reading and translation into English, scored with ROUGE-L.
   - Belebele (Cebuano, Ilocano, Tagalog, Waray) and FLORES+ (Cebuano, Filipino, Ilocano, Waray) test understanding and
     translation, not chat. Neither covers Hiligaynon. → evals.md §1–2.
2. **Copy SEA-HELM's language rule:** an answer in the wrong language scores as a failure. Use the
   language-confusion metrics LPR and WPR (line- and word-level pass rate) from
   [arXiv 2406.20052](https://arxiv.org/abs/2406.20052). That benchmark has no Philippine language, and its word-level
   check can't catch Tagalog words in Cebuano. → evals.md
3. **Language detection is the weak link.**
   - **Hiligaynon:** fastText lid.176, CLD3 and OpenLID have no label for it.
   - **GlotLID:** Cebuano 0.98, but Tagalog only 0.854.
   - **halo-lid** (sapinsapin's own model): reports 0.894 on Philippine sentences and 0.764 on short texts, against
     GlotLID's 0.705 and 0.428. Those are self-reported, and it is CC BY-NC; that's your call, since you own it.
   → evals.md §5
4. **LLM judges agree poorly on low-resource languages** (κ ≈ 0.3 across 25 languages) and favour their own model
   family. Don't judge GLM-made data with GLM. Validate any judge against native speakers (κ ≥ 0.6) first. → evals.md §8

**Data**
5. **Human-written Cebuano and Filipino instruction data is small:**
   - Aya Dataset: 727 Cebuano and 1,241 Filipino (Apache-2.0).
   - MURI-IT: 15,000 Cebuano, 10,854 Waray, 1,892 Ilocano (Apache-2.0); filter it, since some answers come from
     bot-written Wikipedia.
   - The 4.12M Cebuano rows in Aya Collection are machine-translated, so their Cebuano reads like a translation.
   → datasets.md
6. **Synthetic data with tool use exists for Cebuano and Tagalog:** DataSmith (Apache-2.0, December 2026), 5,000 rows
   per language per variant. Its teacher used search and dictionary tools, and fine-tuning Gemma-3-12B on it beat
   teacher-only data (low-to-mid-resource Global-MMLU 55.9 vs 52.1;
   [arXiv 2612.04691](https://arxiv.org/abs/2612.04691)). → datasets.md, methods.md §7
7. **Tool-use data exists only for Tagalog:** MASSIVE-Agents, 929 function calls, CC BY 4.0. For grounded Q&A,
   WebFAQ v2 has Tagalog 92,508, Cebuano 20,292, Ilocano 12,244 and Waray 1,555 FAQ pairs (ODC-BY). These can be recast
   as "answer from this record" rows. → datasets.md
8. **Much "Cebuano" data isn't Cebuano.**
   - Cebuano Wikipedia has 6.1M articles but only 205 active users; most articles were written by a bot.
   - An audit of crawled "Hiligaynon" web text found 44% English, 22% Tagalog, 12% Hiligaynon.
   - Training on unfiltered data teaches the drift we're trying to remove. → datasets.md
9. **License traps for a CC BY dataset:**
   - non-commercial: CebuaNER, NLLB, Tiny Aya, the Waray/Hiligaynon Alpaca translations;
   - GPL: TLUnified-NER, TagaloGuanaco;
   - and many community sets state no license at all. → datasets.md, models.md

**Methods**
10. **Language confusion: cause and cure.**
    - Drift happens at uncertain decoding steps; English-only tuning causes it.
    - About 10% multilingual SFT data nearly eliminates it ([2406.20052](https://arxiv.org/abs/2406.20052)).
    - ORPO pairs (monolingual chosen, code-mixed rejected) took SmolLM2-1.7B from 71.2% to 99.9% LPR>0.9
      ([2505.19116](https://arxiv.org/abs/2505.19116)).
    - Our model's own Tagalog-leaking Cebuano answers are free "rejected" examples. → methods.md §1
11. **Retrieved records pull answers toward their own language.** English context cut answers staying in the user's
    language from 92% to 68% ([2511.09984](https://arxiv.org/abs/2511.09984)). Tool arguments also come out in the
    wrong language. So train on English records answered in Cebuano, with English search keywords. → methods.md §10
12. **Where language lives in the model:** the bottom and top layers. Tuning only the last layers took language
    consistency from under 20% to over 98%. → The LoRA must cover all layers. methods.md §3
13. **LoRA is enough for SFT and RL, not for continued pretraining**
    ([2405.09673](https://arxiv.org/abs/2405.09673), [2506.00288](https://arxiv.org/abs/2506.00288)). With all-layer
    LoRA at about 10× the learning rate, LoRA matches full fine-tuning on post-training-sized data. → methods.md §4
14. **Vocabulary extension isn't worth it.** Measured on the same 488 passages, Gemma 4's tokenizer uses 1.82 tokens
    per word for Cebuano, 1.84 for Tagalog and 1.24 for English. SEA-LION v5 kept the base tokenizer. → methods.md §2.1
15. **The teacher's family matters more than its size.** Gemma 3 27B and Aya Expanse 32B were the best teachers, and
    same-family teacher–student pairs ranked in the top two. On Tagalog fluency, Gemma 3 27B scored 4.10, GPT-4o-mini
    2.80 and Aya Expanse 2.48 ([2604.11290](https://arxiv.org/abs/2604.11290); one annotator). Teachers fail on
    languages they can't write: that's the invented Ilocano word. → methods.md §7
16. **On-policy beats offline.** Online RLOO beat offline DPO (54% vs 47% win rate across 23 languages). On-policy
    distillation is far cheaper than RL and undoes forgetting. AI Singapore built Gemma-SEA-LION-v5-E2B exactly this
    way, from Gemma 4 E2B with gemma-4-31B-it as teacher. → methods.md §8
17. **RL with a language-consistency reward works, but costs accuracy at 1.5–3B**
    ([2506.05850](https://arxiv.org/abs/2506.05850), [2510.07300](https://arxiv.org/abs/2510.07300)). Prefer ORPO/DPO
    pairs or on-policy distillation first. → methods.md §9

**Models**
18. **SEA-HELM Filipino scores (24 Nov 2026), small models:**
    - Nemotron-SEA-LION-v5-E4B 73.53, but 5.34 GB at 4-bit, too big;
    - **Gemma-SEA-LION-v5-E2B 66.14**;
    - Gemma 4 E2B 58.98;
    - Qwen3.5-4B 56.76.

    No SEA-LION model lists Cebuano. Qwen3.5 (medium confidence), Sailor2 and MADLAD/NLLB do. → models.md
19. **Our current teacher isn't the problem for Tagalog.** On SEA-HELM Filipino, GLM 5.3 Flash scores 77.36, close to
    the best open models (Gemma 4 31B 78.91, Qwen3.5-397B 78.24, DeepSeek V4 Pro 77.74). Closed models top out at
    81.32, and their terms forbid training competing models. For Cebuano, every model's evidence is weak. → models.md
20. **Translation models beat LLMs at writing *into* small languages.** NLLB beat a 27B regional LLM translating into
    Waray (chrF++ 52.55 vs 48.04). Use MADLAD (Apache-2.0) to check that output really is the target language and for
    back-translation; NLLB is non-commercial. → models.md

## Detailed analysis: what to do, in order

| Step | What | Evidence | Cost | Expected effect |
|---|---|---|---|---|
| 0 | **Measure first.** A Cebuano/Tagalog/English detector, based on function-word lexicons plus halo-lid or a small fastText model trained on our data. Report LPR/WPR per language, record-present refusals, key facts right, record-absent honesty, tool-argument language. | F1–F4 | days | Makes every later step measurable |
| 1 | **Free decoding and prompt fixes.** Lower temperature for answers. Put the language instruction on its own, near the end of the prompt. A/B any few-shot examples (they hurt LPR 98.6→68.3 in one study). Try a logit penalty on Tagalog-only function words for Cebuano users, if LiteRT supports it (unverified). | F10 | hours | Some reduction in drift |
| 2 | **Base model A/B:** Gemma 4 E2B vs Gemma-SEA-LION-v5-E2B. Same LoRA, same data, compared on Step 0 metrics. Turn SEA-LION's thinking off; it is not safety-aligned. | F16, F18 | 1–2 days | Unknown for Cebuano: that's the point of the test |
| 3 | **Rebuild the SFT data:** at least as many Cebuano rows as Tagalog. Teacher gemma-4-31B-it (Apache-2.0, same family, self-hostable), screened against GLM and Qwen on about 50 Cebuano samples a native speaker rates. Ground every row in the app's records with the app's real search; code fixes the tool call and the teacher writes only the user turn and the reply. Seed the user turns from Aya, MURI-IT and WebFAQ. Filter rows with the detector and reject whole runs that drift. Include English records answered in Cebuano, multi-turn follow-ups in tool format, paired record-present/record-absent examples, and 10–20% English. | F5–F11, F15 | 1–2 weeks | The largest single gain on fidelity and grounding |
| 4 | **LoRA on all layers** (attention and MLP), learning rate about 10× the full fine-tuning one. Make sure the last layers are covered. | F12, F13 | — | Better hold on the reply language |
| 5 | **Preference stage:** ORPO/DPO pairs. Chosen: monolingual Cebuano, grounded. Rejected: our model's own Tagalog-leaking, refusing or ungrounded answers. Optional on-policy distillation from the same teacher. | F10, F16, F17 | days | Language confusion near zero in the ORPO study; fewer refusal reflexes |
| 6 | **Native-speaker gate per release:** 2–3 raters per language. | F4 | per release | Catches what metrics miss |

**Pass thresholds to start from** (the evals researcher's suggestions, not from a source):
- At least 90% of Cebuano replies fully in Cebuano (95% at release); at most 3% of sentences in Tagalog, at most 5% in English.
- Record present: refusals at most 5%, key facts right in at least 90%.
- Record absent: correctly says "no record" in at least 90%.
- Search keywords in the expected language at least 95% of the time.
- Belebele and FLORES within 2 points of the base model.

## Contrarian views and risks
- **SEA-HELM is run by AI Singapore, which also makes SEA-LION.** Its Qwen-based 9B scored below the model it was built
  from. Don't pick the base on SEA-HELM alone.
- **A SEA-LION base may make the Tagalog pull worse**, since it was tuned on Filipino, not Cebuano. Only the A/B test
  answers that.
- **Language-consistency rewards cost accuracy in small models.** A fluent Cebuano answer with the wrong fee is worse
  than a correct answer in Taglish. Gate on fidelity *and* grounding together, never fidelity alone.
- **Lexicon detectors give false alarms** on short chat lines and on code-switching that real users write (Bisaya with
  English words is normal). The target is "replies in the user's register", not purity.
- **Several key numbers rest on single studies or one annotator**: the teacher-fluency ranking, the ORPO result on
  Korean, halo-lid's self-reported scores.
- **Ilocano, Hiligaynon and Waray: no teacher writes them reliably** (see the invented Ilocano word for "thank you").
  Treat them as unsupported until native data exists.

## Open questions
- **Cebuano writing quality, per model:** does any model write good Cebuano? Nobody has published this. Our Step 0 eval
  would be the first measurement.
- **Gemma 4's languages:** is Cebuano in Gemma 4's 140+? Not confirmed.
- **The SEA-LION conversion:** does Gemma-SEA-LION-v5-E2B convert through our `.litertlm` pipeline, keeping GPU speed
  (the KV-sharing restore)?
- **Licensing:**
  - the FilBench repo has no license I could find;
  - HPLT 2.0's license is unverified;
  - and gemma-4-31B-it outputs for a CC BY dataset need a check of Gemma's terms (models.md has the wording).
- **Government text:** a corpus of LGU ordinance translations (councils must translate them by law) would be the
  best native civic Cebuano. None was found.

## Sources
Each sub-report ends with its full source list (URL plus a one-line note): datasets.md, methods.md, evals.md and
models.md, together about 150 sources. The most important primary ones:
- https://arxiv.org/abs/2406.20052: language confusion: metrics LPR/WPR, causes, mitigation by multilingual SFT and preference tuning
- https://arxiv.org/abs/2505.19116: ORPO against code-mixing on SmolLM2-1.7B
- https://arxiv.org/abs/2511.09984: language drift in multilingual RAG
- https://arxiv.org/abs/2604.11290: teacher choice for multilingual distillation, including Tagalog fluency
- https://arxiv.org/abs/2612.04691: DataSmith, tool-grounded synthetic data incl. Cebuano/Tagalog
- https://arxiv.org/abs/2405.09673 and https://arxiv.org/abs/2506.00288: LoRA vs full fine-tuning; continued pretraining with English replay
- https://thinkingmachines.ai/blog/lora/ and https://thinkingmachines.ai/blog/on-policy-distillation/: LoRA recipe; on-policy distillation
- https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B: candidate base: how it was trained, its languages
- https://leaderboard.sea-lion.ai/: SEA-HELM Filipino scores (data 24 Nov 2026)
- FilBench (blog https://huggingface.co/blog/filbench, code github.com/filbench/filbench-eval): Cebuano tasks, the *aso* false friend

## Rerun inputs
workflow: firecrawl-deep-research
topic: low-resource Tagalog/Cebuano for a 2B on-device civic assistant: datasets, methods, measurements, models
depth: exhaustive (4 parallel researchers)
output: markdown, build/research/REPORT.md
