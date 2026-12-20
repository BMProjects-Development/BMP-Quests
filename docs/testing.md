# Verification record

## BMP Quests 1.1.0

Tested on 2026-12-20 with Minecraft 1.21.1, Java 21, Architectury 13.0.11 and FTB Teams 2101.1.9. The Fabric runs used Loader 0.20.1 and Fabric API 0.116.17. NeoForge runs used 21.1.265. The latest 2101 builds listed by FTB Maven for both loaders were 2101.1.42.

Each server cell reports the number of passing assertions in a dedicated server run. The client columns list viewer configurations exercised in separate local Minecraft processes. “None” means no recipe viewer was installed.

| FTB Quests | FTB Library | Fabric server | NeoForge server | Fabric clients | NeoForge clients |
| --- | --- | ---: | ---: | --- | --- |
| 2101.1.39 | 2101.1.40 | 1,005 | 1,005 | EMI, none | EMI, none |
| 2101.1.40 | 2101.1.41 | 1,005 | 1,005 | REI, EMI, JEI | REI, none, JEI + EMI, EMI |
| 2101.1.41 | 2101.1.41 | 1,005 | 1,005 | EMI, JEI, none | JEI, EMI |
| 2101.1.42 | 2101.1.41 | 1,005 | 1,005 | JEI, JEI + EMI, EMI | JEI, REI, EMI |

The server suite in `common/src/integration` covers the bulk operations described below, saved translations and IDs, repeatable quests, team changes, missing references, undo and redo. Version 1.0.1 failed the new check for stale `dep_line_visibility` after removing a dependency. The suite now checks both line settings through removal, re-addition, clearing and history operations. It also checks all seven legacy Observation types, invalid states, tag choices, ambiguous block entity types and preservation of the serialized task and timer.

Local client automation used two players on loopback with different editor permissions. It exercised the description editor's Cancel and Save controls, including typed text, on both sides of the constructor change. Observation tests opened a saved crafting table task, checked zero progress after clicking, returned to the same quest and zoom, and selected oak planks through the block tag picker. The viewers were JEI 19.53.0.425, REI 16.0.799 and EMI 1.1.24. JEI and REI used FTB XMod Compat 21.1.15. With JEI and EMI together, the bridge opened one recipe screen and Escape returned to the book. EMI logged duplicate recipe identifiers during plugin initialization on Fabric.

On both loaders, the players joined a shared team with the book open. The editor changed the rotation, applied a completion rule, undid and redid it. The reader saw the image appear when the editor looked at the block for the required time. On 2101.1.40 both reconnected after a full restart, verified the saved rule, rotation and progress, reselected the chapter, browsed completed and locked tasks, tried a barrier with no recipe and reset progress. The reader's image disappeared without reopening the book.

### Performance

The comparison used Fabric, FTB Quests 2101.1.39, the v1.0.1 sources and 1.1.0 on the same machine. Server timings are medians of 51 samples after 20 warmups in separate disposable servers with no clients. Each of 1,000 images used an OR of 64 false completion conditions. Run the new benchmark with `-PintegrationTests -Pbenchmark`.

| Measurement | 1.0.1 | 1.1.0 |
| --- | ---: | ---: |
| Visibility scan, unchanged progress | 54 µs | 314 µs |
| Clear progress caches and scan | 604 µs | 264 µs |
| Prepare, apply and undo a 100-quest edit | 2,024 µs | 1,918 µs |
| Panel builds over 100 idle client ticks | 0 | 0 |
| Reader panel builds during four edits | 14 | 12 |
| Reader edit response packets | 5 | 4 |
| Editor edit response packets | 4 | 4 |

For the client counts, temporary probes counted `QuestPanel.addWidgets` and `EditObjectResponseMessage.handle` on a 1,000-quest chapter with 301 images, 300 with 64 conditions each. The four edits were native rotation, a BMP visibility change, undo and redo. Only the native rotation produced a duplicate packet in 1.0.1. After hiding all images the reader retained 301 image widgets in 1.0.1 and zero in 1.1.0. The editor retained all 301 in both versions.

The 260 µs extra cost for the unchanged scan is the trade-off for removing persistent per-image results. These local measurements do not predict frame rates or long-session behavior in third-party packs. Client probes and test accounts are external to the shipped mod.

## Earlier verification for 1.0.1

Date: 2026-10-27. The test instances are disposable local development instances, not a production modpack.

| Check | Result |
| --- | --- |
| Common, Fabric and NeoForge Java compilation | Passed |
| Both loader builds | Passed |
| JUnit text and graph tests | 6 passed |
| Offline release lifecycle tests (staging, replacement scope, stale refs, upload failure, latest selection) | 15 passed |
| Fabric dedicated server integration suite | 966 assertions passed |
| NeoForge dedicated server integration suite | 966 assertions passed |
| Fabric client and integrated world startup | Passed |
| Fabric native context menu and 100-quest Bulk Edit | Passed |
| Fabric Apply and one-action native Undo for 100 quests | Passed |
| NeoForge client and integrated world startup | Passed |
| NeoForge Russian image properties, conditions list and native quest picker | Passed |
| NeoForge saving image conditions through the native editor | Passed |
| NeoForge title draft: empty Apply leaves the editor open, entering a title renames 100 quests, native Undo restores their titles | Passed |

The server suite checks image legacy defaults, hidden quests, availability, completion, AND/OR, missing quests, loading progress, team identity, live cache invalidation, NBT/network round trips and disk reload. Bulk checks cover batches of 2/10/50/100 quests, locale preservation, multiline formatting, single history entries and redo, reward creation/removal/copy/auto-claim, reward IDs and translations, dependency add/remove/clear and cycles, stale targets, unsupported properties, rejection of a forged request from a non-editor and image batch undo.

The native UI is shared between loaders. See the source of the opt-in integration suite under `common/src/integration`; the test harness is excluded from distributable JARs.

The regression suite reproduced acceptance of an empty title replacement in an early development build. It now rejects empty, whitespace-only and missing title inputs, checks valid replacement and Undo of 100 titles without altering the other locale, and rejects a Find and Replace result that would erase only the last selected title without changing earlier quests.

### Scope of the earlier run

That run did not cover two real connected players in a shared FTB team, leaving/joining/replacing that team while the book is open, high-latency reconnects, Quest Enhance and other editor addons, custom third-party reward types, long-session profiling in a large existing book, and the final JARs in a separate launcher instance. The server tests simulate separate team progress objects and invoke the real permission gate; they do not replace that multiplayer matrix.
