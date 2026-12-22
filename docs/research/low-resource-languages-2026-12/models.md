# Models for Tagalog/Filipino and Cebuano/Bisaya (and Ilocano/Hiligaynon/Waray), December 2026

Researched 8 Dec 2026 by subagent `rs-models`. Every number below comes from a page I fetched in this session (URLs inline and in Sources). Where I could not find evidence I say **not found** or **unverified**.

**The main gap:** no public leaderboard as of Dec 2026 scores *generation in Cebuano* for current models. SEA-HELM covers Filipino only. FilBench covers Cebuano, but only for understanding tasks plus CEB→EN translation, and its published numbers are from 2025 models. Any ranking of current models on Cebuano is therefore an inference from training-language lists and indirect evidence. A small Cebuano evaluation of our own is needed.

---

## Key findings

1. **SEA-LION v5 shipped on 18 Nov 2026 and includes an E2B model with the same architecture as Kuya J's current base.** `aisingapore/Gemma-SEA-LION-v5-E2B` is post-trained from `google/gemma-4-E2B-it` with "architecture, tokenizer, vision and audio encoders, sampling defaults and chat template … inherited from Gemma unchanged, except that thinking is enabled by default". It is MIT-licensed, has native function calling (vLLM `--tool-call-parser gemma4`), and a Q4_K_M GGUF of 3.43 GB. [HF card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B), [GGUF card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B-GGUF), [announcement](https://sea-lion.ai/blog/announcing-sea-lion-v5-our-largest-model-frontier-level-performance-and-open/).
2. **On SEA-HELM Filipino, the SEA-LION v5 E2B scores +7.2 points over stock Gemma 4 E2B.** Filipino (TL) overall: Gemma-SEA-LION-v5-E2B **66.14 [64.6–67.6]** vs gemma-4-E2B-it **58.98 [57.4–60.6]**; the older SEA-LION v4.5 E2B scores 59.07 [57.5–60.6]. The largest gains are Cultural (53.13 vs 39.89), Knowledge (59.47 vs 51.57), Instruction-following (86.88 vs 78.84) and Safety (56.58 vs 43.68). SEA-IFEval counts a correct answer in the wrong language as a failure, so the instruction-following gain partly measures staying in Filipino. The 95% intervals do not overlap. [leaderboard, TL page, data updated 24 Nov 2026](https://leaderboard.sea-lion.ai/detailed/TL)
3. **The best ≤4B-effective model on Filipino is Nemotron-SEA-LION-v5-E4B: 73.53 [72.1–74.9].** That is close to Qwen-SEA-LION-v5-27B (73.82 [72.5–75.1]) and well above its bases, Nemotron 3.5 Bolt E4B (65.69 [64.2–67.1]) and gemma-4-E4B-it (65.22 [63.8–66.7]). But it has 8B total parameters (4B effective), and its Q4_K_M GGUF is **5.34 GB**, over the ~4 GB budget. [card](https://huggingface.co/aisingapore/Nemotron-SEA-LION-v5-E4B), [GGUF card](https://huggingface.co/aisingapore/Nemotron-SEA-LION-v5-E4B-GGUF), [leaderboard](https://leaderboard.sea-lion.ai/detailed/TL).
4. **No SEA-LION model names Cebuano.** Every v5 card lists "Burmese, Chinese, English, Indonesian, Filipino, Malay, Tamil, Thai, and Vietnamese". The v4.5 E2B card describes post-training as covering "Burmese, Indonesian, Filipino (Tagalog), Malay, Tamil, Thai, and Vietnamese". Any Cebuano gain from SEA-LION would be indirect transfer from Tagalog, and that is exactly how Cebuano→Tagalog drift arises. [v5 E2B card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B), [v4.5 E2B card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v4.5-E2B-IT).
5. **Three model families name Cebuano and other Philippine languages:**
   - **Qwen3.5** (201 languages): an extraction from the Qwen3.5 blog lists Tagalog, Cebuano, Iloko and Waray. The extraction was LLM-assisted, so confidence is medium; Qwen3's table likewise lists Tagalog, Cebuano, Pangasinan, Iloko and Waray. [Qwen3.5 blog](https://qwen.ai/blog?id=qwen3.5), [Qwen3 blog](https://qwenlm.github.io/blog/qwen3/), [Alibaba PR: 201 languages](https://www.alibabagroup.com/document-1960233590314762240).
   - **Sailor2** names Cebuano, Ilocano and Waray, but its Philippine-language pretraining data is small: Tagalog 17.5 GB, Cebuano 2.1 GB, Waray 0.8 GB, Ilocano 0.2 GB. [Sailor2 blog](https://sea-sailor.github.io/blog/sailor2/).
   - **NLLB-200 and MADLAD-400** (translation models): NLLB's HF tags include ceb, ilo, war and tl; MADLAD's include fil, ceb, ilo, hil and war. [NLLB API](https://huggingface.co/api/models/facebook/nllb-200-distilled-600M), [MADLAD API](https://huggingface.co/api/models/google/madlad400-3b-mt).
   - **Gemma 4** claims "multilingual support in over 140 languages" but I could not confirm Cebuano by name (**unverified**). [Gemma 4 E2B card](https://huggingface.co/google/gemma-4-E2B-it).
6. **Tiny Aya is not a good fit despite being marketed for this.** It has 3.35B parameters and 70 languages, with Tagalog listed under Asia-Pacific, but **Cebuano is not in its list**. Its license is **CC-BY-NC-4.0**. On SEA-HELM TL it scores only 23.84 [22.6–25.1] (Global) and 24.21 [22.9–25.5] (Water). Such low scores probably reflect answer-format failures as much as language ability. [paper](https://arxiv.org/html/2603.11510v1), [HF API](https://huggingface.co/api/models/CohereLabs/tiny-aya-global), [Cohere docs](https://docs.cohere.com/docs/tiny-aya), [leaderboard](https://leaderboard.sea-lion.ai/detailed/TL).
7. **The current teacher is not the bottleneck for Tagalog, and the best Tagalog teachers are open-weight.** On SEA-HELM TL:
   - Open: Gemma 4 31B 78.91 [77.6–80.2] (Apache-2.0), Qwen3.5-397B 78.24 [77.0–79.5] (Apache-2.0), Qwen-SEA-LION-v5-397B 78.43 [77.1–79.7], DeepSeek V4 Pro 77.74 [76.5–79.0] (MIT).
   - **GLM 5.3 Flash, the current teacher:** 77.36 [76.0–78.7] (MIT).
   - Closed: GPT 6 Astra 81.32 [80.1–82.5], Gemini 3.1 Pro Preview 80.37 [79.1–81.5], Gemini 3.8 Flash 80.24 [79.0–81.5], Claude Opus 4.8 78.27 [76.9–79.5].

   The open and closed leaders are only 2–3 points apart. [leaderboard (closed models via `?showClosedSourceModels=true`)](https://leaderboard.sea-lion.ai/detailed/TL?showClosedSourceModels=true&showNonReasoningModels=true).
8. **The only current multi-model evidence touching Cebuano and Ilocano is DeepSEA (EMNLP 2026), and it reports them only inside a "low-resource" aggregate.** On WMT24++ MetricX-24 (lower is better), Gemini-3.7-Flash and GPT-5.6-Luna score 3.5 on low-resource vs 2.4 on high-resource. Gemma-3-27B (6.1) and SEA-LION-v4-27B (6.0) about double their high-resource error, and Qwen2.5-7B collapses (17.6). Frontier closed models hold up on low-resource languages; mid-size open models degrade. [DeepSEA arXiv](https://arxiv.org/html/2610.26155v1), [ACL Anthology](https://aclanthology.org/2026.emnlp-main.1.pdf).
9. **For Waray, a dedicated 600M translation model beat a 27B regional LLM when translating *into* Waray.** EN→Waray chrF++: NLLB-200-600M 52.55 vs Gemma-SEA-LION-v4-27B 48.04. The 27B model wins the other direction, Waray→EN, 64.88 vs 48.40. Generation into a low-resource Philippine language is the weak direction for LLMs, which is exactly what Kuya J needs. [CyS paper](https://www.cys.cic.ipn.mx/index.php/CyS/article/viewFile/6497/4347).
10. **FilBench (EMNLP 2025) is the only benchmark with Cebuano tasks, and its published results predate current models.** Its Cebuano tasks are: Cebuano Readability, Belebele ceb, SIB-200 ceb, CebuaNER, Universal NER ceb, and **CEB→ENG** translation (no ENG→CEB). In 2025 the best model, GPT-4o, scored 72.23%, and the best SEA model, SEA-LION v3 70B, 61.07%. Generation was the weakest category, with "translations in an incorrect target language" a named failure mode. The live leaderboard's results dataset (`filbench/filbench-results`) is private, so I could not read 2026 scores. [paper](https://aclanthology.org/2025.emnlp-main.127.pdf), [space API](https://huggingface.co/api/spaces/filbench/filbench-leaderboard).
11. **Closed APIs restrict training competing models, while the strong open-weight teachers do not.**
    - **Google (Gemini API):** "may not use the Services to develop models that compete with the Services". [Gemini terms](https://ai.google.dev/gemini-api/terms)
    - **OpenAI:** may not "Use Output to develop models that compete with OpenAI". [OpenAI terms](https://openai.com/policies/row-terms-of-use/)
    - **Anthropic:** may not "train competing AI models". [Anthropic commercial terms](https://www.anthropic.com/legal/commercial-terms)
    - **Open-weight teachers:** Gemma 4 31B and Qwen3.5 are Apache-2.0; DeepSeek V4 and GLM-5.3-Flash are MIT. GLM-5.3 (full) uses a custom `glm-5.3` license and Kimi K3 a custom `kimi-k3` license; I did not read either text, so they are unverified. [HF API metadata](https://huggingface.co/api/models/zai-org/GLM-5.3)

    Whether a 2B offline civic assistant "competes" with these services is a legal question I cannot settle. Self-hosted open weights avoid it.
12. **Community Cebuano/Philippine fine-tunes exist but are small and unevaluated, so they are not usable as bases or teachers.** Examples: `PLTAT/cebuano_llama_3.1_FT_8B_GGUF` (Alpaca-style, llama3.1 license, no evaluation), PLTAT's Ilocano/Hiligaynon/Waray Llama-3.1 8B variants, `nielle003/Gemma_3_4B_Cebuano_Ilokano_Tagalog`, and `welyjesch/qwen3.5-4b-hiligaynon`. Downloads are in the tens to hundreds. I found no government (DOST) or university open LLM release: news reports say DOST is "developing" a homegrown LLM. [HF search](https://huggingface.co/api/models?search=cebuano&sort=downloads&direction=-1), [PLTAT card](https://huggingface.co/PLTAT/cebuano_llama_3.1_FT_8B_GGUF), [BitPinas/LinkedIn](https://www.linkedin.com/posts/bitpinas_the-philippines-is-officially-building-its-activity-7507946495699050496-Z9F7).

---

## Detailed tables

### Table 1. SEA-HELM Filipino (TL) scores, all models ≤ 4B plus reference points
Source: [https://leaderboard.sea-lion.ai/detailed/TL](https://leaderboard.sea-lion.ai/detailed/TL) (data updated 24 Nov 2026; mean of 2000 bootstraps, 95% CI). Sizes are as the leaderboard reports them ("2B"/"4B" are effective sizes).

| Model | TL score [95% CI] | Note |
|---|---|---|
| Nemotron-SEA-LION-v5-E4B | 73.53 [72.1–74.9] | 8B total / 4B effective; Q4_K_M 5.34 GB |
| **Gemma-SEA-LION-v5-E2B** | **66.14 [64.6–67.6]** | 5.1B total / 2.3B effective; Q4_K_M 3.43 GB |
| NVIDIA Nemotron 3.5 Bolt E4B | 65.69 [64.2–67.1] | base of the SEA-LION E4B |
| Gemma 4 E4B-it | 65.22 [63.8–66.7] | |
| Gemma-SEA-LION-v4.5-E2B-IT | 59.07 [57.5–60.6] | previous generation |
| **Gemma 4 E2B-it (current Kuya J base)** | **58.98 [57.4–60.6]** | |
| Qwen3.5-4B | 56.76 [55.1–58.4] | names Cebuano in training languages |
| Gemma-SEA-LION-v4-4B-VL | 56.02 [54.0–57.9] | |
| Gemma 3 4B-it | 54.24 [52.3–56.1] | |
| Qwen-SEA-LION-v4-4B-VL | 50.61 [48.7–52.5] | |
| Qwen3-VL-4B | 46.41 [44.4–48.5] | |
| Llama 3.2 3B | 25.17 [23.5–26.8] | |
| Tiny Aya Water | 24.21 [22.9–25.5] | |
| Tiny Aya Global | 23.84 [22.6–25.1] | |
| *Reference:* Qwen3.5-9B | 65.68 [64.2–67.1] | |
| *Reference:* Qwen-SEA-LION-v5-9B | 62.51 [61.0–64.0] | lower than its base |
| *Reference:* Gemma 4 12B | 70.51 [69.1–71.8] | |

Per-competency scores (same page) for the four most relevant small models:

| Model | TL | Cultural | Inst-Follow | Knowledge | Multi-turn | NLG | NLR | NLU | Safety |
|---|---|---|---|---|---|---|---|---|---|
| SEA-LION v5 Nemotron E4B | 73.53 | 70.30 | 93.44 | 72.36 | 80.71 | 57.74 | 78.17 | 76.84 | 58.67 |
| SEA-LION v5 Gemma E2B | 66.14 | 53.13 | 86.88 | 59.47 | 75.37 | 55.72 | 69.94 | 72.04 | 56.58 |
| Nemotron 3.5 Bolt E4B | 65.69 | 45.74 | 90.97 | 65.08 | 79.29 | 55.81 | 70.40 | 75.11 | 43.12 |
| Gemma 4 E2B | 58.98 | 39.89 | 78.84 | 51.57 | 74.71 | 54.07 | 59.36 | 69.72 | 43.68 |

### Table 2. SEA-HELM Filipino, top teacher candidates (open and closed)
Source: [https://leaderboard.sea-lion.ai/detailed/TL?showClosedSourceModels=true](https://leaderboard.sea-lion.ai/detailed/TL?showClosedSourceModels=true&showNonReasoningModels=true)

| Model | TL score | Weights / license | Training on outputs |
|---|---|---|---|
| GPT 6 Astra | 81.32 [80.1–82.5] | closed | ToS bars "models that compete with OpenAI" |
| Gemini 3.1 Pro Preview | 80.37 [79.1–81.5] | closed | Gemini API terms bar competing models |
| Gemini 3.8 Flash | 80.24 [79.0–81.5] | closed | same |
| Gemini 4 Hydrogen | 80.22 [79.1–81.4] | closed | same |
| Claude Opus 4.8 | 78.27 [76.9–79.5] | closed | Anthropic terms bar training competing models |
| Claude Sonnet 5 | 77.53 [76.1–78.9] | closed | same |
| Gemma 4 31B | 78.91 [77.6–80.2] | Apache-2.0 ([API](https://huggingface.co/api/models/google/gemma-4-31B-it)) | open weights, self-hostable |
| Qwen-SEA-LION-v5-397B-A17B-Plus | 78.43 [77.1–79.7] | (card not read for license; family cards are MIT) | |
| Qwen3.5-397B-A17B | 78.24 [77.0–79.5] | Apache-2.0 | names Cebuano/Iloko/Waray |
| GLM 5.2 | 78.23 [76.9–79.5] | not checked | |
| DeepSeek V4 Pro | 77.74 [76.5–79.0] | MIT | |
| GLM 5.3 Flash (current teacher) | 77.36 [76.0–78.7] | MIT | |
| GLM 5.3 | 76.84 [75.5–78.1] | custom "glm-5.3" (unverified terms) | |
| Gemini 3.1 Flash Lite | 77.51 [76.2–78.8] | closed | |
| DeepSeek V4 Flash | 71.32 [70.0–72.5] | MIT | |
| Claude Haiku 4.5 | 69.22 [67.6–70.8] | closed | |
| Command A+ (Cohere) | 59.37 [58.0–60.7] | | |

Kimi (K3 / K2.x): **not on the SEA-HELM TL page; no Filipino/Cebuano evidence found.**

### Table 3. Model-by-model fact sheet (open models)

| Model | Size | License | Names Tagalog/Filipino? | Names Cebuano? | Other PH langs named | Quality evidence | On-device (≤~4 GB) | Tool calling |
|---|---|---|---|---|---|---|---|---|
| Gemma-SEA-LION-v5-E2B ([card](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B)) | 2.3B eff / 5.1B total | MIT (base Gemma 4 is Apache-2.0) | Yes (Filipino) | **No** | none | SEA-HELM TL 66.14 | GGUF Q4_K_M 3.43 GB ([GGUF](https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B-GGUF)); also INT4/FP8. **No LiteRT-LM build found**; arch is unchanged Gemma 4 E2B, so conversion should work (unverified) | Yes (gemma4 parser) |
| Nemotron-SEA-LION-v5-E4B ([card](https://huggingface.co/aisingapore/Nemotron-SEA-LION-v5-E4B)) | 4B eff / 8B total | AISG says MIT; base Nemotron 3.5 Bolt E4B is **OpenMDW-1.1** ([base card](https://huggingface.co/nvidia/NVIDIA-Nemotron-3.5-Bolt-E4B-BF16)), so check | Yes | **No** | none | SEA-HELM TL 73.53 | Q4_K_M 5.34 GB: **over budget** | Yes; base advertises "improved multi-turn tool use … input grounding" |
| Gemma 4 E2B-it ([card](https://huggingface.co/google/gemma-4-E2B-it)) | 2.3B eff / 5.1B | Apache-2.0 | (140+ langs; list not read) | **unverified** | unverified | SEA-HELM TL 58.98; MMMLU 67.4% | LiteRT-LM official: `gemma-4-E2B-it.litertlm` 2.59 GB, GPU 2.34 GB ([repo](https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm)) | Yes (native) |
| Gemma 4 E4B-it | 4.5B eff / 8B | Apache-2.0 | as above | unverified | | SEA-HELM TL 65.22 | official LiteRT-LM exists (`litert-community/gemma-4-E4B-it-litert-lm`); size not checked | Yes |
| Qwen3.5-4B / 2B / 0.8B ([API](https://huggingface.co/api/models/Qwen/Qwen3.5-4B)) | 4B / 2B / 0.8B | Apache-2.0 | Yes (blog) | **Yes (blog, medium confidence)** | Iloko, Waray | SEA-HELM TL 56.76 (4B); 2B/0.8B not on board | LiteRT: `litert-community/Qwen3.5-0.8B` only | Qwen3.5 family supports tools (not verified per size) |
| Tiny Aya Global/Water ([paper](https://arxiv.org/html/2603.11510v1)) | 3.35B | CC-BY-NC-4.0 | Yes (Tagalog) | **No** | none | SEA-HELM TL 23.8/24.2 | GGUF available ([docs](https://docs.cohere.com/docs/tiny-aya)) | not mentioned in docs |
| Sailor2-1B/3B/8B/20B ([blog](https://sea-sailor.github.io/blog/sailor2/)) | 1B/3B/8B/20B (Qwen2.5-based) | Apache-2.0 | Yes | **Yes** | Ilocano, Waray | FilBench 2025: Sailor2-20B 58.61 | 1B/3B fit; Ollama available | not documented |
| SeaLLMs v3 1.5B/7B ([HF](https://huggingface.co/api/models?author=SeaLLMs)) | 1.5B / 7B | custom "seallms" | Yes | not verified | | FilBench 2025 lists them | yes, but last text release July–Sept 2024 (stale) | n/a |
| Llama 3.2 3B ([API](https://huggingface.co/api/models/meta-llama/Llama-3.2-3B-Instruct)) | 3B | Llama 3.2 | No (8 official langs) | No | | SEA-HELM TL 25.17 | yes | yes |
| Ministral 3 3B ([API](https://huggingface.co/api/models/mistralai/Ministral-3-3B-Instruct-2512)) | 3B | Apache-2.0 | No (tags: en, fr, es, de, it, pt, nl, zh, ja, ko, ar) | No | | not on SEA-HELM | yes | n/a |
| Phi-4-mini ([API](https://huggingface.co/api/models/microsoft/Phi-4-mini-instruct)) | 3.8B | MIT | No (tag list excludes tl) | No | | not on SEA-HELM | yes | n/a |
| LFM2-2.6B ([API](https://huggingface.co/api/models/LiquidAI/LFM2-2.6B)) | 2.6B | custom (LFM) | No (en, ar, zh, fr, de, ja, ko, es) | No | | not on SEA-HELM | yes | n/a |
| Gemma 3n E2B ([API](https://huggingface.co/api/models/google/gemma-3n-E2B-it)) | E2B | Gemma terms | not checked | not checked | | superseded by Gemma 4 | yes | |
| Aya Expanse 8B ([API](https://huggingface.co/api/models/CohereLabs/aya-expanse-8b)) | 8B | CC-BY-NC-4.0 | (23 langs; not checked) | not checked | | FilBench 2025 included Aya Expanse 32B | too big | |
| NLLB-200-600M ([API](https://huggingface.co/api/models/facebook/nllb-200-distilled-600M)) | 0.6B | CC-BY-NC-4.0 | tl | **ceb** | ilo, war | EN→Waray chrF++ 52.55 (beats 27B LLM) | yes (translator, not chat) | no |
| MADLAD-400-3B-MT ([API](https://huggingface.co/api/models/google/madlad400-3b-mt)) | 3B | Apache-2.0 | fil | **ceb** | ilo, hil, war | not checked here | yes (translator) | no |
| TranslateGemma 4B ([API](https://huggingface.co/api/models/google/translategemma-4b-it)) | 4B | Gemma terms | tags do not list tl/ceb | not in tags | | not checked | LiteRT build exists (`litert-community/TranslateGemma-4B-IT`) | no |
| Community: PLTAT Llama-3.1-8B Cebuano/Ilocano/Hiligaynon/Waray ([card](https://huggingface.co/PLTAT/cebuano_llama_3.1_FT_8B_GGUF)) | 8B | llama3.1 | | ceb | ilo, hil, war | **no evaluation published** | 8B: too big | no |

---

## Ranked list A: on-device student candidates (≤ ~4B effective) for Tagalog + Cebuano

1. **Gemma-SEA-LION-v5-E2B, the drop-in replacement for the current base.**
   - Why: the same architecture as Gemma 4 E2B, so the existing LoRA and LiteRT-LM pipeline should carry over (unverified until a conversion is run). It gains +7.2 SEA-HELM TL points, mostly in cultural knowledge, instruction following in the target language, and safety. MIT license, native tool calling, 3.43 GB Q4_K_M GGUF.
   - Gap: Cebuano is **not** in its post-training languages, and there is no Cebuano evaluation of it. Thinking is on by default: set `enable_thinking=False` for latency.
   - Risk: stronger Tagalog priors could *increase* Cebuano→Tagalog drift. Test it before adopting.
2. **Gemma 4 E2B-it (status quo).** Official LiteRT-LM builds at 2.34–2.59 GB, Apache-2.0, native function calling. SEA-HELM TL 58.98. Cebuano coverage is unverified.
3. **Qwen3.5-2B / 4B.**
   - Why: the only small current family that *names* Cebuano, Iloko and Waray in its pretraining. Apache-2.0.
   - Gap: Qwen3.5-4B scores 56.76 on SEA-HELM TL, below Gemma 4 E2B. The 2B is not on the board. No official LiteRT-LM build except 0.8B. No Cebuano scores found.
4. **Nemotron-SEA-LION-v5-E4B, only if the size budget can stretch.** It is the best small model on Filipino (73.53), and its base advertises improved multi-turn tool use and "input grounding", which targets Kuya J's refusal and hallucination problems. But the Q4_K_M is 5.34 GB, and the base license is OpenMDW-1.1 (needs a check).
5. **Sailor2-1B/3B.** Names Cebuano, Ilocano and Waray, Apache-2.0. But it is a 2025 Qwen2.5-based model with no tool-calling documentation, its Cebuano pretraining data is only 2.1 GB, and there is no current leaderboard entry.
6. **Not recommended:**
   - Tiny Aya (no Cebuano, NC license, 24 on TL).
   - Llama 3.2 3B (25 on TL).
   - Phi-4-mini, Ministral 3 3B and LFM2 (no Filipino in their tag lists).
   - Community Cebuano fine-tunes (8B, unevaluated).

## Ranked list B: teacher / data-generation models for natural Cebuano and Tagalog

**Tagalog/Filipino** (SEA-HELM TL is good evidence):
1. **Gemma 4 31B-it.** Top open model at 78.91. Apache-2.0, so self-hosted outputs carry no ToS restriction. It is also the teacher AI Singapore itself used for the v5 E2B/E4B students.
2. **Qwen3.5-397B-A17B** (78.24, Apache-2.0) or **Qwen-SEA-LION-v5-397B-Plus** (78.43). Qwen3.5 also names Cebuano.
3. **DeepSeek V4 Pro** (77.74, MIT) and **GLM 5.3 Flash** (77.36, MIT; the current teacher). Both are within about 1.5 points of the top.
4. **Closed: GPT 6 Astra (81.32), Gemini 3.1 Pro / 3.8 Flash (~80.3), Claude Opus 4.8 (78.27).** They score slightly higher, but their ToS restrict training competing models. Use them as judges or for spot checks only after legal review.

**Cebuano** (evidence is weak for every model):
1. **Gemini 3.x/4 Flash or Pro.** Best on DeepSEA's low-resource aggregate (MT MetricX 3.5, includes Cebuano and Ilocano), but the ToS restriction applies. Best used as a *judge/reviewer* or a translation cross-check, if legal approves.
2. **Qwen3.5-397B and Gemma 4 31B,** the open models most likely to write decent Cebuano. Qwen names Cebuano. DeepSEA shows the Gemma 3 generation degrading on low-resource MT (MetricX 6.1 low vs 2.9 high), and the Gemma 4 delta is not measured.
3. **NLLB-200 / MADLAD-400** as *auxiliary* tools, not chat teachers: back-translation, round-trip checks, and a "Cebuano vs Tagalog" language-ID sanity check. NLLB beat a 27B LLM translating EN→Waray. NLLB is CC-BY-NC; MADLAD is Apache-2.0.
4. **GLM 5.3 Flash (current).** No Cebuano evidence found. The observed drift may come partly from the teacher, so test it alongside the others.

---

## What this means for Kuya J (concrete)

1. **Run a 1-day A/B: Gemma-SEA-LION-v5-E2B vs Gemma 4 E2B as LoRA base.** Use the same 1,187 rows and the same LoRA config. Measure:
   - Tagalog quality;
   - **the Cebuano language-purity rate**, i.e. the share of Cebuano replies that a language-ID check (e.g. GlotLID / fastText) plus a native reviewer judges to be Cebuano;
   - refusal-when-record-present rate;
   - tool-call validity.

   Only switch if the Cebuano purity rate does not fall. The architecture is identical, so convert with the same LiteRT-LM toolchain used for Gemma 4 E2B (no official SEA-LION `.litertlm` exists).
2. **Disable thinking** for any SEA-LION v5 or Nemotron student (`enable_thinking=False`). Both default it to on, which costs latency and tokens on-device.
3. **Cebuano data, not model choice, is the binding constraint.** No candidate ≤4B is post-trained on Cebuano except Sailor2 (weakly) and Qwen3.5 (pretraining only). With 111 Cebuano rows, expect drift whatever the base.
   - Generate Cebuano with 2–3 open teachers (Qwen3.5-397B, Gemma 4 31B, GLM 5.3 Flash).
   - Filter with language ID and round-trip MADLAD/NLLB checks.
   - Have native Cebuano speakers grade a sample. Pick the teacher by measured purity and naturalness, not by leaderboard rank.
4. **Build the missing eval yourselves.** About 100 civic-domain prompts per language (tgl, ceb; optionally ilo, hil, war), each with a gold record. Score answer-from-record faithfulness, language purity, and refusal correctness. Reuse SEA-IFEval's rule that a correct answer in the wrong language counts as a fail.
5. **Ilocano / Hiligaynon / Waray: no ≤4B model has evidence.** The only measured result is the Waray MT paper. Treat these languages as "answer in Tagalog/English with an apology, or use a template" until data exists. The playground model inventing Ilocano words (e.g. *nagpanggep*) is consistent with this.
6. **Licensing hygiene:**
   - Prefer Apache/MIT open-weight teachers for training data.
   - If Gemini, GPT or Claude are used, use them only as judges, or get a legal reading on "competing models".
   - Check the OpenMDW-1.1 base license if the Nemotron E4B route is taken.

---

## Contrarian views & limits

- **SEA-HELM's "Filipino" is Tagalog-based and says nothing about Cebuano.** A big TL gain could even worsen Cebuano drift, since post-training on Filipino strengthens the Tagalog prior. Not tested anywhere I found.
- **SEA-LION fine-tunes sometimes regress:** Qwen-SEA-LION-v5-9B (62.51) scores *below* its base Qwen3.5-9B (65.68) on TL ([leaderboard](https://leaderboard.sea-lion.ai/detailed/TL)). Vendor fine-tunes are not automatically better.
- **FilBench (2025) found SEA-specific models "tend to underperform"** general models on Filipino tasks ([paper](https://aclanthology.org/2025.emnlp-main.127.pdf)). Current SEA-HELM data shows the reverse for E2B/E4B, but only on AISG's own benchmark: the leaderboard and models come from the same organisation, a possible home-field bias.
- **Low leaderboard scores for Tiny Aya and Llama 3.2 3B may be format failures** (answer tags) rather than inability. SEA-HELM extracts answers from tags, so a 24 does not prove the model can't write Tagalog.
- **Benchmark-to-task gap:** Batayan authors report LLMs produce "fluent" but not conversational Filipino ([The Guidon, Aug 2026](https://theguidon.com/2026/08/lost-in-translation-llms-for-the-filipino-language/)). Civic answers need natural register, which benchmarks barely measure.
- **Data scarcity is structural:** Sailor2's entire Cebuano pretraining corpus was 2.1 GB, and Ilocano 0.2 GB ([Sailor2](https://sea-sailor.github.io/blog/sailor2/)). Models cannot be natural in languages they barely saw.
- **Unverified items:** Gemma 4's Cebuano coverage; Qwen3.5 small models' tool-calling quality; Tiny Aya tool use; LiteRT conversion of SEA-LION v5 E2B; GLM-5.3 and Kimi custom license terms; 2026 FilBench scores (private dataset); Belebele ceb and FLORES ceb chrF for current models (**not found**). The Springer paper "Evaluating the Performance of LLMs for Filipino and Cebuano MT" (Jul 2026) exists, but I could not read its results ([ResearchGate](https://www.researchgate.net/publication/408711940_Evaluating_the_Performance_of_Large_Language_Models_for_Filipino_and_Cebuano_Machine_Translation)).
- **Some numbers came from page extraction.** The Qwen3.5 Philippine-language list and the DeepSEA table were extracted by Firecrawl's query mode (an LLM over the page), not read raw: medium confidence. The SEA-HELM numbers were parsed directly from the leaderboard's embedded JSON: high confidence.

---

## Sources

| URL | Note |
|---|---|
| https://leaderboard.sea-lion.ai/detailed/TL | SEA-HELM Filipino page; 76 open models parsed from embedded data (updated 24 Nov 2026). Primary. |
| https://leaderboard.sea-lion.ai/detailed/TL?showClosedSourceModels=true&showNonReasoningModels=true | Same with 21 closed models (GPT/Gemini/Claude). Primary. |
| https://leaderboard.sea-lion.ai/ | Overall page; changelog notes v5, GLM 5.3, GPT 6, Gemini 4 added 17 Nov 2026. |
| https://sea-lion.ai/blog/announcing-sea-lion-v5-our-largest-model-frontier-level-performance-and-open/ | v5 announcement: Qwen/Nemotron/Gemma bases; Gemma 4 31B taught E2B/E4B; DeepSeek V4.1 Flash judge. |
| https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B | v5 E2B card: MIT, languages, unchanged arch, thinking default on, tool calling. |
| https://huggingface.co/aisingapore/Gemma-SEA-LION-v5-E2B-GGUF | GGUF sizes (Q4_K_M 3.43 GB). |
| https://huggingface.co/aisingapore/Nemotron-SEA-LION-v5-E4B | v5 E4B card: 8B/4B-eff, MIT, Nemotron base, tool calling, INT4 within 1.3 pts. |
| https://huggingface.co/aisingapore/Nemotron-SEA-LION-v5-E4B-GGUF | GGUF sizes (Q4_K_M 5.34 GB). |
| https://huggingface.co/aisingapore/Qwen-SEA-LION-v5-9B | v5 9B card (Qwen3.5-9B base, MIT). |
| https://huggingface.co/aisingapore/Gemma-SEA-LION-v4.5-E2B-IT | v4.5 E2B card: distilled from Gemma 4 31B; languages list. |
| https://huggingface.co/api/models?author=aisingapore | Full list of AISG releases (v5 family, Guard models). |
| https://arxiv.org/html/2609.18310v1 | SEA-LION v4.8 tech report: "Filipino is not explicitly represented in the current CPT corpus". |
| https://huggingface.co/nvidia/NVIDIA-Nemotron-3.5-Bolt-E4B-BF16 | Nemotron Bolt E4B: OpenMDW-1.1 license; primary languages list excludes Filipino. |
| https://huggingface.co/google/gemma-4-E2B-it | Gemma 4 card: Apache-2.0, 140+ languages, MMMLU, function calling. |
| https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm | Official LiteRT-LM files 2.0–3.45 GB. |
| https://arxiv.org/html/2603.11510v1 | Tiny Aya paper: 3.35B, 70 languages, Tagalog yes, Cebuano absent. |
| https://docs.cohere.com/docs/tiny-aya | Tiny Aya docs: GGUF variants; Tagalog listed, Cebuano not. |
| https://huggingface.co/api/models/CohereLabs/tiny-aya-global | License cc-by-nc-4.0; tags tl, no ceb. |
| https://sea-sailor.github.io/blog/sailor2/ | Sailor2 languages incl. Cebuano/Ilocano/Waray; per-language corpus sizes; Apache-2.0. |
| https://qwen.ai/blog?id=qwen3.5 | Qwen3.5 blog; Philippine languages (Tagalog, Cebuano, Iloko, Waray), extracted via query. |
| https://qwenlm.github.io/blog/qwen3/ | Qwen3 Austronesian language list incl. Cebuano, Iloko, Waray, Pangasinan. |
| https://www.alibabagroup.com/document-1960233590314762240 | Alibaba PR: Qwen3.5 supports 201 languages and dialects. |
| https://huggingface.co/api/models/Qwen/Qwen3.5-4B | Qwen3.5 small models Apache-2.0. |
| https://aclanthology.org/2025.emnlp-main.127.pdf | FilBench paper: Cebuano tasks, 2025 scores, generation failure modes. |
| https://huggingface.co/api/spaces/filbench/filbench-leaderboard | FilBench leaderboard space (results dataset private). |
| https://arxiv.org/html/2610.26155v1 | DeepSEA benchmark (EMNLP 2026): Cebuano and Ilocano in low-resource tier; open vs closed gap. |
| https://www.cys.cic.ipn.mx/index.php/CyS/article/viewFile/6497/4347 | Waray–English: NLLB-600M vs SEA-LION-v4-27B chrF++. |
| https://www.researchgate.net/publication/408711940_Evaluating_the_Performance_of_Large_Language_Models_for_Filipino_and_Cebuano_Machine_Translation | Springer 2026 chapter on Filipino/Cebuano MT; results not accessible. |
| https://theguidon.com/2026/08/lost-in-translation-llms-for-the-filipino-language/ | Student-press feature quoting Batayan authors: fluent but not conversational Filipino (secondary). |
| https://ai.google.dev/gemini-api/terms | Gemini API: no developing competing models. |
| https://openai.com/policies/row-terms-of-use/ | OpenAI: no using Output to develop competing models. |
| https://www.anthropic.com/legal/commercial-terms | Anthropic: no training competing AI models. |
| https://huggingface.co/api/models/zai-org/GLM-5.3-Flash | GLM-5.3-Flash MIT (GLM-5.3 full: custom license). |
| https://huggingface.co/api/models/deepseek-ai/DeepSeek-V4-Pro | DeepSeek V4 Pro MIT. |
| https://huggingface.co/api/models/moonshotai/Kimi-K3 | Kimi K3 custom "kimi-k3" license (terms not read). |
| https://huggingface.co/api/models/facebook/nllb-200-distilled-600M | NLLB: CC-BY-NC-4.0; tags ceb, ilo, war, tl. |
| https://huggingface.co/api/models/google/madlad400-3b-mt | MADLAD: Apache-2.0; tags fil, ceb, ilo, hil, war. |
| https://huggingface.co/PLTAT/cebuano_llama_3.1_FT_8B_GGUF | Community Cebuano Llama-3.1-8B; no eval. |
| https://huggingface.co/api/models?search=cebuano&sort=downloads&direction=-1 | Community Cebuano models (all small, low downloads). |
| https://www.linkedin.com/posts/bitpinas_the-philippines-is-officially-building-its-activity-7507946495699050496-Z9F7 | DOST homegrown LLM "currently developing" (secondary, news). |
| https://huggingface.co/api/models/meta-llama/Llama-3.2-3B-Instruct ; https://huggingface.co/api/models/microsoft/Phi-4-mini-instruct ; https://huggingface.co/api/models/mistralai/Ministral-3-3B-Instruct-2512 ; https://huggingface.co/api/models/LiquidAI/LFM2-2.6B | Language tags/licenses for small non-SEA models (no Filipino/Cebuano listed). |
| https://huggingface.co/api/models?author=SeaLLMs | SeaLLMs last text release 2024 (stale). |
