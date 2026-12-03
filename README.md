# ValkyriaWarps

EssentialsX-backed warp and spawn presentation layer for the Mira Paper server suite.

ValkyriaWarps provides a clean paginated warp GUI and a Mira-owned `/spawn` warmup/cooldown flow while leaving EssentialsX authoritative for warp data and EssentialsSpawn authoritative for the final spawn location.

## Downloads and compatibility

| Server target | Java | Final JAR name | Download |
| --- | --- | --- | --- |
| **Paper 1.18.2** | 17 | `MiraWarps_1.18.2.jar` | [Download 1.18.2 JAR](https://github.com/FiveSOCE/Valkyria-Warps/releases/download/dev-1.18.2/MiraWarps_1.18.2.jar) |
| **Paper 1.21.11–26.3** | Java 21 baseline; Paper 26.3 requires Java 25 | `ValkyriaWarps_1.21.11-26.3.jar` | [Download modern JAR](https://github.com/FiveSOCE/Valkyria-Warps/releases/download/valkyria-modern-1.21.11-26.3/ValkyriaWarps_1.21.11-26.3.jar) |

**Build status:** Modern build passed ([CI run 47097185576](https://github.com/FiveSOCE/Valkyria-Warps/actions/runs/47097185576)), source `f783a15`. Published JAR SHA-256: `0aa81be7aa624b8a4522d4dc830476846b98be3e5d820036a108a7c3accb49aa`. Live integration testing remains outstanding.

**Installation:** Back up plugin data, remove older JAR copies and install only the build matching your server. Never install both builds together.

[Legacy source](https://github.com/FiveSOCE/Valkyria-Warps/tree/compat/1.18.2) · [Modern source](https://github.com/FiveSOCE/Valkyria-Warps) · [All releases](https://github.com/FiveSOCE/Valkyria-Warps/releases)

## Dependencies and compatibility

- **Required:** Matching Paper and Java runtime, and an **EssentialsX** version compatible with your Paper server. The plugin descriptor has the hard dependency `Essentials`.
- **Optional:** EssentialsSpawn (required specifically for `/spawn` and `/setspawn` functionality), MiraCosmetics for teleport visuals, MiraCombatTag for teleport command restrictions.
- **MiraCore:** Not required.
- EssentialsX retains warp locations and named-warp handling. ValkyriaWarps provides the warp selection GUI and its own spawn warmup/cooldown without a duplicate Essentials teleport timer.
- On Paper 1.18.2 use a compatible EssentialsX/EssentialsSpawn pair; newer EssentialsX JARs may not support Java 17.
- Back up `plugins/MiraWarps/` and the Essentials warp/spawn data before switching builds.

## Commands and permission nodes

| Command | Permission | Purpose |
| --- | --- | --- |
| `/mwarps`, `/mwarp` | `mirawarps.use` (everyone) | Open warp GUI |
| `/warp`, `/warps` | Essentials warp access | Open list or use an Essentials warp |
| `/warp <name>` | Essentials warp permission | Direct named warp |
| `/spawn` | `mirawarps.spawn` (everyone) | Teleport to spawn with one warmup |
| `/setspawn` | `mirawarps.setspawn` (OP) | Set EssentialsSpawn destination |

Bypass permissions: `mirawarps.spawn.bypass.warmup` and `mirawarps.spawn.bypass.cooldown` (OP).

## Warp GUI

ValkyriaWarps reads warp names live from EssentialsX and does not maintain a second warp database.

- `/mwarps` opens the GUI
- `/warp` with no warp name routes into the GUI
- `/warps` routes into the GUI
- `/warp <name>` remains direct EssentialsX named-warp behavior
- the GUI expands/paginates as required

Selecting a warp dispatches the Essentials namespaced warp command. Essentials continues to own named-warp permissions, delays, cooldowns and the final teleport.

## Spawn Flow

ValkyriaWarps owns the player-facing `/spawn` flow while EssentialsSpawn remains the final spawn/setspawn backend.

Spawn supports:

- configurable warmup
- configurable cooldown
- movement cancellation
- restart-safe absolute cooldown timestamps
- first-join routing
- optional respawn-at-spawn
- optional Spawn entry in the Warps GUI
- warmup/cooldown bypass permissions

MiraCombatTag's global command lockdown can block `/spawn` before the teleport begins.

## Single Warmup Ownership — v0.1.8

ValkyriaWarps now owns the **single** configured `/spawn` warmup.

After ValkyriaWarps finishes its own warmup and cooldown checks, it teleports directly to the EssentialsSpawn location instead of starting a second Essentials teleport timer. This removes the previous double-warmup behavior.

The final destination remains the configured EssentialsX Spawn location; ValkyriaWarps simply prevents two independent warmup systems from competing.

## MiraCosmetics Integration

ValkyriaWarps does not render its own teleport particles.

When MiraCosmetics is installed:

- teleport warmup presentation begins with the real ValkyriaWarps spawn queue
- cancellation presentation fires if movement cancels the queue
- completion presentation fires only after the actual successful Bukkit/Paper teleport
- player Visual and Audio toggles are respected independently

This keeps ValkyriaWarps responsible for teleport state while MiraCosmetics owns presentation.

## Commands

| Command | Permission | Purpose |
| --- | --- | --- |
| `/mwarps` | `mirawarps.use` | Opens the warp GUI. |
| `/mwarp` | `mirawarps.use` | Alias for `/mwarps`. |
| `/warp` | normal warp access | Opens the GUI when no warp name is provided. |
| `/warps` | normal warp access | Opens the GUI. |
| `/warp <name>` | Essentials permissions | Direct Essentials named warp. |
| `/spawn` | `mirawarps.spawn` | Runs the ValkyriaWarps spawn flow. |
| `/setspawn` | `mirawarps.setspawn` | Uses the EssentialsSpawn backend to set spawn. |

## Spawn Permissions

```text
mirawarps.spawn
mirawarps.setspawn
mirawarps.spawn.bypass.warmup
mirawarps.spawn.bypass.cooldown
```

## Persistence

Spawn cooldown timestamps are stored in:

```text
plugins/MiraWarps/spawn-data.yml
```

## Ownership Model

- **EssentialsX** owns warp definitions and named-warp behavior.
- **EssentialsSpawn** owns the configured spawn location.
- **ValkyriaWarps** owns the GUI and player-facing spawn queue/warmup/cooldown.
- **MiraCosmetics** owns teleport visual/audio presentation.

Keeping these responsibilities separate prevents duplicate timers and duplicate particle/sound effects.

## Migration compatibility

New command `/valkyriawarps` retains aliases `mwarps, mwarp, mirawarps, vwarps`. Legacy `MiraWarps` identity, Java API classes and `mirawarps.*` permissions remain supported. Existing data is copied from `plugins/MiraWarps/` without overwriting destination files. EssentialsX data remains authoritative and untouched. Back up before migration.

## Seasons integration verification (modern build)

Requires explicit configuration of seasonal player warp names and confirmation of classification; protects spawn, resetvault and configured protected warps.

Use only on a disposable staging server until full integration testing passes.
