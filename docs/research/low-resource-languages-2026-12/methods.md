# Training methods for low-resource languages in small (≤4B) LLMs: evidence for Kuya J

*Research subagent `rs-methods`, December 2026. Scope: algorithms and training methods (not a model or dataset survey). I read papers as full-text passages through the Firecrawl research index (`firecrawl research read-paper arxiv:<id>`), with one targeted question per paper. Each arXiv URL below is the paper the passages came from. Model and dataset facts come from the Hugging Face API and model cards I fetched. The Gemma 4 tokenizer measurement is my own, and its method is given in §2.*

**About the sources.** Most sources are arXiv preprints, and many from 2026 are not yet peer-reviewed. Each number is reported as the paper's authors state it, on their models and languages. **No paper here tests Cebuano directly with a ≤4B model.** Every expected gain for Kuya J below is an analogy from another language or model, not a prediction.

---

## 1. Key findings

1. **Language confusion has known causes and fixes that are cheap at 2B.**
   - **When it happens:** at high-entropy decoding steps. At confusion points in Command R, the nucleus was 3.56 tokens and entropy 1.228, versus 1.61 and 0.356 elsewhere ([2406.20052](https://arxiv.org/abs/2406.20052)).
   - **English-heavy tuning makes it worse:** English-only SFT gives a monolingual line-level pass rate (LPR) of 77.8. Multilingual SFT gives 98.3, and multilingual preference tuning gives 98.9. The authors say "just 10% multilingual data is enough to almost eliminate" monolingual line-level confusion ([2406.20052](https://arxiv.org/abs/2406.20052)).
   - **Training against mixed output works on a 1.7B model:** ORPO with monolingual responses as chosen and code-mixed ones as rejected moved SmolLM2-1.7B's LPR>0.9 at T=1.2 from 71.2% to 99.9%, with "no significant performance degradation" on Korean QA ([2505.19116](https://arxiv.org/abs/2505.19116)).
   - **Why plain SFT doesn't fix it:** in pretraining, "the loss of language-confused outputs steadily decreases", so models never learn to avoid mixing ([2505.19116](https://arxiv.org/abs/2505.19116)).
2. **Same-script confusion between related languages (Cebuano→Tagalog) is the hard case. Script-level decoding fixes don't cover it.**
   - The Language Confusion Gate cuts confusion "often by an order of magnitude" (Qwen3-8B Latin-script confusion 12.1%→2.0%). It works only "at script-level granularity" and cannot separate two low-resource languages that share a script ([2510.17555](https://arxiv.org/abs/2510.17555)).
   - Language-ID tools also lose precision on closely related languages, and averaged scores hide this ([2602.13139](https://arxiv.org/abs/2602.13139)).
   - So Kuya J needs its own Cebuano-vs-Tagalog detector, both to filter training data and to measure the problem.
3. **Language behaviour sits mostly in the bottom and top layers. Late layers control which language comes out.**
   - Language-specific neurons are "predominantly located in the bottom and top layers" ([2402.16438](https://arxiv.org/abs/2402.16438)).
   - Language ability in merges sits in "top and bottom transformer layers and multi-head attention", while task skill sits in the middle ([2505.18356](https://arxiv.org/abs/2505.18356)).
   - Tuning only the final layers took language consistency "from <20% to 98+%" while training "only 3–5% of parameters" ([2601.20009](https://arxiv.org/abs/2601.20009)).
   - In 10 of 12 small models (including Gemma-3-1B/4B), zeroing one attention head moves 8.0–51.5% of continuations out of the prompt's language ([2610.25026](https://arxiv.org/abs/2610.25026)).
   - **For Kuya J:** the LoRA must cover all layers, including the last ones. Language fidelity is a narrow, steerable target, not a matter of capacity.
4. **LoRA is enough for SFT- and RL-sized data. It is not enough for learning a language from raw text (continued pretraining).**
   - LoRA "substantially underperforms full finetuning" in continued pretraining, even at high ranks. In instruction tuning, "high ranks can match" full fine-tuning, and LoRA forgets less ([2405.09673](https://arxiv.org/abs/2405.09673)).
   - In language-adaptation continued pretraining, LoRA r=512 "barely improves over the initial model on downstream tasks" ([2506.00288](https://arxiv.org/abs/2506.00288)).
   - Thinking Machines report that LoRA on all layers (including MLP), with a learning rate about 10× the full fine-tuning one, matches full fine-tuning on post-training-sized data. For RL, even rank 1 suffices ([thinkingmachines.ai/blog/lora](https://thinkingmachines.ai/blog/lora/)).
5. **When continued pretraining is done, it replays English (20–25%) and re-warms the learning rate.**
   - Without English data, in-context learning collapses "in the first few steps" (Llama-2-7B, Basque/Arabic/Indonesian). Twenty percent English fixes it, and English only in the first 10% of steps works as well ([2506.00288](https://arxiv.org/abs/2506.00288)).
   - The English→German shift used 25% replay ([2403.08763](https://arxiv.org/abs/2403.08763)).
   - SEA-LION v3's mix was 55% SEA, 25% English and 20% code, over 200B tokens ([2504.05747](https://arxiv.org/abs/2504.05747)).
   - Sailor2 had only 0.5B raw Cebuano tokens. It added just 0.30B Cebuano tokens in a 60B-token annealing stage with 20% replay ([2502.12982](https://arxiv.org/abs/2502.12982)).
   - **For Kuya J:** Cebuano text is scarce even for well-funded labs, and continued pretraining is out of reach on a LoRA budget.
6. **Vocabulary extension is not worth it for Gemma 4 on these languages (my measurement).**
   - The Gemma 4 tokenizer has 262,144 entries.
   - On the same 488 FLORES passages (via Belebele), it uses 1.82 tokens per word for Cebuano, 1.84 for Tagalog, 1.76 for Waray, 1.94 for Ilocano and 1.24 for English. Cebuano is already **at parity with Tagalog**.
   - Vocabulary-expansion speedups appear mainly for non-Latin scripts; German "negligible", Swahili limited ([2406.11477](https://arxiv.org/abs/2406.11477)). Expansion also cost 3–10 points on classification tasks.
   - SEA-LION v4.8 and v5-E2B keep the base tokenizer unchanged ([2609.18310](https://arxiv.org/abs/2609.18310), [HF card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)).
7. **The teacher model matters more than its size, and a same-family teacher helps.**
   - Across 10 teachers and 240 students, "Gemma 3 27B and Aya Expanse 32B are the strongest teachers". Same-family teacher–student pairs rank in the top two ([2604.11290](https://arxiv.org/abs/2604.11290)).
   - On **Tagalog**, the Gemma 3 27B teacher scored fluency 4.10 out of 5; GPT-4o-mini scored 2.80 and Aya Expanse 2.48. This rests on one annotator ([2604.11290](https://arxiv.org/abs/2604.11290)).
   - Generating synthetic data "fails for languages the teacher can't generate" ([2601.14051](https://arxiv.org/abs/2601.14051)). This matches the playground model inventing Ilocano words.
   - Grounding generation in native sources or external tools beats plain translation:
     - UPDESH ([2509.21294](https://arxiv.org/abs/2509.21294)).
     - DataSmith, which includes **Cebuano and Tagalog**. On Gemma-3-12B, low-to-mid-resource Global-MMLU went from 46.3 (no SFT) to 55.9, versus 52.1 for teacher-only data ([2612.04691](https://arxiv.org/abs/2612.04691)).
8. **On-policy methods beat offline ones for multilingual post-training. They are also what AI Singapore did to Kuya J's exact base model.**
   - Online RLOO beat offline DPO (54.0% vs 47.0% win rate across 23 languages) and transferred better to unseen languages ([2407.02552](https://arxiv.org/abs/2407.02552)).
   - Online on-policy distillation reached 74.4% on AIME'24 with 1,800 GPU-hours, versus 67.6% and 17,920 GPU-hours for RL. It also "recovers forgetting after domain fine-tuning" ([thinkingmachines.ai/blog/on-policy-distillation](https://thinkingmachines.ai/blog/on-policy-distillation/)).
   - **Gemma-SEA-LION-v5-E2B** (MIT, updated 2026-11-23) was post-trained from `google/gemma-4-E2B-it` with "Reinforcement Learning and On-Policy Distillation simultaneously". The teacher was `gemma-4-31B-it`, plus a rubric judge. The architecture, tokenizer and chat template are unchanged ([HF card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)). Its listed languages include `fil` but not Cebuano.
9. **RL with a language-consistency reward works, but it trades away accuracy. The trade-off is worst for small models.**
   - Under GRPO, reasoning collapses back into English in low-resource languages. A language-consistency reward keeps the target language, but "the accuracy gain is noticeably smaller" (Llama-3.2-3B) ([2506.05850](https://arxiv.org/abs/2506.05850)).
   - A strict consistency reward gave LC 95.8 vs 75.12 at 7B with equal accuracy. At 1.5B, it "leads to a drop in answer accuracy" ([2510.07300](https://arxiv.org/abs/2510.07300)).
   - Token-level methods aim at exactly the confusion point:
     - TLPO, which claims it preserves accuracy, though its numbers were not in my passages ([2604.26553](https://arxiv.org/abs/2604.26553)).
     - Crosslingual on-policy self-distillation, with up to +32 Pass@12 points for Swahili on Qwen3-4B ([2605.09548](https://arxiv.org/abs/2605.09548)).
10. **Retrieved context pulls the answer toward English, and tool arguments come out in the wrong language.**
    - In multilingual RAG, Chinese language consistency fell from 92.0% to 68.4% when the retrieved context was English. Drift defaults to English, "often emerges mid-generation", and comes from "decoder-level collapse", not misunderstanding ([2511.09984](https://arxiv.org/abs/2511.09984)).
    - Soft constrained decoding (penalising non-target-language tokens) helps, but the passages had no numbers ([2511.09984](https://arxiv.org/abs/2511.09984)).
    - In tool calling, the main failure is **argument-language mismatch**: values are copied in the user's language, or translated when they shouldn't be ([2601.05366](https://arxiv.org/abs/2601.05366)).
    - SFT and GRPO with argument-aware rewards both fix much of it; the best checkpoint after SFT alone was comparable ([2608.11715](https://arxiv.org/abs/2608.11715)).
    - **Code-labelled distillation** made a 3.35B Tiny Aya (LoRA r=16, 1,937 training episodes) reach 97.7% task success, against 45.9% before training and 67.5% for its 14B teacher. Its authors had to **discard a generation run where "391 of 404 Banglish replies drifted into Hindi"**, the same failure as Cebuano drifting into Tagalog ([2612.09011](https://arxiv.org/abs/2612.09011)).
11. **Model merging is the standard way to keep instruct skills while adding a language. It cannot replace joint training on a 2B LoRA budget.**
    - With less than 10B target-language tokens, merging a continued-pretraining model with an SFT model beats continued pretraining followed by SFT ([2407.03994](https://arxiv.org/abs/2407.03994)).
    - Branch-and-merge beat Llama-3-8B-Instruct by 10.9% in Bulgarian and 1.3% in English ([2407.08699](https://arxiv.org/abs/2407.08699)).
    - SEA-LION ([2504.05747](https://arxiv.org/abs/2504.05747)) and EstLLM ("chat vector" merging, [2603.02041](https://arxiv.org/abs/2603.02041)) used merging to restore instruction following.
    - Aya Expanse found weighted averaging "most consistent". Merges gained up to 3× more at 32B than at 8B, and naive per-language training-then-merging "does not achieve the same benefits" ([2412.04261](https://arxiv.org/abs/2412.04261)).
12. **Start from an instruction-tuned model, mix in bilingual data, and add enough target-language data (not translation alone).**
    - For Basque, "using as backbone an instruction-tuned model outperforms using a base non-instructed model". Bilingual instructions gave consistent gains ([2506.07597](https://arxiv.org/abs/2506.07597)).
    - Kakugo distilled 54 low-resource languages into a 3B model for less than $50 per language, using 10–50M generated tokens per language. Gains were largest where the base was weakest ([2601.14051](https://arxiv.org/abs/2601.14051)).
    - **A caution against fine-tuning at all:** across five languages, "few-shot prompting and translate-test settings tend to heavily outperform the gradient-based adaptation methods". This was on classification-style in-context tasks ([2506.19187](https://arxiv.org/abs/2506.19187)).

---

## 2. Detailed tables

### 2.1 Gemma 4 tokenizer fertility (my measurement)

**Method:**
- Tokenizer: `tokenizer.json` downloaded from [google/gemma-4-E2B-it](https://huggingface.co/google/gemma-4-E2B-it) (vocabulary 262,144).
- Text: the 488 unique FLORES passages in [facebook/belebele](https://huggingface.co/datasets/facebook/belebele), files `data/{lang}.jsonl`. The same passages are used in every language, so the counts are comparable.
- Settings: `add_special_tokens=False`; words counted by whitespace split.
- Hiligaynon is not in Belebele, and FLORES+ is gated (I got 403).

| Language | Words | Tokens | Tokens/word | Chars/token | Tokens vs English |
|---|---|---|---|---|---|
| English | 38,331 | 47,471 | 1.24 | 4.89 | 1.00× |
| Tagalog | 46,725 | 85,800 | 1.84 | 3.40 | 1.81× |
| **Cebuano** | 45,866 | 83,506 | **1.82** | 3.34 | 1.76× |
| Waray | 47,957 | 84,468 | 1.76 | 3.43 | 1.78× |
| Ilocano | 45,365 | 87,796 | 1.94 | 3.19 | 1.85× |

**Reading:** Philippine languages cost about 1.8× English in tokens. That affects latency and context use, but Cebuano is not disadvantaged relative to Tagalog. A vocabulary change would also break the LiteRT-LM conversion path, since the embeddings and per-layer embeddings are tied to the vocabulary, and new rows need continued pretraining. Not recommended.

### 2.2 Language-confusion mitigations

| Method | Kind | Evidence | Fits Kuya J? |
|---|---|---|---|
| Lower temperature, top-p, greedy or beam decoding | Decoding | Confusion happens at high-entropy steps. Beam search gave mono LPR 99.0 and cross LPR 74.1 ([2406.20052](https://arxiv.org/abs/2406.20052)). | Yes, at no cost. Check the sampling config in `LiteRtLmEngine`. |
| One- or few-shot exemplar in the target language | Prompting | Base model cross LPR 1.1→90.7 with 1 shot, but **for an instruct model mono LPR fell 98.6→68.3** ([2406.20052](https://arxiv.org/abs/2406.20052)) | Risky. A/B test before using. |
| Put the language instruction on its own, not inside the task | Prompting | Integrated instructions: 69% LPR vs ~85% isolated ([2406.20052](https://arxiv.org/abs/2406.20052)) | Yes. Use a separate "Tubaga sa Binisaya." line. |
| Multilingual SFT (≥10% non-English) | Training | Mono LPR 77.8→98.3 ([2406.20052](https://arxiv.org/abs/2406.20052)) | Already done. Cebuano share is too small (111 of 1,187 rows). |
| ORPO/DPO: monolingual chosen, code-mixed rejected | Training | SmolLM2-1.7B LPR>0.9 71.2%→99.9% at T=1.2 ([2505.19116](https://arxiv.org/abs/2505.19116)). ORPO lowered INCLUDE accuracy on Qwen3-8B, 61.4→57.3 ([2510.17555](https://arxiv.org/abs/2510.17555)). | **Yes, the main lever.** Monitor accuracy. |
| Token-level policy optimisation at the confusion point | Training | TLPO claims consistency gains without accuracy loss; numbers unverified ([2604.26553](https://arxiv.org/abs/2604.26553)) | Later. |
| GRPO with language-consistency reward | Training | Works, but costs accuracy at small scale ([2506.05850](https://arxiv.org/abs/2506.05850), [2510.07300](https://arxiv.org/abs/2510.07300)) | Only as part of a combined reward. |
| Tune only late layers | Training | LC <20%→98+% with 3–5% of parameters ([2601.20009](https://arxiv.org/abs/2601.20009)) | Cheap ablation: LoRA on the last third of layers only. |
| Steering vectors (ReCoVeR) | Inference | +28pp over LSI on CrossSum; QA +9pp for Gemma ([2509.14814](https://arxiv.org/abs/2509.14814)) | Not possible in LiteRT-LM without a runtime hook (unverified). |
| Language Confusion Gate | Inference | Script-level only ([2510.17555](https://arxiv.org/abs/2510.17555)) | **No.** Cebuano and Tagalog share a script. |
| Soft constrained decoding (penalise off-target tokens) | Inference | Training-free, improves alignment; no numbers in passages ([2511.09984](https://arxiv.org/abs/2511.09984)) | Possible if LiteRT-LM exposes a logit bias (unverified). A list of Tagalog function-word tokens could be penalised when the user writes Cebuano. |

### 2.3 How SEA and multilingual model builders got their capability

| Model | Base | Continued pretraining | Post-training | Merging | Philippine coverage | Source |
|---|---|---|---|---|---|---|
| SEA-LION v3 (8B/9B) | Llama-3.1-8B-Instruct, Gemma-2-9B | 200B tokens: 55% SEA, 25% English, 20% code; WSD schedule, LR 1e-5 | Two-stage SFT (9.5M mostly English, then 7.3M SEA-Instruct) and SimPO | DARE-TIES, then Consensus TA with the original Instruct "to mitigate forgetting" | Filipino | [2504.05747](https://arxiv.org/abs/2504.05747) |
| SEA-LION v4.8 (30B-A3B, 120B) | Nemotron-3 | 150B / 33.5B "high-quality" tokens; tokenizer unchanged | SFT plus online on-policy distillation | Not in passages | Filipino gains via "cross-lingual transfer… rather than direct Filipino-specific continued pre-training" | [2609.18310](https://arxiv.org/abs/2609.18310) |
| **Gemma-SEA-LION-v5-E2B** | **gemma-4-E2B-it** | None stated | RL and on-policy distillation at once; teacher gemma-4-31B-it, rubric LLM judge, prompts from SEA-Instruct-2602 | None stated | `fil` (no Cebuano) | [HF card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B) |
| Sailor2 (1B/8B/20B) | Qwen2.5 0.5B/7B/14B, depth-expanded | 400B SEA tokens. Stage 1: 450B (Tagalog 10B). Stage 2 annealing: 60B with 20% replay, Cebuano 0.30B, Ilocano 0.05B, Waray 0.02B. Mixture chosen by RegMix; code excluded. | SEA-UltraChat 4.8M; off-policy then on-policy preference tuning | Not in passages | tl, ceb, ilo, war | [2502.12982](https://arxiv.org/abs/2502.12982) |
| SeaLLMs 3 | Qwen2 | No conventional continued pretraining. Trains language-specific neurons (~0.1% of parameters) per language, then merges. | SFT mix: en 33%, tl 1%; native-written seeds; refusal training on its knowledge boundary | Of per-language neuron-trained models | Tagalog 1% | [2407.19672](https://arxiv.org/abs/2407.19672) |
| Aya Expanse (8B/32B) | Command | n/a | Multilingual arbitrage (route to best teacher by reward model), then offline and online DPO (3 iterations) | Weighted averaging at every stage | 23 languages | [2412.04261](https://arxiv.org/abs/2412.04261) |
| Tiny Aya (3.35B) | From scratch: 6T tokens, 262k vocabulary | n/a | SFT on fused multi-teacher data (Gemma3-27B, Command A, DeepSeek-V3), 3 epochs | SimMerge of regional and global SFT models; "merging improves safety" | 66 languages incl. Tagalog; **not Cebuano** ([HF](https://huggingface.co/api/models/CohereLabs/tiny-aya-global)); licence CC-BY-NC-4.0 | [2603.11510](https://arxiv.org/abs/2603.11510) |
| Gemma 3 / 4 | n/a | 262k SentencePiece vocabulary, "more balanced for non-English"; logit distillation in pretraining (256 sampled logits per token); Gemma 4 says "140+ languages" | Distillation from a large IT teacher, then RL | n/a | Not itemised | [2503.19786](https://arxiv.org/abs/2503.19786), [2607.02770](https://arxiv.org/abs/2607.02770), [card](https://huggingface.co/google/gemma-4-E2B-it) |
| OpenSeal (1B/7B) | OLMo 2 | **Parallel data only**: 34.7B tokens, under US$12k; Tagalog 63.6M pairs | n/a | n/a | Tagalog | [2602.02266](https://arxiv.org/abs/2602.02266) |

### 2.4 Synthetic data and distillation methods

| Method | What it is | Key number | Source |
|---|---|---|---|
| Kakugo | Teacher (GPT-OSS-120B) generates and translates data; student is a 3B Granite | 10–50M tokens per language, under $50 per language; +9.9% Belebele averaged over 54 languages | [2601.14051](https://arxiv.org/abs/2601.14051) |
| Polyglot Teachers | Screens teachers by data diversity, length and fluency | These predict student quality (R²=0.664). Tagalog recipe: Gemma-3-27B teacher → Gemma-3-4B student, Translate+Respond, 10k examples | [2604.11290](https://arxiv.org/abs/2604.11290) |
| DataSmith | Teacher researches with tools, then writes multi-turn chats in the target language | Includes Cebuano; low-to-mid-resource +5.5pp over base | [2612.04691](https://arxiv.org/abs/2612.04691) |
| UPDESH | Instruction back-translation grounded in native Wikipedia | 9.5M rows, 13 Indic languages | [2509.21294](https://arxiv.org/abs/2509.21294) |
| X-Instruction | English instruction, low-resource-language response | Models understand the language before they can write it: sw→en 5.50 vs sw→sw 2.04 | [2405.19744](https://arxiv.org/abs/2405.19744) |
| Self-Translate-Train | Model translates its own training data | Beats zero-shot transfer | [2407.00454](https://arxiv.org/abs/2407.00454) |
| Code-labelled distillation (Desi Agent) | Code fixes the tool calls and language; teacher only writes the text | 3.35B with LoRA r=16: 97.7% task success vs teacher 67.5% | [2612.09011](https://arxiv.org/abs/2612.09011) |
| On-policy distillation | Student samples, teacher scores each token (reverse KL) | About 10× cheaper than RL for the same gain | [thinkingmachines.ai](https://thinkingmachines.ai/blog/on-policy-distillation/) |

---

## 3. What this means for Kuya J: a recipe (2B on-device, LoRA budget, Cebuano and Tagalog)

The steps are ordered by expected value per cost. Each lists its evidence, the expected effect (by analogy) and its risk.

**Step 0. Measure language fidelity separately (do this first).**
- Build a Cebuano / Tagalog / English classifier for answers. Base it on function-word lexicons, as a stand-in for real language ID:
  - Cebuano markers: *unsa, asa, kini, kana, mao, dili, wala, adunay, naa, ug, nga, siya, ilang*.
  - Tagalog markers: *ano, saan, ito, iyan, hindi, mayroon, may, ng, ang mga, siya ay, nila*.
- Optionally pair it with a fastText model trained on Cebuano and Tagalog text.
- Report LPR and WPR (line- and word-level pass rate) per language, as in [2406.20052](https://arxiv.org/abs/2406.20052).
- Why: off-the-shelf language ID is weak on close relatives ([2602.13139](https://arxiv.org/abs/2602.13139)), and script-level tools cannot see this error ([2510.17555](https://arxiv.org/abs/2510.17555)).
- Gate releases on per-language fidelity × groundedness, the way SEA-IFEval normalises by correct language ([SEA-LION v5 card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)).

**Step 1. Free fixes at decoding and in the prompt.**
- Use lower temperature or greedy decoding for answers ([2406.20052](https://arxiv.org/abs/2406.20052)).
- Put the target-language instruction on its own, near the end of the prompt, rather than inside the task text ([2406.20052](https://arxiv.org/abs/2406.20052)).
- Don't add few-shot exemplars without an A/B test: they hurt monolingual LPR on an instruct model, 98.6→68.3 ([2406.20052](https://arxiv.org/abs/2406.20052)).
- If LiteRT-LM supports a logit bias, apply a soft penalty to Tagalog-only function-word tokens when the detected user language is Cebuano. This follows soft constrained decoding ([2511.09984](https://arxiv.org/abs/2511.09984)); whether LiteRT supports it is unverified.

**Step 2. Keep the base tokenizer. Skip continued pretraining. Consider Gemma-SEA-LION-v5-E2B as an alternative base.**
- Tokenizer: Cebuano fertility already equals Tagalog's (§2.1).
- Continued pretraining needs full fine-tuning and English replay to work ([2405.09673](https://arxiv.org/abs/2405.09673), [2506.00288](https://arxiv.org/abs/2506.00288)). Usable Cebuano text is about 0.5B raw tokens ([2502.12982](https://arxiv.org/abs/2502.12982)).
- **A/B the base model:** `google/gemma-4-E2B-it` vs `aisingapore/Gemma-SEA-LION-v5-E2B`. The two share architecture, tokenizer and chat template ([card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)), so `train_lora.py`, `merge_lora.py` and the LiteRT conversion should carry over. That is unverified, especially the restore of 60 shared KV tensors.
- Risks of the SEA-LION base:
  - Thinking is on by default.
  - The card says "not been aligned for safety".
  - It does not list Cebuano, so it may pull answers further toward Filipino.
- Pick the base on Step 0's metric, not on SEA-HELM.

**Step 3. Rebuild the SFT data: balance the languages, ground it, filter it by language.**
- Raise Cebuano from 111 rows to at least as many as Tagalog. Kakugo used 10–50M tokens per language at 3B ([2601.14051](https://arxiv.org/abs/2601.14051)); a few thousand grounded rows per language is a realistic first step.
- **Teacher:**
  - Screen candidates (GLM, gemma-4-31B-it, others) on about 50 Cebuano samples rated by a native speaker before generating at scale ([2604.11290](https://arxiv.org/abs/2604.11290)).
  - Prefer the same family: Gemma teachers did best for Gemma students, and SEA-LION v5 used gemma-4-31B-it for this exact student ([2604.11290](https://arxiv.org/abs/2604.11290), [card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)).
  - Drop languages whose output the teacher can't produce reliably, as Kakugo and Kuya J's own dataset already did for Pangasinan and Tausug ([2601.14051](https://arxiv.org/abs/2601.14051)).
- **Ground the data:**
  - Generate from the app's own records. Fix the tool call, keywords and language in code, and let the teacher write only the user turn and the reply (code-labelled distillation, [2612.09011](https://arxiv.org/abs/2612.09011)).
  - Optionally let the teacher look up a Cebuano word list or dictionary while writing, as in DataSmith ([2612.04691](https://arxiv.org/abs/2612.04691)).
- **Filter** every row with the Step 0 detector. **Reject whole runs that drift:** the Desi Agent team discarded a run in which 391 of 404 replies drifted into the neighbouring language ([2612.09011](https://arxiv.org/abs/2612.09011)).
- **Add rows that teach the hard cases:**
  - English or Tagalog records answered in Cebuano, since context language drives drift ([2511.09984](https://arxiv.org/abs/2511.09984)).
  - Search keywords kept in the index's language (English or Tagalog) while the reply is in Cebuano, since argument language is the main tool failure ([2601.05366](https://arxiv.org/abs/2601.05366), [2608.11715](https://arxiv.org/abs/2608.11715)).
  - Multi-turn rows where the user stays in, or switches, language. Non-English multi-turn performance degrades across turns ([2410.15553](https://arxiv.org/abs/2410.15553)).
  - Some bilingual rows ([2506.07597](https://arxiv.org/abs/2506.07597)).
  - About 10–20% English, to protect general skills ([2406.20052](https://arxiv.org/abs/2406.20052), [2506.00288](https://arxiv.org/abs/2506.00288)).
- Expected effect: the largest single gain on fidelity and groundedness. Risk: errors in the teacher's Cebuano (the Ilocano "nagpanggep" problem). Native-speaker spot checks are the only reliable guard.

**Step 4. LoRA configuration.**
- Apply LoRA to **all linear layers, including MLP** ([thinkingmachines.ai/blog/lora](https://thinkingmachines.ai/blog/lora/)). Language sits in the top and bottom layers ([2402.16438](https://arxiv.org/abs/2402.16438), [2601.20009](https://arxiv.org/abs/2601.20009)).
- Rank 16–64 is enough for this data size ([2405.09673](https://arxiv.org/abs/2405.09673)). Higher ranks forget less in continual settings, because low ranks add more "intruder dimensions" ([2410.21228](https://arxiv.org/abs/2410.21228)).
- The current learning rate of 1e-4 with α=2r is a reasonable default. Sweep it, because LoRA is very sensitive to the learning rate ([2405.09673](https://arxiv.org/abs/2405.09673)).
- Don't train the LM head or embeddings. If they must be trained, raise Adam ε on the output projection: forgetting concentrates in output embeddings of tokens absent from the new data, and this removes 39–68% of it ([2610.09835](https://arxiv.org/abs/2610.09835)).
- Cheap ablation: LoRA on the last third of layers only, to test the "late layers control output language" result on Gemma ([2601.20009](https://arxiv.org/abs/2601.20009)).

**Step 5. Preference tuning against language mixing and wrong refusals (LoRA, ORPO or DPO).**
- Build pairs over the same record and question:
  - **Chosen:** a grounded answer in pure Cebuano.
  - **Rejected, three kinds:**
    - (a) The same content with Tagalog or English mixed in. Take it from the model's own confused samples (on-policy), or make it by partly translating the chosen answer.
    - (b) A refusal even though the record is present.
    - (c) An answer containing a fact that is not in the record.
- Evidence:
  - 1.7B results: [2505.19116](https://arxiv.org/abs/2505.19116).
  - Multilingual preference tuning gives the best monolingual LPR, 98.9 ([2406.20052](https://arxiv.org/abs/2406.20052)).
  - Teaching a model where its knowledge ends ([2407.19672](https://arxiv.org/abs/2407.19672), [2410.09699](https://arxiv.org/abs/2410.09699)).
- Expected effect, by analogy: language confusion close to zero at moderate temperature.
- Risk: lower QA accuracy, as ORPO showed on Qwen3-8B ([2510.17555](https://arxiv.org/abs/2510.17555)). Keep a held-out grounded-QA set.

**Step 6 (optional, highest ceiling). On-policy distillation or RL.**
- The student samples answers to real Kuya J prompts. The teacher (gemma-4-31B-it or the best teacher from Step 3) scores each token, while a rule reward checks language, tool-call arguments and that the source is cited.
- Evidence: SEA-LION v5-E2B was built this way ([card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)). On-policy distillation is about 10× cheaper than RL and recovers forgetting ([thinkingmachines.ai](https://thinkingmachines.ai/blog/on-policy-distillation/)). Online methods beat offline DPO ([2407.02552](https://arxiv.org/abs/2407.02552)). LoRA is fine for RL ([thinkingmachines.ai/blog/lora](https://thinkingmachines.ai/blog/lora/)).
- Risks:
  - Accuracy trade-off from a strict language reward at small scale ([2510.07300](https://arxiv.org/abs/2510.07300), [2506.05850](https://arxiv.org/abs/2506.05850)).
  - Reward hacking: the Desi Agent team found "two holes" in their own reward ([2612.09011](https://arxiv.org/abs/2612.09011)).
  - Cross-tokenizer distillation is harder if the teacher is not a Gemma model.

**Step 7. Merge back toward the base, and recheck safety.**
- Interpolate the fine-tuned weights with the original instruct weights, e.g. λ ∈ {0.5, 0.7, 0.9}, and pick λ on Step 0's metric plus the general-skill evals ([2412.04261](https://arxiv.org/abs/2412.04261), [2407.08699](https://arxiv.org/abs/2407.08699), [2504.05747](https://arxiv.org/abs/2504.05747)). Training per-language LoRAs and merging them is not recommended ([2412.04261](https://arxiv.org/abs/2412.04261)).
- Re-run safety evals in Tagalog and Cebuano after every fine-tune. Benign LoRA fine-tuning of Gemma-3-1B/4B shifted safety unpredictably by language, up to a fourfold rise in adversarial compliance, and Tagalog was one of the languages studied ([2606.28843](https://arxiv.org/abs/2606.28843)).

**Not recommended for Kuya J now:**
- Vocabulary extension (§2.1).
- Continued pretraining with LoRA ([2405.09673](https://arxiv.org/abs/2405.09673)).
- Layer-swapping or language-expert merges: they need full fine-tuning of separate experts ([2505.18356](https://arxiv.org/abs/2505.18356)).
- Translate-test through English at runtime. It needs an on-device machine-translation model, and its main reported wins are on NLP-task benchmarks ([2403.10258](https://arxiv.org/abs/2403.10258), [2506.19187](https://arxiv.org/abs/2506.19187)). It might still help retrieval: translating the Cebuano query into search keywords is effectively what the tool call already does.

---

## 4. Contrarian views and limits

- **Fine-tuning can lose to prompting.** In-context prompting and translate-test "heavily outperform" continued pretraining, vocabulary re-initialisation and instruction tuning on translated data, for five low-resource languages; the trained models lost in-context ability ([2506.19187](https://arxiv.org/abs/2506.19187)). These were classification and short-output tasks, not grounded chat.
- **LoRA on low-resource languages can lower benchmark scores while humans prefer the output.** Gemma plus Marathi LoRA "show[ed] a performance decline" on automatic metrics, while human raters preferred the fine-tuned models ([2411.18571](https://arxiv.org/abs/2411.18571)). Evaluate with native speakers, not just automatic metrics.
- **The curse of multilinguality.** At small sizes, adding related-language data helps low-resource languages, equivalent to 33% more target data in "small" models. It hurts higher-resource ones, and gains plateau ([2311.09205](https://arxiv.org/abs/2311.09205); models ≤45M, so it may not transfer to 2B). Beyond about 14 languages in instruction tuning, the curse "reasserts itself" ([2410.07809](https://arxiv.org/abs/2410.07809)). Kuya J's six or more languages are fine, but every row spent on Kapampangan comes out of a small 2B budget.
- **Tagalog→Cebuano transfer is not free.** The languages differ in voice (Tagalog has a four-way system, Cebuano two), case marking ("often dropped" in Cebuano) and borrowing ([2509.02160](https://arxiv.org/abs/2509.02160)). No paper found measures Tagalog→Cebuano LLM transfer, so that is unverified. The bigger related language is also the one Cebuano answers drift into. Evidence on whether a dominant variety "pulls" dialects internally is mixed: no MSA dominance was found for Arabic dialects ([2610.11510](https://arxiv.org/abs/2610.11510)).
- **RL language rewards cost accuracy** ([2506.05850](https://arxiv.org/abs/2506.05850), [2510.07300](https://arxiv.org/abs/2510.07300)). In one paper, the best SFT checkpoint was comparable to GRPO for multilingual tool use ([2608.11715](https://arxiv.org/abs/2608.11715)).
- **Merging gains shrink at small scale.** Gains were up to 3× larger at 32B than at 8B ([2412.04261](https://arxiv.org/abs/2412.04261)). Merging stops helping once the continued-pretraining model has seen more data ([2407.03994](https://arxiv.org/abs/2407.03994)).
- **Teacher evaluation is thin.** The Tagalog teacher ratings come from one annotator who is an author ([2604.11290](https://arxiv.org/abs/2604.11290)). Teacher-generated Cebuano is untested by any paper here.
- **Gaps in my evidence:**
  - Several key numbers were not in the passages I retrieved: TLPO results, soft constrained decoding gains, Cebuano scores in DataSmith and FilBench.
  - The SEA-LION v5-E2B card shows its results only as a leaderboard image, with no numbers in the text, so its Filipino gains over gemma-4-E2B-it are **unverified**.
  - The SEA-Instruct-2602 dataset is gated (licence odc-by; languages include `tl` but not `ceb`, [HF API](https://huggingface.co/api/datasets/aisingapore/SEA-Instruct-2602)).
  - The 2026-dated arXiv IDs come from the Firecrawl index. I did not open each arXiv abstract page separately.

---

## 5. Sources

**Language confusion**
- https://arxiv.org/abs/2406.20052 — Marchisio et al.: the Language Confusion Benchmark; causes; decoding, few-shot, SFT and preference-tuning numbers.
- https://arxiv.org/abs/2505.19116 — ORPO against code-mixing; SmolLM2-1.7B and OLMo2-7B results.
- https://arxiv.org/abs/2510.17555 — Language Confusion Gate (Qwen); script-level only; ORPO accuracy cost.
- https://arxiv.org/abs/2604.26553 — TLPO token-level policy optimisation (method only; numbers not retrieved).
- https://arxiv.org/abs/2610.25026 — Single attention heads cause confusion in Gemma-3, Qwen and Llama small models.
- https://arxiv.org/abs/2509.14814 — ReCoVeR language steering vectors.
- https://arxiv.org/abs/2601.20009 — LinguaMap: late layers control output language; selective SFT.
- https://arxiv.org/abs/2402.16438 — Language-specific neurons in the bottom and top layers.

**Multilingual RAG and tool use**
- https://arxiv.org/abs/2511.09984 — Language drift in multilingual RAG; soft constrained decoding.
- https://arxiv.org/abs/2509.13930 — Linguistic nepotism: RAG models prefer English sources.
- https://arxiv.org/abs/2601.05366 — Multilingual tool calling: argument-language mismatch.
- https://arxiv.org/abs/2608.11715 — SFT vs GRPO vs PPO for multilingual tool arguments.
- https://arxiv.org/abs/2612.09011 — Desi Agent: code-labelled distillation into 3B Tiny Aya with LoRA; drift into a neighbouring language.
- https://arxiv.org/abs/2410.15553 — Multi-IF: multi-turn multilingual degradation.

**Continued pretraining, vocabulary and LoRA**
- https://arxiv.org/abs/2506.00288 — Continued pretraining needs English (20%); LoRA r512 barely helps.
- https://arxiv.org/abs/2403.08763 — Replay fractions and learning-rate re-warming for continued pretraining.
- https://arxiv.org/abs/2603.02041 — EstLLM data mixture; chat-vector merging.
- https://arxiv.org/abs/2407.05841 — Vocabulary expansion initialisation comparison.
- https://arxiv.org/abs/2406.11477 — Vocabulary expansion with 0.01GB of text; small speedups for Latin-script languages.
- https://arxiv.org/abs/2408.04303 — Trans-tokenisation.
- https://arxiv.org/abs/2405.09673 — LoRA learns less and forgets less.
- https://arxiv.org/abs/2410.21228 — LoRA intruder dimensions and forgetting.
- https://arxiv.org/abs/2610.09835 — Forgetting in output embeddings; Adam-ε fix.
- https://arxiv.org/abs/2411.18571 — Gemma plus Marathi LoRA: metrics fall, humans prefer.
- https://thinkingmachines.ai/blog/lora/ — LoRA Without Regret: all layers, 10× learning rate, RL at low rank.

**Data, distillation and preference training**
- https://thinkingmachines.ai/blog/on-policy-distillation/ — On-policy distillation: cost and forgetting recovery.
- https://arxiv.org/abs/2601.14051 — Kakugo: distilling 54 low-resource languages into a 3B model.
- https://arxiv.org/abs/2604.11290 — Polyglot Teachers: teacher selection; Tagalog case study.
- https://arxiv.org/abs/2612.04691 — DataSmith: tool-augmented generation; includes Cebuano.
- https://arxiv.org/abs/2509.21294 — UPDESH: grounded synthetic data.
- https://arxiv.org/abs/2405.19744 — X-Instruction: models understand a language before they generate it.
- https://arxiv.org/abs/2407.00454 — Self-Translate-Train.
- https://arxiv.org/abs/2403.10258 — Is translation all you need?
- https://arxiv.org/abs/2506.19187 — Prompting and translate-test beat fine-tuning for in-context tasks.
- https://arxiv.org/abs/2506.07597 — Basque: instruct backbone, bilingual instructions.
- https://arxiv.org/abs/2407.02552 — Multilingual RLOO vs DPO.
- https://arxiv.org/abs/2506.05850 — Cross-lingual collapse under GRPO; language-consistency reward trade-off.
- https://arxiv.org/abs/2510.07300 — M-Thinker: strict vs soft language-consistency reward.
- https://arxiv.org/abs/2605.09548 — Crosslingual on-policy self-distillation.
- https://arxiv.org/abs/2609.10445 — Data mixing for in-language reasoning (Tiny Aya thinker).
- https://arxiv.org/abs/2410.09699 — Training small models to say "I don't know" in RAG.

**Merging**
- https://arxiv.org/abs/2407.03994 — Merging vs continued pretraining then SFT for low-resource languages.
- https://arxiv.org/abs/2407.08699 — Branch-and-merge against forgetting.
- https://arxiv.org/abs/2505.18356 — Layer swapping; where language sits.
- https://arxiv.org/abs/2603.28263 — Merge and Conquer: add target-language weights.

**Multilinguality limits**
- https://arxiv.org/abs/2311.09205 — When multilinguality is a curse.
- https://arxiv.org/abs/2410.07809 — No optimal language set; the curse beyond about 14 languages.
- https://arxiv.org/abs/2512.10772 — Upscaling for language adaptation.

**Model and technical reports**
- https://arxiv.org/abs/2504.05747 — SEA-LION v3 technical report.
- https://arxiv.org/abs/2609.18310 — SEA-LION v4.8 technical report.
- https://arxiv.org/abs/2502.12982 — Sailor2 (Cebuano, Ilocano and Waray token counts).
- https://arxiv.org/abs/2407.19672 — SeaLLMs 3 (language-specific neuron training).
- https://arxiv.org/abs/2412.04261 — Aya Expanse.
- https://arxiv.org/abs/2603.11510 — Tiny Aya.
- https://arxiv.org/abs/2503.19786 — Gemma 3 technical report.
- https://arxiv.org/abs/2607.02770 — Gemma 4 technical report.
- https://arxiv.org/abs/2602.02266 — OpenSeal (parallel-data continued pretraining).

**Philippine languages, language ID and safety**
- https://arxiv.org/abs/2508.03523 — FilBench.
- https://arxiv.org/abs/2509.02160 — Tagalog vs Cebuano typology.
- https://arxiv.org/abs/2610.11510 — MSA vs Arabic dialect dominance.
- https://arxiv.org/abs/2602.13139 — OpenLID-v3: language ID for closely related languages.
- https://arxiv.org/abs/2606.28843 — Benign multilingual fine-tuning shifts safety (includes Tagalog, Gemma-3).

**Model and dataset cards**
- https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B — Model card: built from gemma-4-E2B-it with RL and on-policy distillation; MIT.
- https://huggingface.co/google/gemma-4-E2B-it — Model card: Apache-2.0; "35+ languages, pre-trained on 140+".
- https://huggingface.co/api/models/CohereLabs/tiny-aya-global — 67 languages, Tagalog included, Cebuano not; CC-BY-NC-4.0.
- https://huggingface.co/api/datasets/aisingapore/SEA-Instruct-2602 — Gated; odc-by; no Cebuano.
- https://huggingface.co/datasets/facebook/belebele — Text used for the tokenizer measurement.
