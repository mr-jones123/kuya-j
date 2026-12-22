# Existing datasets for Tagalog/Filipino, Cebuano/Bisaya (+ Ilocano, Hiligaynon, Waray): survey for Kuya J

*Compiled 2026-12-09 by subagent `rs-datasets`. Every number below comes from something fetched in this session: the HF dataset card (raw `README.md`), the HF Hub API (`/api/datasets/<id>`, for license tag and last-modified date), the HF datasets-server `/size` and `/statistics` endpoints (exact row counts), the OPUS API, arXiv abstract pages, GitHub, or the Wikipedia siteinfo API. "Rows" means documents for corpora and examples for SFT/eval sets. "Unverified" means I could not open the source; gated sets are marked.*

## Key findings

1. **The most useful SFT seed is the human-written Aya Dataset. It is tiny: 727 Cebuano and 1,241 Filipino prompt/completion pairs (Apache-2.0).** Counts come from the datasets-server statistics on the `language` column ([card](https://huggingface.co/datasets/CohereLabs/aya_dataset), [paper](https://arxiv.org/abs/2402.06619)). Aya also has a "cebuano" split of 4,120,869 rows in [aya_collection_language_split](https://huggingface.co/datasets/CohereLabs/aya_collection_language_split), but that split is templated or translated with NLLB-3.3B (the card says so). It is translationese, not natural Cebuano.
2. **MURI-IT has "reverse-instruction" pairs whose outputs are human-written native text.** Counts: ceb 15,000, war 10,854, ilo 1,892, fil 929, tgl 514 (Apache-2.0) ([card](https://huggingface.co/datasets/akoksal/muri-it-language-split), [paper](https://arxiv.org/abs/2409.12958)). This is the largest Cebuano and Waray instruction set where the answer side was not machine-written. Caveat: the outputs come from web and Wikipedia text, and Cebuano/Waray Wikipedia is mostly bot-generated (finding 7), so filter it.
3. **Recent synthetic multilingual SFT sets cover Cebuano and Tagalog and are permissively licensed.** [DataSmith-SFT-Synth-Data](https://huggingface.co/datasets/ljvmiranda921/DataSmith-SFT-Synth-Data) (Apache-2.0, updated 2026-12-04) has exactly 5,000 ceb and 5,000 tl examples in each of three configs: `datasmith` (Kimi-K2.5 generating while calling web/Wikipedia/Wiktionary/grammar tools), `teacher` (Kimi-K2.5 with no tools) and `translate` (translategemma-27b). [PolyglotTeachers-SFT-Synth-Data](https://huggingface.co/datasets/ljvmiranda921/PolyglotTeachers-SFT-Synth-Data) has 40,875 tl rows (Apache-2.0). Both are machine-generated. Their value is that the generation method was compared with human evaluations, which our GLM 5.3 Flash distillation never was.
4. **For tool use and RAG, the only usable data in any of these languages is Tagalog.** [AmazonScience/massive-agents](https://huggingface.co/datasets/AmazonScience/massive-agents) (CC BY 4.0) has a `tl-PH` function-calling split: 929 golden calls in the full file, 192 in the 10k subset. Its source, MASSIVE, is professionally localized ([SEACrowd/massive card](https://huggingface.co/datasets/SEACrowd/massive)). [WebFAQ v2](https://huggingface.co/datasets/PaDaS-Lab/webfaq-v2) (ODC-BY) has natural web FAQ question/answer pairs: tgl 92,508, ceb 20,292, ilo 12,244, war 1,555. I found **no Cebuano, Ilocano, Hiligaynon or Waray function-calling or grounded-RAG dataset.**
5. **Web corpora for continued pretraining exist for Cebuano, but at modest size.** FineWeb-2 `ceb_Latn` has 206,653 docs (281.6 MB parquet, ODC-BY). HPLT 2.0 has 138,838 ceb docs. MADLAD-400 "clean" has 66,164 ceb docs (ODC-BY). For Tagalog: FineWeb-2 `fil_Latn` has 2,369,146 docs (3.6 GB), HPLT 2.0 has 1,868,959, SEA-PILE v2 has 2.2B Gemma-3 tokens (ODC-BY), and the community corpus `ph-pretrain-03` has ≈1.0B tokens. Hil/ilo/war are tiny: FineWeb-2 has 44,190 / 21,528 / 2,258 docs.
6. **FineTranslations turns FineWeb-2 into document-level ceb→en (and hil/ilo/war→en) parallel data.** It has 203,031 ceb docs and 43,782 hil docs, translated into English with Gemma-3-27B (ODC-BY) ([card](https://huggingface.co/datasets/HuggingFaceFW/finetranslations)). It is free alignment data that ties native Cebuano text to English meaning. The English side is machine output.
7. **Contrarian, and important: much "Cebuano" and "Hiligaynon" data is not what it claims to be.** Cebuano Wikipedia has 6,116,374 articles but 205 active users ([siteinfo API](https://ceb.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json)); the articles are Lsjbot-templated. The ph-pretrain card states that 82.66% of its documents are Cebuano Wikipedia and calls them "bot-generated (Lsjbot)" ([card](https://huggingface.co/datasets/jpaulpoliquit/ph-pretrain)). The [halo-hil](https://huggingface.co/datasets/sapinsapin/halo-hil) audit (2026-09-22) found crawler-labelled "Hiligaynon" web text to be 44% English, 22% Filipino/Tagalog and only 12% Hiligaynon. 5.1% of documents survived (500 docs). Glot500 `hil_Latn` has only 115 rows. **Training on unfiltered "Cebuano/Hiligaynon" web data can directly teach Tagalog leakage.**
8. **Evals:** Belebele has ceb/ilo/tgl/war at 900 each and SIB-200 has 1,004 each (both CC BY-SA). Global PIQA (parallel) has ceb/ilo/tgl at about 103 each, machine-translated then corrected by native speakers. FilBench (EMNLP 2025) covers Filipino, Tagalog and Cebuano. Batayan (ACL 2025, CC BY-SA) and Kalahi (150 handcrafted prompts, CC BY 4.0) are part of SEA-HELM. multi-ifeval has ceb/ilo/tl/war at about 524 each (Gemini-translated, **CC BY-NC-SA**). multi-wiki-qa has ceb/ilo/tl/war at about 5k each (**CC BY-NC-SA**). The Language Confusion Benchmark does **not** include Tagalog or Cebuano ([README](https://github.com/for-ai/language-confusion)), so Kuya J's main failure (Cebuano drifting into Tagalog or English) has no off-the-shelf benchmark.
9. **Parallel data (OPUS API):** ceb–en has NLLB 14,768,997 pairs, CCMatrix 962,549, bible-uedin 62,172, WikiMatrix 29,062 and Tatoeba only 424. ceb–tl has about 43k pairs (CCMatrix/NLLB) plus 31,090 Bible pairs. en–ilo has NLLB 1,041,937 pairs. en–war has NLLB 9,656,999 pairs. en–hil has only translatewiki 5,230 and Tatoeba 22. Professional data: SMOL `en_fil` has 754 SmolSent sentences and 60 SmolDoc documents, and GATITOS covers hil/ilo/war at about 4k lexical entries each (CC BY 4.0). FLORES+ is gated (CC BY-SA per HF tag).
10. **License conflicts with a CC BY 4.0 release (kuya-j-distill is CC BY 4.0):**
    - NC: CebuaNER (CC BY-NC 4.0), PLTAT Alpaca Waray/Hiligaynon (CC BY-NC 4.0), Bactrian-X (CC BY-NC 4.0).
    - NC-SA: multi-ifeval, multi-wiki-qa, Goldfish `fish-food`, Basaha.
    - GPL-3.0: TLUnified-NER, TagaloGuanaco.
    - Custom: `pld` ("up-dsp-research").
    - Train-only: about 49% of `ph-pretrain-03` (CC100, Common Crawl terms).
    - No license stated: many community sets (saillab TaCo, `welyjesch/*`, BantayWika, `filbench/cebuaner-instruction`).

## Detailed tables

### A. Pretraining / monolingual corpora (per-language rows from the datasets-server `/size` API unless noted)

| Dataset | ceb | tl/fil | ilo | hil | war | License | Notes |
|---|---|---|---|---|---|---|---|
| [FineWeb-2](https://huggingface.co/datasets/HuggingFaceFW/fineweb-2) ([paper](https://arxiv.org/abs/2506.20920)) | 206,653 docs (281.6 MB) | `fil_Latn` 2,369,146 (3,618 MB) | 21,528 | 44,190 | 2,258 | ODC-BY | GlotLID-based language ID; the best-filtered general web source |
| [FineWeb2-HQ-Plus](https://huggingface.co/datasets/epfml/FineWeb2-HQ-Plus) | – | fil 216,019 (558.5 MB) | – | – | – | ODC-BY | quality-classified subset; no Cebuano |
| [HPLT 2.0 cleaned](https://huggingface.co/datasets/HPLT/HPLT2.0_cleaned) | 138,838 | `tgl_Latn` 1,868,959 | 48,751 | – | 13,873 | license not fetched (Hub API errored); HPLT 3.0 card says CC0 | [HPLT 3.0](https://huggingface.co/datasets/HPLT/HPLT3.0) is not hosted on HF |
| [MADLAD-400](https://huggingface.co/datasets/allenai/MADLAD-400) ([paper](https://arxiv.org/abs/2309.04662)) | 66,164 | fil 901,507 ("more bible than expected") | 11,754 ("some bible") | 10,564 ("some en boilerplate") | 2,928 ("v sus. Pls filter") | ODC-BY | counts and quoted notes are from the card's audit table (clean docs) |
| [Glot500-c](https://huggingface.co/datasets/cis-lmu/Glot500) | 18,068,890 (sentences/lines) | fil 22,074,670; tgl 7,409,827 | 147,464 | 115 | 2,560,069 | "other" (per-source) | the `/size` result is partial; huge ceb/war counts are Wikipedia-bot heavy |
| [GlotCC-V1](https://huggingface.co/datasets/cis-lmu/GlotCC-V1) | 12,672 | fil 104,364 | 1,889 | 544 | 1,888 | CC0 | `/size` partial |
| [SEA-PILE v2](https://huggingface.co/datasets/aisingapore/SEA-PILE-v2) | – | 2.2B Gemma-3 tokens (1.80%) | – | – | – | ODC-BY + CC ToU | public 120B-token subset |
| [SEA-PILE v1](https://huggingface.co/datasets/aisingapore/SEA-PILE-v1) | – | mC4-Filipino 1.32B unique tokens | – | – | – | MIT/ODC-BY | SEA-LION v1 mix |
| [DCAD-2000](https://huggingface.co/datasets/openbmb/DCAD-2000) | – | fil 13,576,894; tgl 2,243,457 | – | – | – | "other" | rows not inspected |
| [ph-pretrain](https://huggingface.co/datasets/jpaulpoliquit/ph-pretrain) | 5,932,319 Wikipedia docs | 277,827 docs | 12,085 | – | 935,372 | CC BY-SA 4.0 | ≈1.69B Sailor2 tokens; 95.7% bot ceb/war Wikipedia (card) |
| [ph-pretrain-03](https://huggingface.co/datasets/jpaulpoliquit/ph-pretrain-03) | small tail | 1,933,988 docs ≈1.0B tokens | – | – | – | mixed; ~49% train-only (CC100) | Tagalog-forward, quality-scored |
| [halo-hil](https://huggingface.co/datasets/sapinsapin/halo-hil) | – | – | – | 500 docs (176k words), LID-verified | – | MIT | audit described in finding 7 |
| [halohalo](https://huggingface.co/datasets/sapinsapin/halohalo) / [halo-tgl](https://huggingface.co/datasets/sapinsapin/halo-tgl) / halo-bcl | – | tgl 6,589 docs | – | 8,874 docs in the older, unverified hil revision | – | none stated | |
| [BantayWika](https://huggingface.co/datasets/sapinsapin/BantayWika) (UP-SWF/UP-DSP) | 89,890 tokens | 5,987,519 tokens | 9,719 tokens | – | – | none stated | tabloid and news media; Cebuano portion is very small |
| Wikipedia (siteinfo API) | [6,116,374 articles, 205 active users](https://ceb.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json) | [50,915 / 249](https://tl.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json) | [15,528 / 27](https://ilo.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json) | Incubator only (per Batwan catalog) | [1,267,104 / 66](https://war.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json) | CC BY-SA | ceb/war are bot-templated |
| [Goldfish fish-food](https://huggingface.co/datasets/goldfish-models/fish-food) | tagged | tagged | tagged | tagged | tagged | **CC BY-NC-SA** | sizes not checked |
| [SEACrowd/palito](https://huggingface.co/datasets/SEACrowd/palito) | ~250k words | ~250k words | ~250k words | ~250k words | listed | LGPL | literary corpus; loader only, counts from card text |
| CulturaX / OSCAR-2201 / CC-100 / Bloom-LM | tagged | tagged | tagged | (Bloom: hil) | tagged | gated / various | gated or loader-only; **sizes unverified** |

### B. Instruction / chat / SFT

| Dataset | Langs and size | Human vs machine | License | Notes |
|---|---|---|---|---|
| [Aya Dataset](https://huggingface.co/datasets/CohereLabs/aya_dataset) | ceb 727, fil 1,241 | **human-written** | Apache-2.0 | best seed for natural register |
| [MURI-IT](https://huggingface.co/datasets/akoksal/muri-it-language-split) | ceb 15,000, war 10,854, ilo 1,892, fil 929, tgl 514 | output human text; instruction LLM-written | Apache-2.0 | filter out bot-Wikipedia outputs |
| [DataSmith SFT](https://huggingface.co/datasets/ljvmiranda921/DataSmith-SFT-Synth-Data) (+ `gsd-*` per-language sets, e.g. [gsd-smith-Cebuano](https://huggingface.co/datasets/ljvmiranda921/gsd-smith-Cebuano) 5,296 rows) | ceb/tl 5,000 × 3 configs | Kimi-K2.5 / translategemma | Apache-2.0 | tool-grounded synthesis method that fits our problem |
| [PolyglotTeachers SFT](https://huggingface.co/datasets/ljvmiranda921/PolyglotTeachers-SFT-Synth-Data) | tl 40,875 | synthetic | Apache-2.0 | unfiltered; the paper subsampled 10k per language |
| [ph-sft-ai-authored-v1](https://huggingface.co/datasets/jpaulpoliquit/ph-sft-ai-authored-v1) | fil 523 (incl. government/civics) | Claude-authored | Apache-2.0 | contamination-screened against FilBench/Batayan |
| [SEA-Instruct-2602](https://huggingface.co/datasets/aisingapore/SEA-Instruct-2602) / [Small-SEA-Instruct-2602](https://huggingface.co/datasets/aisingapore/Small-SEA-Instruct-2602) | includes Tagalog (7 SEA languages) | open prompts + synthetic responses | ODC-BY | full set gated; sizes unverified |
| [Aya collection](https://huggingface.co/datasets/CohereLabs/aya_collection_language_split) | "cebuano" 4,120,869; "filipino" 1,461 | templated / NLLB-translated | Apache-2.0 | translationese; use sparingly |
| [saillab TaCo Alpaca](https://huggingface.co/datasets/saillab/alpaca_cebuano_taco) (ceb, fil, ilo) | 62,002 each | machine-translated, with English-pivot format | none stated | |
| [PLTAT Alpaca Waray](https://huggingface.co/datasets/PLTAT/alpaca_waray) / [Hiligaynon](https://huggingface.co/datasets/PLTAT/alpaca_hiligaynon) | 51,760 war | translated | **CC BY-NC 4.0** | conflicts with CC BY release |
| [Roleplay-Cebuano](https://huggingface.co/datasets/jojo-ai-mst/Roleplay-Cebuano) | 1,923 | Google Translate | MIT | card wrongly says "Amharic" |
| [TagaloGuanaco cleaned](https://huggingface.co/datasets/922-Narra/tagaloguanaco_cleaned_03152024) | tl 2,115 | translated | **GPL-3.0** | |
| [Bactrian-X](https://huggingface.co/datasets/MBZUAI/Bactrian-X) | tl | translated | **CC BY-NC 4.0** | |
| [batwan-hiligaynon](https://huggingface.co/datasets/alsersugasawa/batwan-hiligaynon) | hil, catalogue of sources | mixed | per-source | useful license audit for Hiligaynon sources |
| [MPEP_FILIPINO](https://huggingface.co/datasets/data-is-better-together/MPEP_FILIPINO) | fil 341 | human translation of prompts | none stated | |

### C. Parallel / translation (OPUS API pair counts unless noted)

| Pair | Biggest corpora |
|---|---|
| [ceb–en](https://opus.nlpl.eu/opusapi/?source=ceb&target=en&preprocessing=moses&version=latest) | NLLB 14,768,997; CCMatrix 962,549; XLEnt 207,637; bible-uedin 62,172; WikiMatrix 29,062; Tatoeba 424 |
| [en–tl](https://opus.nlpl.eu/opusapi/?source=en&target=tl&preprocessing=moses&version=latest) | NLLB 63,581,148; CCAligned 6,593,264; CCMatrix 3,113,828; OpenSubtitles 1,072,914; ParaCrawl 248,689; Tatoeba 10,450 |
| [ceb–tl](https://opus.nlpl.eu/opusapi/?source=ceb&target=tl&preprocessing=moses&version=latest) | XLEnt 44,455; CCMatrix/NLLB 43,472; bible-uedin 31,090 |
| [en–ilo](https://opus.nlpl.eu/opusapi/?source=en&target=ilo&preprocessing=moses&version=latest) | NLLB 1,041,937; CCMatrix 335,469; Tatoeba 2,093 |
| [en–war](https://opus.nlpl.eu/opusapi/?source=en&target=war&preprocessing=moses&version=latest) | NLLB 9,656,999; translatewiki 2,937; Tatoeba 1,569 |
| [en–hil](https://opus.nlpl.eu/opusapi/?source=en&target=hil&preprocessing=moses&version=latest) | translatewiki 5,230; Tatoeba 22 (nearly nothing) |
| [FineTranslations](https://huggingface.co/datasets/HuggingFaceFW/finetranslations) | ceb→en 203,031 docs; hil 43,782; ilo 21,290; war 2,222; fil 2,297,683 (Gemma-3-27B, ODC-BY) |
| [SMOL/GATITOS](https://huggingface.co/datasets/google/smol) ([paper](https://arxiv.org/abs/2502.12301)) | en_fil SmolSent 754 + SmolDoc 60; GATITOS en_hil 4,001, en_ilo 3,993, en_war 3,963 (professional, CC BY 4.0) |
| [NTREX](https://huggingface.co/datasets/davidstap/NTREX) | fil 1,997 (CC BY-SA) |
| FLORES+ ([gated](https://huggingface.co/datasets/openlanguagedata/flores_plus)) | ceb/ilo/tgl/war devtest (CC BY-SA per tag); not opened |
| Community HF pairs | [Jession01/English-Cebuano-Translation](https://huggingface.co/datasets/Jession01/English-Cebuano-Translation) 103,376 (Apache, provenance unclear); [jfernandez/cebuano-filipino-sentences](https://huggingface.co/datasets/jfernandez/cebuano-filipino-sentences) 105,252 (CC0; empty card) |

### D. Task / eval datasets

| Dataset | Langs and size | Type | License |
|---|---|---|---|
| [Belebele](https://huggingface.co/datasets/facebook/belebele) | ceb, ilo, tgl, war: 900 each | passage MCQ reading comprehension | CC BY-SA 4.0 |
| [SIB-200](https://huggingface.co/datasets/Davlan/sib200) | ceb, ilo, tgl, war: 1,004 each | topic classification | CC BY-SA 4.0 |
| [Global PIQA parallel](https://huggingface.co/datasets/mrlbenchmarks/global-piqa-parallel) / [nonparallel](https://huggingface.co/datasets/mrlbenchmarks/global-piqa-nonparallel) | ceb/ilo/tgl ~103 each; tgl 100 native | commonsense; MT + native correction | CC BY-SA 4.0 |
| FilBench ([paper](https://arxiv.org/abs/2508.03523), [blog](https://huggingface.co/blog/filbench)) | fil/tl/ceb; includes CebuaNER, TLUnified-NER, UNER, SIB-200, BalitaNLP, Belebele, NewsPH NLI, NTREX, Tatoeba, TICO-19 (ceb→en) | composite; lighteval tasks | per component |
| [filbench/cebuaner-instruction](https://huggingface.co/datasets/filbench/cebuaner-instruction) 1,310; [cebuano-readability](https://huggingface.co/datasets/filbench/cebuano-readability) 350 | ceb | NER / readability | none stated / CC BY 4.0 |
| [CebuaNER](https://huggingface.co/datasets/josephimperial/CebuaNER) ([paper](https://arxiv.org/abs/2310.00679)) | ceb, 4,000+ news articles | NER | **CC BY-NC 4.0** |
| Batayan ([paper](https://arxiv.org/abs/2502.14911)) | fil + Taglish, 8 tasks | native-translated and annotated | CC BY-SA 4.0 (stated plan); released via SEA-HELM |
| [Kalahi](https://huggingface.co/datasets/aisingapore/kalahi) ([paper](https://arxiv.org/abs/2409.15380)) | fil, 150 prompts | cultural | CC BY 4.0 |
| SEA-HELM TL ([leaderboard](https://leaderboard.sea-lion.ai/detailed/TL)) | TL: instruction following, multi-turn chat (MT-Bench), NLU/NLG/NLR, safety | composite | [IFEval](https://huggingface.co/datasets/aisingapore/Instruction-Following-IFEval) and [MT-Bench](https://huggingface.co/datasets/aisingapore/MultiTurn-Chat-MT-Bench) gated |
| [multi-ifeval](https://huggingface.co/datasets/danish-foundation-models/multi-ifeval) | ceb 524, ilo 524, tl 523, war 521 | Gemini-translated IFEval | **CC BY-NC-SA** |
| [multi-wiki-qa](https://huggingface.co/datasets/alexandrainst/multi-wiki-qa) | ceb/ilo/tl/war ~5,000 each | extractive QA over Wikipedia | **CC BY-NC-SA** |
| [INCLUDE-base-44](https://huggingface.co/datasets/CohereLabs/include-base-44) | Tagalog 510 | native exam MCQ | Apache-2.0 |
| [Global-MMLU](https://huggingface.co/datasets/CohereLabs/Global-MMLU) | fil 14,327 | translated MMLU | Apache-2.0 |
| [Aya red-teaming](https://huggingface.co/datasets/CohereLabs/aya_redteaming) | Filipino split | harmful prompts (refusal eval) | Apache-2.0 |
| UD: [Cebuano-GJA](https://github.com/UniversalDependencies/UD_Cebuano-GJA) (208 sentences), [Tagalog-NewsCrawl](https://arxiv.org/abs/2505.20428) (15.6k trees), [Tagalog-Ugnayan](https://github.com/UniversalDependencies/UD_Tagalog-Ugnayan), TRG | ceb, tl | syntax | UD licenses (not checked per treebank) |
| [TLUnified-NER](https://huggingface.co/datasets/ljvmiranda921/tlunified-ner) | tl 9,395 | NER | **GPL-3.0** |

### E. Tool-use / RAG in these languages

| Dataset | What | License |
|---|---|---|
| [MASSIVE-Agents](https://huggingface.co/datasets/AmazonScience/massive-agents) `tl-PH` | 929 golden function calls (full file); 192 in the 10k subset; 60 MASSIVE intents as functions | CC BY 4.0 |
| [MASSIVE](https://huggingface.co/datasets/AmazonScience/massive) `tl-PH` | intent and slot filling; professionally localized SLURP | CC BY 4.0 |
| [WebFAQ v2](https://huggingface.co/datasets/PaDaS-Lab/webfaq-v2) | natural FAQ question/answer: tgl 92,508, ceb 20,292, ilo 12,244, war 1,555 | ODC-BY |
| [DataSmith `datasmith` config](https://huggingface.co/datasets/ljvmiranda921/DataSmith-SFT-Synth-Data) | tool-grounded *generation* (tools used by the generator; the dialogues are not tool-call format) | Apache-2.0 |
| DOST-ASTI Taglish RAG benchmark ([JAIT 2025](https://www.jait.us/articles/2025/JAIT-V16N2-233.pdf)) | Taglish/Tagalog/English queries over .txt/.pdf docs; models did worst on pure Tagalog | data release **not found** |
| BALANGAY-PH ([JIP](https://jippublication.com/index.php/jip/article/view/3786)) | 44 public-information passages, 147 EN/Filipino/Taglish queries | availability **unverified** |
| Cebuano/Ilocano/Hiligaynon/Waray tool calling | **none found** | – |

## What this means for Kuya J (concrete)

1. **Fix language drift with data, not prompts.** For each SFT batch, add native (non-translated) target-language answers:
   - Aya ceb 727 and fil 1,241.
   - MURI-IT ceb 15k, war 10.9k and ilo 1.9k, after LID filtering with halo-lid or GlotLID, dropping Lsjbot-style one-line Wikipedia outputs.
   - A few thousand DataSmith ceb/tl `datasmith` rows.

   These are general-domain "stay in Cebuano" anchors. Mix them with the 1,187 civic rows and keep the civic rows as the majority of tool/grounded examples. All are Apache-2.0, so the CC BY 4.0 release stays clean.
2. **Language-adaptive continued pretraining (if done) should use LID-gated Cebuano web text, not Wikipedia:** FineWeb-2 `ceb_Latn` (206k docs), HPLT 2.0 ceb (139k) and MADLAD ceb (66k), deduplicated against each other, plus ceb→en FineTranslations pairs for alignment. Cap Cebuano Wikipedia at a small share. Re-run halo-lid at sentence level as halo-hil did, because Tagalog news copy in "ceb" crawls would *teach* the observed Tagalog leakage. For Hil/Ilo/War, total clean web text is only thousands of documents. Expect CPT to help little there; rely on curated SFT plus lexical resources (GATITOS, Wiktionary via kaikki, as in the Batwan catalog) to stop invented words like the Ilocano "nagpanggep".
3. **Grounded answering and refusal calibration:**
   - Belebele (ceb/ilo/tgl/war, passage MCQ) and multi-wiki-qa (ceb/ilo/tl/war, extractive; NC, so internal eval only) are the closest public proxies for "answer only from the record".
   - WebFAQ ceb/tgl/ilo pairs can be recast as context→answer training rows, using the FAQ answer as the record, and as negative rows (wrong record → "no record"). That gives real Cebuano phrasing for answerable cases, which addresses the over-refusal in v2.
4. **Tool calling:** MASSIVE-Agents `tl-PH` is the only public non-English Philippine function-calling eval. Use it to check that the LoRA keeps calling tools on Tagalog queries. Cebuano tool-call data has to be generated; the DataSmith recipe (tool-grounded generator, human eval) is the best published template.
5. **Evals to run on every checkpoint:**
   - Belebele (ceb/tgl/ilo/war) and Global PIQA (ceb/ilo/tgl).
   - FilBench's Cebuano subsets.
   - Kalahi and the SEA-HELM TL instruction-following and multi-turn tasks (gated access).
   - Aya red-teaming Filipino, for refusals.
   - An **in-house language-fidelity metric**: the share of reply sentences that halo-lid/GlotLID classify as the user's language. No public PH language-confusion benchmark exists (LCB covers 15 languages, none Philippine).

## Contrarian views and limits

- **Web data for these languages is often mislabeled.** The general case is in [Kreutzer et al. 2021](https://arxiv.org/abs/2103.12028): many low-resource corpora contain <50% acceptable sentences and are mislabeled. For our languages specifically: MADLAD's own audit flags Waray as "v sus" and Filipino/Ilocano as Bible-heavy, and halo-hil found only 12% real Hiligaynon in crawled "hil".
- **Translationese.** Batayan's authors found automatic Filipino translations "unnatural, disfluent… translationese", with an odd preference for *ay*-inversion ([paper](https://arxiv.org/abs/2502.14911)). Translated Alpaca/Aya-collection/TaCo data may make output *less* natural.
- **Multi-way parallel data.** The SMOL card warns that "multi-way parallel data can actually be super dangerous for training" ([card](https://huggingface.co/datasets/google/smol)).
- **Taglish is real usage.** Batayan argues Taglish is the de facto lingua franca, so strict "pure Tagalog" filtering could over-correct. Cebuano–English code-switching likely matters too; I found no Cebuano code-switch dataset.
- **Specialised SEA models trail.** FilBench reports that SEA-specific models are parameter-efficient but trail GPT-4o, and that translation remains hard ([blog](https://huggingface.co/blog/filbench)).
- **Uncertainty:**
  - Glot500/GlotCC `/size` results were partial.
  - CulturaX, FLORES+, OSCAR, SEA-Instruct, SEA-HELM sets, Bouquet and `fil-eval-stack` are gated and were not opened.
  - HPLT 2.0 license was not fetched (API error).
  - Several community HF sets have empty cards, so their provenance is unknown.
  - `sapinsapin/chika` (gated, 100K–1M rows) could not be inspected; it may be the project's own data.

## Missing (no existing dataset found)

1. Human-written **multi-turn** Cebuano, Ilocano, Hiligaynon or Waray chat (Aya has only single-turn ceb/fil).
2. Tool-calling or grounded-RAG data in any Philippine language other than Tagalog.
3. Government-service QA in Cebuano or regional languages. A possible source: local legislatures are required by law to translate approved ordinances ([SunStar explainer](https://www.sunstar.com.ph/cebu/local-news/explainer-using-cebuano-bisaya-7-takeaways-on-language-in-ordinances-and-sessions-of-local-legislatures-sanggunians-required-by-law-to-translate-approved-ordinances-resolutions)); no corpus of these found.
4. A language-confusion benchmark for Philippine languages.
5. Native Ilocano, Hiligaynon and Waray LLM evals beyond Belebele, SIB, FLORES and GATITOS.

## Ranked shortlist for Kuya J

**Continued pretraining (Cebuano first):**
1. FineWeb-2 `ceb_Latn` (ODC-BY).
2. HPLT 2.0 `ceb_Latn` (check the license).
3. MADLAD-400 `ceb` clean (ODC-BY).
4. FineTranslations `ceb_Latn` ceb↔en (ODC-BY).
5. For Tagalog, if needed: FineWeb-2 `fil_Latn` or `ph-pretrain-03` (train-only parts).
6. Hil/ilo/war: FineWeb-2 + HPLT + halo-hil (verified hil), LID-gated.

Avoid unfiltered ceb/war Wikipedia, Glot500 ceb/war, and Aya-collection translations.

**SFT seeds:**
1. Aya Dataset ceb/fil (human).
2. MURI-IT ceb/war/ilo (human outputs).
3. DataSmith ceb/tl (`datasmith` config).
4. WebFAQ ceb/tgl/ilo recast as grounded QA.
5. ph-sft-ai-authored-v1 (fil civics).
6. MASSIVE `tl-PH` for intent/tool phrasing.

Exclude anything NC or GPL from the public CC BY set.

**Evals:**
1. Belebele ceb/tgl/ilo/war.
2. FilBench (incl. Cebuano subsets).
3. MASSIVE-Agents `tl-PH`.
4. Global PIQA ceb/ilo/tgl.
5. Kalahi + SEA-HELM TL (gated).
6. multi-wiki-qa / multi-ifeval ceb/ilo/tl/war (internal only, NC).
7. Aya red-teaming Filipino.
8. An in-house LID-based language-fidelity score.

## Sources

HF dataset cards were read as raw `README.md`; license tags and dates come from `/api/datasets/<id>`; row counts come from `datasets-server.huggingface.co/size`.

- https://huggingface.co/datasets/CohereLabs/aya_dataset: human Aya data; ceb 727 / fil 1,241 via datasets-server `/statistics`.
- https://arxiv.org/abs/2402.06619: Aya Dataset paper (65 languages, human-curated).
- https://huggingface.co/datasets/CohereLabs/aya_collection_language_split: 513M rows; NLLB-3.3B translation stated; cebuano 4,120,869.
- https://huggingface.co/datasets/akoksal/muri-it-language-split: MURI-IT; human-written outputs; per-language rows.
- https://huggingface.co/datasets/ljvmiranda921/DataSmith-SFT-Synth-Data: 5,000 ceb/tl per config; Kimi-K2.5; Apache-2.0.
- https://huggingface.co/datasets/ljvmiranda921/PolyglotTeachers-SFT-Synth-Data: tl 40,875.
- https://huggingface.co/datasets/jpaulpoliquit/ph-sft-ai-authored-v1: 523 Claude-authored Filipino rows.
- https://huggingface.co/datasets/jpaulpoliquit/ph-pretrain, https://huggingface.co/datasets/jpaulpoliquit/ph-pretrain-03: PH CPT corpora, composition and licensing notes.
- https://huggingface.co/datasets/HuggingFaceFW/fineweb-2, https://arxiv.org/abs/2506.20920: FineWeb-2 card and paper.
- https://huggingface.co/datasets/epfml/FineWeb2-HQ-Plus: fil HQ subset.
- https://huggingface.co/datasets/HuggingFaceFW/finetranslations: FW2→English parallel via Gemma-3-27B.
- https://huggingface.co/datasets/HPLT/HPLT2.0_cleaned (size API), https://huggingface.co/datasets/HPLT/HPLT3.0: HPLT.
- https://huggingface.co/datasets/allenai/MADLAD-400, https://arxiv.org/abs/2309.04662: audit table with per-language docs and notes.
- https://huggingface.co/datasets/cis-lmu/Glot500, https://huggingface.co/datasets/cis-lmu/GlotCC-V1: Glot corpora (partial sizes).
- https://huggingface.co/datasets/aisingapore/SEA-PILE-v2, https://huggingface.co/datasets/aisingapore/SEA-PILE-v1: SEA-LION pretraining data.
- https://huggingface.co/datasets/aisingapore/SEA-Instruct-2602 (gated), https://huggingface.co/datasets/aisingapore/Small-SEA-Instruct-2602: SEA-Instruct.
- https://huggingface.co/datasets/sapinsapin/halo-hil: Hiligaynon LID audit (12% real hil).
- https://huggingface.co/datasets/sapinsapin/halohalo, https://huggingface.co/datasets/sapinsapin/BantayWika, https://huggingface.co/datasets/sapinsapin/pld, https://huggingface.co/datasets/sapinsapin/kuya-j-distill: sapinsapin corpora; current distill set (1,187 rows, 111 ceb).
- https://huggingface.co/datasets/alsersugasawa/batwan-hiligaynon: Hiligaynon source and license catalogue.
- https://huggingface.co/datasets/PaDaS-Lab/webfaq-v2: 198M FAQ QA pairs, ODC-BY; per-language rows.
- https://huggingface.co/datasets/AmazonScience/massive-agents: function calling, 52 languages; tl-PH files counted.
- https://cdn.amazon.science/91/54/8aa885d04ccbb58f9b16da17f632/scipub-approval152129-35517880-massiveagents-a-benchmark-for-multilingual-functioncalling-in-52-languages.pdf: MASSIVE-Agents paper (seen in search results only).
- https://huggingface.co/datasets/SEACrowd/massive: MASSIVE description (professional localization).
- https://huggingface.co/datasets/google/smol, https://arxiv.org/abs/2502.12301: SMOL/GATITOS per-language counts.
- https://opus.nlpl.eu/opusapi/ (6 queries above): OPUS pair counts.
- https://huggingface.co/datasets/davidstap/NTREX, https://huggingface.co/datasets/facebook/belebele, https://huggingface.co/datasets/Davlan/sib200, https://huggingface.co/datasets/mrlbenchmarks/global-piqa-parallel, https://huggingface.co/datasets/mrlbenchmarks/global-piqa-nonparallel: eval sets.
- https://huggingface.co/datasets/danish-foundation-models/multi-ifeval, https://huggingface.co/datasets/alexandrainst/multi-wiki-qa: NC-SA evals.
- https://huggingface.co/datasets/CohereLabs/include-base-44, https://huggingface.co/datasets/CohereLabs/Global-MMLU, https://huggingface.co/datasets/CohereLabs/aya_redteaming: knowledge and safety evals.
- https://arxiv.org/abs/2508.03523, https://huggingface.co/blog/filbench: FilBench paper and blog (components).
- https://huggingface.co/datasets/filbench/cebuaner-instruction, https://huggingface.co/datasets/filbench/cebuano-readability: FilBench Cebuano parts.
- https://arxiv.org/abs/2502.14911 (+ v1 HTML): Batayan; CC BY-SA plan; translationese finding.
- https://arxiv.org/abs/2409.15380, https://huggingface.co/datasets/aisingapore/kalahi: Kalahi.
- https://leaderboard.sea-lion.ai/detailed/TL: SEA-HELM Filipino leaderboard (search result).
- https://arxiv.org/abs/2310.00679, https://huggingface.co/datasets/josephimperial/CebuaNER: CebuaNER (NC).
- https://github.com/UniversalDependencies/UD_Cebuano-GJA: 208-sentence Cebuano treebank README.
- https://arxiv.org/abs/2505.20428: UD Tagalog NewsCrawl, 15.6k trees.
- https://huggingface.co/datasets/ljvmiranda921/tlunified-ner: TLUnified-NER, GPL-3.0.
- https://github.com/for-ai/language-confusion, https://arxiv.org/abs/2406.20052: LCB; 15 languages, none Philippine.
- https://arxiv.org/abs/2406.10118, https://github.com/SEACrowd/seacrowd-datahub: SEACrowd paper and datahub (402 loader dirs; 434 HF datasets, 79 tagged with PH languages).
- https://arxiv.org/abs/2502.12982: Sailor2 (adds Cebuano, Ilocano, Waray in CPT).
- https://arxiv.org/abs/2103.12028: audit of web-crawled multilingual data.
- https://arxiv.org/abs/2506.01732: Common Corpus (not inspected for PH sizes).
- https://ceb.wikipedia.org/w/api.php?action=query&meta=siteinfo&siprop=statistics&format=json (and tl/ilo/war): Wikipedia article and active-user counts.
- https://www.jait.us/articles/2025/JAIT-V16N2-233.pdf: DOST-ASTI Taglish RAG benchmark.
- https://jippublication.com/index.php/jip/article/view/3786: BALANGAY-RAG.
- https://www.sunstar.com.ph/cebu/local-news/explainer-using-cebuano-bisaya-7-takeaways-on-language-in-ordinances-and-sessions-of-local-legislatures-sanggunians-required-by-law-to-translate-approved-ordinances-resolutions: legal requirement to translate ordinances.
- https://huggingface.co/datasets/saillab/alpaca_cebuano_taco, https://huggingface.co/datasets/PLTAT/alpaca_waray, https://huggingface.co/datasets/jojo-ai-mst/Roleplay-Cebuano, https://huggingface.co/datasets/922-Narra/tagaloguanaco_cleaned_03152024, https://huggingface.co/datasets/MBZUAI/Bactrian-X: translated SFT sets and their licenses.
