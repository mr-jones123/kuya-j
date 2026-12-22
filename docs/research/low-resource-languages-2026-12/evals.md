# Measuring Tagalog and Cebuano/Bisaya quality in an LLM: benchmarks, metrics, and an eval plan for Kuya J

*Research date: December 2026 (live sources fetched 8–9 Dec 2026). Author: rs-evals subagent. Every number below comes from a source I fetched. Where a source is secondary or self-reported, I say so. Thresholds in §3 are my recommendations, not sourced facts.*

---

## 1. Key findings

1. **No public leaderboard measures Cebuano generation in a chat setting.** SEA-HELM covers Filipino but not Cebuano. Its paper lists Filipino, Indonesian, Tamil, Thai and Vietnamese ([arXiv 2502.14301](https://arxiv.org/html/2502.14301)). The current repo's data files only carry the language codes `en, id, ms, my, tl, vi, zh`, with no `ceb` ([SEA-HELM git tree](https://api.github.com/repos/aisingapore/SEA-HELM/git/trees/main?recursive=1)). SEA-IFEval's config lists `en, id, vi, th, tl, jv, su, ta`, also with no `ceb` ([config.yaml](https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/seahelm_tasks/instruction_following/ifeval/config.yaml)). FilBench is the only LLM suite with Cebuano tasks, and all of them are classification, readability, or CEB→ENG translation ([arXiv 2508.03523](https://arxiv.org/html/2508.03523)). Generating Cebuano is not measured anywhere. **Kuya J has to build its own Cebuano generation eval.**
2. **FilBench is the closest off-the-shelf harness.** It has 4 categories (Cultural Knowledge, Classical NLP, Reading Comprehension, Generation) and 12 subtasks over Filipino, Tagalog and Cebuano. Its Cebuano sources are CebuaNER, SIB-200 ceb, the Cebuano Readability Corpus and CEB→ENG translation. Generation is scored only with ROUGE-L ([paper](https://arxiv.org/html/2508.03523)). It runs on a lighteval fork, with tasks such as `filbench|cebuaner_ceb_mcf|0|0` ([filbench-eval README](https://raw.githubusercontent.com/filbench/filbench-eval/main/README.md)). The GitHub API reports no repo-level license (`/license` → 404). Per-dataset licenses are in Appendix B of the paper. Native speakers agreed strongly on a subset: Fleiss' κ 0.816 (intra-group) and 0.876 (inter-group) on multiple-choice items, and ROUGE-L 0.76/0.78 on generation ([paper Table 5](https://arxiv.org/html/2508.03523)).
3. **FilBench documents the exact failure Kuya J sees: Tagalog meanings bleed into Cebuano.** "Kung naay aso, naay kayo" should be "Where there is smoke, there is fire". Qwen 2.5 7B rendered it as "If there is a dog, there is you" (*aso* means smoke in Cebuano and dog in Tagalog). SEA-LION v3 70B made the same error ([FilBench, Finding #3](https://arxiv.org/html/2508.03523)). Kuya J's eval needs a **false-friend probe set** (aso, libog, etc.), not just averages.
4. **SEA-HELM already gates scores on language, which is the template to copy.** SEA-IFEval reports *language-normalised accuracy* (`overall_lang_normalized_acc`): an answer in the wrong language counts as a failure. The check uses `fast_langdetect`, a fastText-LID wrapper ([if_eval.py](https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/seahelm_tasks/instruction_following/ifeval/if_eval.py)). Filipino tasks in the paper's Table 1: PH-Elections sentiment and toxicity, Belebele, XNLI, Balanced COPA, XL-Sum (ROUGE-L), FLORES (MetricX-24), SEA-IFEval, SEA-MTBench (win rate, GPT-4 judge) and Kalahi ([arXiv 2502.14301](https://arxiv.org/html/2502.14301)). The leaderboard was last updated 24 Nov 2026 and covers 8 languages ([leaderboard.sea-lion.ai](https://leaderboard.sea-lion.ai/)). A third-party aggregator lists **Gemma 4 E2B-it at 59.0 on SEA-HELM Filipino (rank 45 of 57)**, against 78.9 for Gemma 4 and 65.2 for E4B-it ([llminfo.org](https://llminfo.org/benchmarks/aisg-sea-helm-filipino)). This is secondary and I did not match it against the official table.
5. **The Language Confusion Benchmark (LCB) defines the metrics but does not cover Philippine languages.** Its 15 languages exclude tl, ceb and every other Philippine language. The metrics are LPR (share of responses where every line is in the target language, checked with fastText), WPR, and LCPR, the harmonic mean of the two ([arXiv 2406.20052](https://arxiv.org/html/2406.20052); [repo, Apache-2.0](https://raw.githubusercontent.com/Cohere-Labs-Community/language-confusion/main/README.md)). **Pitfall:** for Latin-script languages, LCB's word-level check only looks for *out-of-Unicode-range characters*. It cannot catch English or Tagalog words inside Cebuano text, so Kuya J needs a lexical or sentence-level check of its own.
6. **Language ID is the weak link for ceb/tl/hil.**
   - fastText `lid.176` has `ceb, tl, ilo, war, bcl, pam` but **no `hil`**. License CC BY-SA 3.0 ([fasttext.cc](https://fasttext.cc/docs/en/language-identification.html)).
   - CLD3 has `ceb` and `fil` but no `hil`, and the repo is **archived** (Apache-2.0) ([README](https://raw.githubusercontent.com/google/cld3/master/README.md), [API](https://api.github.com/repos/google/cld3)).
   - OpenLID-v3 has `ceb_Latn, fil_Latn, ilo_Latn, war_Latn, pag_Latn` but **no `hil` or `tgl`** ([arXiv 2602.13139](https://arxiv.org/html/2602.13139)). The HF model is tagged GPL-3.0 ([HF API](https://huggingface.co/api/models/HPLT/OpenLID-v3)).
   - GlotLID (2,060 labels in v4, license "apache-2.0-plus-notices", [card](https://huggingface.co/cis-lmu/glotlid/raw/main/README.md)) reported F1 0.980 for ceb, **0.854 for tgl** and 0.987 for hil on its own test set, and 0.995 (ceb) and 0.999 (tgl) on FLORES-200 ([arXiv 2310.16248](https://arxiv.org/html/2310.16248)).
   - On *human-labelled* Philippine sentences, the **halo-lid** model card reports: halo-lid accuracy 0.894 vs GlotLID v3 0.705; accuracy on texts of ≤5 words 0.764 vs 0.428; ceb 0.876 vs 0.604; hil 0.824 vs 0.676 ([sapinsapin/halo-lid card](https://huggingface.co/sapinsapin/halo-lid/raw/main/README.md)). halo-lid is **CC-BY-NC-4.0 (research use)**. It lumps Tagalog and Filipino under `fil`. Its numbers are self-reported by the same org (sapinsapin), and the card contradicts itself on Waray (0.804 in the table, "0.71" in the text).
7. **Ready-made Cebuano and Ilocano comprehension data exist (multiple-choice, not generation).**
   - Belebele has `ceb_Latn, tgl_Latn, ilo_Latn, war_Latn`, no `hil`. CC-BY-SA-4.0 ([HF card](https://huggingface.co/datasets/facebook/belebele/raw/main/README.md)).
   - FLORES+ has `ceb_Latn, fil_Latn, ilo_Latn, pag_Latn, war_Latn`, no `hil`. It is gated ("auto") and CC-BY-SA-4.0 ([HF API](https://huggingface.co/api/datasets/openlanguagedata/flores_plus)).
   - WMT24++ has `en-fil_PH` and is Apache-2.0 ([HF API](https://huggingface.co/api/datasets/google/wmt24pp)).
   - Global-MMLU has `fil` (Apache-2.0) ([card](https://huggingface.co/datasets/CohereLabs/Global-MMLU/raw/main/README.md), [paper](https://arxiv.org/html/2412.03304)).
   - INCLUDE has Tagalog, about 530 items, Apache-2.0 ([card](https://huggingface.co/datasets/CohereLabs/include-base-44/raw/main/README.md), [paper](https://arxiv.org/html/2411.19799)).
   - **MMLU-ProX has no Filipino**: 29 language configs, MIT license ([card](https://huggingface.co/datasets/li-lab/MMLU-ProX/raw/main/README.md)).
8. **Learned MT metrics are untested for Cebuano.**
   - MetricX-24 is mT5-initialised and fine-tuned on WMT'15–'22 DA/MQM data ([README](https://raw.githubusercontent.com/google-research/metricx/main/README.md)). I found no WMT Cebuano data.
   - COMET's encoder, XLM-R, lists `tl` but **not `ceb`** ([xlm-roberta-large card](https://huggingface.co/FacebookAI/xlm-roberta-large/raw/main/README.md)).
   - XCOMET-XL is CC-BY-NC-SA-4.0; wmt22-comet-da is Apache-2.0 ([API](https://huggingface.co/api/models/Unbabel/XCOMET-XL), [API](https://huggingface.co/api/models/Unbabel/wmt22-comet-da)).
   - Work on African languages found existing metrics "suffer from limited language coverage and poor performance in low-resource settings" and needed language-specific human-annotated data (SSA-COMET) ([arXiv 2506.04557](https://arxiv.org/html/2506.04557)).
   - **Use chrF++ as the stable signal for ceb/ilo. Treat COMET/MetricX on Cebuano as unvalidated.**
9. **LLM-as-judge is unreliable for low-resource languages unless validated against people.** Five judges across 25 languages averaged a Fleiss' κ of only about 0.3, with worse results in low-resource languages. Neither multilingual training nor scale fixed it ([arXiv 2505.12201](https://arxiv.org/html/2505.12201)). A survey found 33 of 650 LLM-judge papers address multilingual or low-resource settings. It notes "a tendency to overtrust LLM judgments", recommends validating the judge per language and keeping humans in the loop, and warns that judges overrate output from their own model family ([arXiv 2607.02235](https://arxiv.org/html/2607.02235)). **Kuya J's training data was distilled from GLM 5.3, so GLM-family judges are suspect.**
10. **Tool calling and RAG faithfulness: no Philippine-language benchmark exists, but the failure modes are documented.** "Argument Language Mismatch" means the right tool is called with arguments in the wrong language. It is a leading multilingual tool-calling failure, and SFT is a strong fix ([arXiv 2608.11715](https://arxiv.org/html/2608.11715); MLCL, [arXiv 2601.05366](https://arxiv.org/html/2601.05366)). MEMERAG (native faithfulness and relevance labels) covers only EN/DE/ES/FR/HI ([arXiv 2502.17163](https://arxiv.org/html/2502.17163)). MIRAGE-Bench covers the 18 MIRACL languages on Wikipedia ([arXiv 2410.13716](https://arxiv.org/html/2410.13716)). A 2026 study shows that a wrong-language or wrong-script answer can be *semantically correct*: 120 of 148 script-switched answers remained correct. **Score language and faithfulness as separate axes** ([arXiv 2610.02926](https://arxiv.org/html/2610.02926)).

---

## 2. Detailed tables

### 2a. Benchmarks and leaderboards

| Resource | Measures | tl/fil | ceb | ilo/hil/war | License | How to run | Pitfalls |
|---|---|---|---|---|---|---|---|
| **SEA-HELM** ([paper](https://arxiv.org/html/2502.14301), [repo MIT](https://github.com/aisingapore/SEA-HELM), [LB](https://leaderboard.sea-lion.ai/)) | 5 pillars: NLP classics, LLM-specifics (SEA-IFEval with language-normalised accuracy, SEA-MTBench), linguistics, culture (Kalahi), safety. Added in 2026: Global-MMLU-lite tl, Kalahi-Judge, SEA-NLI ([README](https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/README.md)) | Yes (FIL) | **No** | No | Repo MIT; per-dataset licenses vary | `uv sync`; MT-Bench judging needs an OpenAI key (gpt-4.1); MetricX-24 XXL for translation | Translation scored with MetricX; chat scored by a GPT judge; scores across 8 runs (Aug 2026 aggregation). Too heavy to run every iteration on a 2B LoRA |
| **FilBench** ([paper](https://arxiv.org/html/2508.03523), [repo](https://github.com/filbench/filbench-eval)) | CK, CN, RC, GN; 12 subtasks | Yes | Yes: CebuaNER, SIB-200 ceb, Cebuano readability, CEB→EN MT (RC also uses Belebele; which language subsets, unverified) | No | Repo: none detected via API; datasets per App. B | lighteval fork; `filbench|<task>|0|0` | Generation scored only with ROUGE-L; Cebuano is tested only as a *source* language (CEB→EN), never as output |
| **Batayan** ([paper](https://arxiv.org/html/2502.14911), CC BY-SA 4.0 paper license) | 8 tasks incl. summarisation, causal reasoning, MT (FLORES), NLI (XNLI), paraphrase (PAWS), QA (Belebele), sentiment; Tagalog + Taglish | Yes | No | No | Shipped inside SEA-HELM | via SEA-HELM | Built specifically to reduce translationese; native-speaker adaptation; IAA with Cohen's κ / Krippendorff's α |
| **Kalahi** ([paper](https://arxiv.org/abs/2409.15380), [repo CC-BY-4.0](https://github.com/aisingapore/kalahi)) | 150 hand-made Filipino cultural prompts; multiple-choice + open generation | Yes | No | No | CC-BY-4.0 | `kalahi/evaluation.py`; also in SEA-HELM | Small; culture, not civic facts |
| **BHASA** ([paper](https://arxiv.org/html/2309.06085)) | Original SEA suite: ID, VI, TH, TA only | No | No | No | — | Merged into SEA-HELM (README) | Superseded |
| **SEACrowd** ([paper](https://arxiv.org/html/2406.10118); code Apache-2.0) | Data hub of ~1,000 SEA languages plus a benchmark suite ([seacrowd-experiments](https://github.com/SEACrowd/seacrowd-experiments)) | Yes | Datasets listed | Some | Apache-2.0 code; mixed data licenses | `seacrowd` dataloaders | Paper flags Cebuano and Ilocano as under-resourced and Filipino AI output as low in naturalness. A loader hub, not a fixed leaderboard |
| **Belebele** ([paper](https://arxiv.org/html/2308.16884), [card](https://huggingface.co/datasets/facebook/belebele)) | 4-way reading-comprehension multiple choice on FLORES passages | tgl_Latn | ceb_Latn | ilo, war (no hil) | CC-BY-SA-4.0 | HF datasets / lighteval | Authors warn about translationese and pretraining contamination after open release |
| **FLORES+** ([HF](https://huggingface.co/datasets/openlanguagedata/flores_plus)) | MT dev/devtest | fil_Latn | ceb_Latn | ilo, war, pag (no hil) | CC-BY-SA-4.0, gated | chrF++ via sacrebleu | Wikipedia-style English-origin text; widely used in MT training, so contamination is likely |
| **WMT24++** ([HF](https://huggingface.co/datasets/google/wmt24pp)) | EN→X MT, 4 domains | en-fil_PH | No | No | Apache-2.0 | sacrebleu / MetricX | English source only |
| **Global-MMLU** ([card](https://huggingface.co/datasets/CohereLabs/Global-MMLU)) | Knowledge MCQ, culturally tagged | fil | No | No | Apache-2.0 | lighteval / lm-eval | Translated MMLU (translationese); saturates for knowledge, irrelevant to fluency |
| **INCLUDE** ([card](https://huggingface.co/datasets/CohereLabs/include-base-44)) | Regional exam MCQ, 44 languages | Tagalog (~530) | No | No | Apache-2.0 | lm-eval | Native exam questions; small for tl |
| **MMLU-ProX** ([card](https://huggingface.co/datasets/li-lab/MMLU-ProX)) | 29-language MMLU-Pro | **No** | No | No | MIT | — | Not applicable |
| **KatotohananQA** ([arXiv 2509.06065](https://arxiv.org/html/2509.06065)) | Filipino TruthfulQA | Yes | No | No | not checked | — | Translated |
| **LCB** ([paper](https://arxiv.org/html/2406.20052), [repo Apache-2.0](https://github.com/Cohere-Labs-Community/language-confusion)) | LPR / WPR / LCPR, mono- and cross-lingual | **No** | **No** | No | Apache-2.0 | Prompt CSVs + fastText | Word-level check is weak for Latin scripts; you must supply your own prompts and LID |

### 2b. Language identification for ceb vs tl vs hil

| Tool | ceb | tl/fil | hil | ilo / war | Reported accuracy | License | Notes |
|---|---|---|---|---|---|---|---|
| fastText lid.176 ([page](https://fasttext.cc/docs/en/language-identification.html)) | ✓ | `tl` | ✗ | ✓ / ✓ | not given per language | CC BY-SA 3.0 | Used by LCB; SEA-HELM uses the `fast_langdetect` wrapper |
| CLD3 ([README](https://raw.githubusercontent.com/google/cld3/master/README.md)) | ✓ | `fil` | ✗ | ✗ | — | Apache-2.0, **archived** | Not recommended |
| OpenLID-v3 ([paper](https://arxiv.org/html/2602.13139)) | ✓ | `fil_Latn` | ✗ | ✓ / ✓ | Focus on close Romance/Scandinavian pairs; no PH numbers found | HF tag GPL-3.0 | Hiligaynon gets forced into a neighbour label |
| GlotLID ([paper](https://arxiv.org/html/2310.16248), [card](https://huggingface.co/cis-lmu/glotlid)) | F1 .980 (GlotLID-C), .995 (FLORES), .967 (UDHR) | F1 .854 (GlotLID-C), .999 (FLORES) | F1 .987 (GlotLID-C) | ✓ | sentence-level, clean text | apache-2.0-plus-notices | 1.7 GB for v3 per halo-lid card; on human PH sentences 0.705 accuracy (halo-lid card) |
| halo-lid ([card](https://huggingface.co/sapinsapin/halo-lid)) | .876 | `fil` .930 | .824 | .923 / .804 | Overall .894; ≤5-word texts .764 | **CC-BY-NC-4.0** | 8.5 MB; self-reported on 3,966 PLD sentences; Taglish weaker; `other` covers only id/ms |

### 2c. Translation and generation metrics

| Metric | Reliability for ceb/tl | License | Recommendation |
|---|---|---|---|
| chrF++ (sacrebleu) | Language-agnostic character n-grams; SSA-COMET notes n-gram metrics "correlate poorly with human judgments" in general ([arXiv 2506.04557](https://arxiv.org/html/2506.04557)) | Apache-2.0 (sacrebleu, not checked) | Use for **regression detection** on fixed sets only |
| COMET-22 / XCOMET | XLM-R encoder lacks `ceb` ([card](https://huggingface.co/FacebookAI/xlm-roberta-large/raw/main/README.md)); no ceb validation found | Apache-2.0 / CC-BY-NC-SA-4.0 | Fine for tl (with caution); **do not trust on ceb** |
| MetricX-24 | mT5-based, trained on WMT pairs; SEA-HELM uses it for FIL | per HF model (not checked) | Optional for fil; unvalidated for ceb |
| ROUGE-L | FilBench GN uses it | — | Weak for free-form chat |

---

## 3. What this means for Kuya J: a concrete eval plan

**Principle.** Nothing public measures what fails for Kuya J: Cebuano *output*, grounded civic answers, and multi-turn tool use. Public benchmarks therefore serve only as **forgetting guards**. The main gate is an in-house set built from BetterGov records, scored on three separate axes: **language**, **grounding**, and **tool validity**. The 2610.02926 study shows why the axes must stay separate: an answer can be in the wrong language yet correct.

### 3a. Automatic suite (run every training iteration, about 10–20 minutes on one GPU, greedy plus deployed temperature)

| # | Test | Set | Metric | Pass threshold (recommended) |
|---|---|---|---|---|
| A1 | **Language fidelity, Kuya-J-LCB** | 120 prompts × {tl, ceb} + 40 × {ilo, hil, war}. Mix single-turn, 3-turn follow-ups, and *long-answer* prompts (≥150 words, where drift appears). Include code-switched user turns. | Response-level LPR: every sentence LID = target. Sentence LID = vote of **halo-lid + GlotLID** (halo-lid is NC: internal eval only). Treat proper nouns, agency names and form names as neutral. Also an **English-leak rate** (share of sentences LID=eng) and a **Tagalog-leak rate for ceb** (sentence LID=fil, plus a lexicon of Tagalog-only function words such as *hindi, ito, iyon, kasi, ng* that a native Cebuano speaker must review) | tl LPR ≥ 0.95; ceb LPR ≥ 0.90 now, ≥ 0.95 at release; Tagalog-leak in ceb ≤ 3% of sentences; English-leak ≤ 5% |
| A2 | **False-friend probes** | ~40 ceb items built on Tagalog/Cebuano false friends (e.g. *aso* smoke vs dog, per FilBench Finding #3) | Exact meaning check (MC or keyword) | ≥ 90% |
| A3 | **Grounded answer, record present** | 150 BetterGov records × question (tl/ceb split) | Refusal rate; key-fact exact match (fees, offices, requirements, numbers); unsupported-claim rate via an NLI or judge model validated per A6 | Refusal ≤ 5%; key-fact EM ≥ 90%; unsupported claims ≤ 5% of answers |
| A4 | **Grounded answer, record absent or irrelevant** | 60 items | Correct abstention or redirect | ≥ 90% |
| A5 | **Tool calling** | All A3/A4 items plus 30 multi-turn follow-ups | JSON/schema validity; tool-selection accuracy; *argument language consistency* (the query string in the language the index expects, cf. ALM, [2608.11715](https://arxiv.org/html/2608.11715)); follow-up resolves the coreference | Validity 100%; selection ≥ 95%; ALC ≥ 95% |
| A6 | **Judge calibration** (once per judge change) | 100 items that natives have labelled from §3b | Cohen's κ, judge vs native majority | Use a judge only if κ ≥ 0.6 per language; never a GLM-family judge on GLM-distilled data |
| A7 | **Forgetting guards** | Belebele ceb/tgl/ilo/war (300 each); FLORES+ devtest ceb→eng and eng→fil, eng→ceb (200 each, chrF++); FilBench subset (`cebuaner_ceb`, SIB-200 ceb, readability) | Accuracy / chrF++ vs **base Gemma 4 E2B-it** | No drop > 2 points (Belebele) / > 1.5 chrF++ vs base |
| A8 | **Minor-language lexicon** | 50-term civic glossary per ilo/hil/war (from dictionaries or native speakers), e.g. ilo "thank you" = *agyamanak* | Glossary-term usage correctness in generated answers | ≥ 90%; any invented word is logged |

Report everything per language with bootstrap 95% CIs. With n=120, a binomial CI is about ±4–5 points, so do not chase 1-point changes.

### 3b. Native-speaker protocol (every release candidate)

- **Raters:** at least 2 native speakers per language (3 for ceb, the problem language), from the target region (Cebu/Bohol for ceb; Iloilo/Negros Occidental for hil). Pay hourly. Raters are blind to the model.
- **Items:** 80 per language for tl and ceb, 30 for ilo/hil/war. Sampled from A1/A3/A5, with 25% multi-turn. Include the reference record.
- **Rubric (per response):**
  1. *Language purity* (0–3: 3 = fully target language, natural code-switching only for terms of art; 0 = wrong language).
  2. *Fluency/naturalness* (1–5).
  3. *Faithfulness to record*: pass/fail plus MQM-style error spans: addition (invented fact), omission, wrong number or office, mistranslation, wrong-language span, invented word. Severity: critical, major, or minor. MQM-style span annotation with professional raters is the established MT gold standard ([Freitag et al., arXiv 2104.14478](https://arxiv.org/html/2104.14478)).
  4. *Register/politeness* (po/opo, 1–3).
  5. *Would you trust this answer?* (yes/no).
- **Agreement:** Krippendorff's α on ordinal scales and Cohen's κ on pass/fail, both of which Batayan uses ([arXiv 2502.14911](https://arxiv.org/html/2502.14911)). Target α ≥ 0.6. FilBench reached κ 0.82–0.88 on MC items, so ~0.6 is realistic for open generation. Below that, revise the rubric and adjudicate.
- **Release gate:** ≥ 90% of ceb answers purity = 3; mean fluency ≥ 4.0; **0 critical faithfulness errors** in the sample (rule of three: 0/80 still allows a true rate of up to ~4%); trust = yes ≥ 85%. The automatic suite must agree in direction with the human results. If it does not, fix the automatic suite.

---

## 4. Contrarian views and limits

- **LID is noisy exactly where it matters.** Short chatbot sentences (≤5 words) drop halo-lid to 0.764 and GlotLID to 0.428 (halo-lid card, self-reported). GlotLID's Tagalog F1 is 0.854 on its own test set, and most tools have no Hiligaynon label at all. LID-based LPR will contain false alarms. Spot-check flagged lines by hand and track trends, not absolutes.
- **tl vs fil labels differ across tools** (`tl` in fastText, `fil` in CLD3, OpenLID and halo-lid, `tgl` in GlotLID). Normalise them before scoring.
- **The LCB recipe does not transfer directly to Latin-script languages**: the word-level check won't see English or Tagalog words in Cebuano (LCB paper §2.2).
- **Public benchmarks are contaminated or translationese.** Belebele's authors warn about both. FLORES is widely used in MT training (BLOOMZ was fine-tuned on FLORES-200 per the Belebele paper). Global-MMLU is translated.
- **The FilBench generation score (ROUGE-L) and CEB→EN translation do not test Cebuano output.** A model can score well and still drift into Tagalog when it writes Cebuano.
- **LLM judges average κ ≈ 0.3 across languages** (2505.12201), and judges overrate their own family (2607.02235). Any judge number without native calibration (A6) is unverified.
- **Leaderboard numbers for Gemma 4 E2B** come from llminfo.org, a secondary aggregator. The official table loads through JavaScript, and I did not verify the per-language value directly.
- **halo-lid numbers are self-reported by the same organisation as Kuya J,** and the held-out set comes from the same corpus family (PLD) used for training. That inflates in-domain accuracy. It also needs a license check: CC-BY-NC.
- **Not found:** any validated COMET/MetricX correlation study for Cebuano; any Philippine-language tool-calling or RAG-faithfulness benchmark; any published native-rater IAA for Cebuano chat output.

---

## 5. Sources (all fetched 8–9 Dec 2026)

**Papers (arXiv)**
- https://arxiv.org/html/2508.03523 — FilBench: tasks, Cebuano confusion examples, ROUGE-L scoring, IAA (primary).
- https://arxiv.org/html/2502.14301 — SEA-HELM paper: Table 1 tasks per language; no Cebuano (primary).
- https://arxiv.org/html/2502.14911 — Batayan: 8 Filipino tasks, Taglish, Cohen κ / Krippendorff α (primary).
- https://arxiv.org/abs/2409.15380 — Kalahi: 150 handcrafted Filipino cultural prompts (primary).
- https://arxiv.org/html/2309.06085 — BHASA: ID/VI/TH/TA only (primary).
- https://arxiv.org/html/2406.10118 — SEACrowd: hub plus benchmark; flags ceb/ilo gaps (primary).
- https://arxiv.org/html/2308.16884 — Belebele: limitations on translationese and contamination (primary).
- https://arxiv.org/html/2406.20052 — Language Confusion Benchmark: LPR/WPR/LCPR definitions, fastText (primary).
- https://arxiv.org/html/2505.19116 — Controlling language confusion with ORPO (method context).
- https://arxiv.org/html/2310.16248 — GlotLID: per-language F1 for ceb/tgl/hil (primary).
- https://arxiv.org/html/2602.13139 — OpenLID-v3: supported labels; no hil/tgl (primary).
- https://arxiv.org/html/2505.12201 — Multilingual LLM-as-judge κ ≈ 0.3 (primary, contrarian).
- https://arxiv.org/html/2607.02235 — LLM-judge in low-resource survey plus recommendations (contrarian).
- https://arxiv.org/html/2412.03304 — Global-MMLU: Filipino is mid-resource, included.
- https://arxiv.org/html/2411.19799 — INCLUDE: Tagalog stats.
- https://arxiv.org/html/2503.10497 — MMLU-ProX: 29 languages.
- https://arxiv.org/html/2509.06065 — KatotohananQA: Filipino TruthfulQA.
- https://arxiv.org/html/2601.05366 — MLCL multilingual tool-calling failures (parameter language mismatch).
- https://arxiv.org/html/2608.11715 — Argument Language Mismatch; SFT vs RL fixes.
- https://arxiv.org/html/2502.17163 — MEMERAG: native RAG faithfulness labels (EN/DE/ES/FR/HI).
- https://arxiv.org/html/2410.13716 — MIRAGE-Bench: 18-language RAG arena, surrogate judge.
- https://arxiv.org/html/2506.04557 — SSA-COMET: limits of metrics for low-resource MT (contrarian).
- https://arxiv.org/html/2510.21561 — Language-genus fidelity of LLMs (drift to related languages).
- https://arxiv.org/html/2610.02926 — Wrong-script answers often still correct (metric confound).
- https://arxiv.org/html/2104.14478 — MQM human evaluation methodology (Freitag et al.).
- https://arxiv.org/html/2609.18310 — SEA-LION-v4.8 report (context only; notes Filipino absent from its CPT).

**Repos and code**
- https://raw.githubusercontent.com/filbench/filbench-eval/main/README.md — FilBench runner (lighteval fork).
- https://api.github.com/repos/filbench/filbench-eval/license — returns 404 (no repo license detected).
- https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/README.md — SEA-HELM changelog 2026, setup, judges.
- https://api.github.com/repos/aisingapore/SEA-HELM/git/trees/main?recursive=1 — language codes in task data.
- https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/seahelm_tasks/instruction_following/ifeval/config.yaml — SEA-IFEval languages.
- https://raw.githubusercontent.com/aisingapore/SEA-HELM/main/seahelm_tasks/instruction_following/ifeval/if_eval.py — language-normalised accuracy via fast_langdetect.
- https://raw.githubusercontent.com/aisingapore/kalahi/main/README.md — Kalahi eval modes (MC plus generation).
- https://raw.githubusercontent.com/Cohere-Labs-Community/language-confusion/main/README.md — LCB data and languages.
- https://raw.githubusercontent.com/cisnlp/GlotLID/main/README.md — GlotLID usage.
- https://raw.githubusercontent.com/facebookresearch/belebele/main/README.md — Belebele language list.
- https://raw.githubusercontent.com/google-research/metricx/main/README.md — MetricX-24 training data.
- https://raw.githubusercontent.com/google/cld3/master/README.md and https://api.github.com/repos/google/cld3 — CLD3 languages; archived.

**Hugging Face**
- https://huggingface.co/cis-lmu/glotlid/raw/main/README.md — GlotLID v4 labels, license.
- https://huggingface.co/api/models/HPLT/OpenLID-v3 — GPL-3.0 tag.
- https://huggingface.co/sapinsapin/halo-lid/raw/main/README.md — halo-lid vs GlotLID on human-labelled PH sentences (self-reported).
- https://huggingface.co/datasets/facebook/belebele/raw/main/README.md — configs and license.
- https://huggingface.co/api/datasets/openlanguagedata/flores_plus — configs, gating, license.
- https://huggingface.co/api/datasets/google/wmt24pp — en-fil_PH.
- https://huggingface.co/datasets/CohereLabs/Global-MMLU/raw/main/README.md — fil config, Apache-2.0.
- https://huggingface.co/datasets/CohereLabs/include-base-44/raw/main/README.md — Tagalog, Apache-2.0.
- https://huggingface.co/datasets/li-lab/MMLU-ProX/raw/main/README.md — 29 languages, MIT.
- https://huggingface.co/api/models/Unbabel/XCOMET-XL, https://huggingface.co/api/models/Unbabel/wmt22-comet-da — metric licenses.
- https://huggingface.co/FacebookAI/xlm-roberta-large/raw/main/README.md — XLM-R languages (tl yes, ceb no).

**Web**
- https://leaderboard.sea-lion.ai/ — official SEA-HELM leaderboard (updated 24 Nov 2026; 8 languages).
- https://llminfo.org/benchmarks/aisg-sea-helm-filipino — secondary aggregator of SEA-HELM Filipino scores (Gemma 4 E2B-it 59.0).
- https://fasttext.cc/docs/en/language-identification.html — lid.176 languages and license.
