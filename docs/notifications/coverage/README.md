# Toki notification API tracker

[Android SDK 37.2](platform.md) · [AndroidX Core 1.17.0](androidx.md) · [Toki public API](../public-api.md)

Start with the work queue. Open either inventory to see the exact members, their coverage and the associated work item.

## Coverage

Use **tracked direct or partial** to follow Toki's API coverage. The tracked denominator excludes External and Reference entries. Interop and Pending entries remain in the denominator.

| Surface | Direct (all entries) | Direct or partial (all entries) | Tracked entries | Tracked direct | Tracked direct or partial |
| --- | ---: | ---: | ---: | ---: | ---: |
| Platform | 13.3% | 14.5% | 564 | 33.0% | 36.0% |
| AndroidX | 26.7% | 28.8% | 473 | 40.4% | 43.6% |
| Total | 17.8% | 19.3% | 1,037 | 36.4% | 39.4% |

### Inventory counts

| Surface | Types | Entries | Implemented | Partial | Interop | Pending | External | Reference |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Platform | 66 | 1401 | 186 | 17 | 346 | 15 | 275 | 562 |
| AndroidX | 40 | 716 | 191 | 15 | 264 | 3 | 13 | 230 |

Counts include types, declared members and historical SDK entries. Framework and AndroidX rows can describe the same capability.

- **Implemented** means the operation has a Toki entry point or model property.
- **Partial** means Toki covers part of the signature's behavior or exposes it indirectly.
- **Interop** means callers can use the existing Android or AndroidX types and Toki's native submission or conversion APIs.
- **Pending** identifies a missing publisher or settings operation.
- **External** identifies an integration that uses a separate Android component, authority or platform API.
- **Reference** covers constants, deprecated or removed signatures and object infrastructure.

## Work queue

P1 is the next iteration, P2 follows and P3 covers specialized integrations. S is a small mapping or query, M is a focused compatibility and sample pass, and L needs a separate contract or lifecycle tests.

<a id="channel-pruning"></a>
### Delete unlisted channels

**P2 · M** · 0 platform entries · 1 AndroidX entries

Define the retained channel and conversation IDs before deleting channels managed by other code in the same app.

<a id="actions"></a>
### Advanced action presentation

**P2 · M** · 12 platform entries · 12 AndroidX entries

Cover newer platform emphasis and visual style hints and action extenders.

<a id="replies"></a>
### Typed reply commands

**P2 · L** · 5 platform entries · 5 AndroidX entries

Define a receiver contract for typed commands and verify delivery after process recreation.

<a id="conversation"></a>
### Conversation metadata

**P2 · M** · 5 platform entries · 6 AndroidX entries

Support notification-level people and shortcut or locus metadata independently of bubbles.

<a id="bubbles"></a>
### Bubble targets and options

**P2 · M** · 10 platform entries · 7 AndroidX entries

Model shortcut-only and explicit activity targets, dismissal, resource height and platform suppression on supported devices.

<a id="app"></a>
### App notification settings

**P2 · S** · 5 platform entries · 3 AndroidX entries

Expose enablement, importance and suspended state. Define app-wide cancellation separately because it affects posts from other code in the app.

<a id="settings"></a>
### Notification settings destinations

**P2 · S** · 6 platform entries · 0 AndroidX entries

The sample opens app and channel settings with a system app details fallback. Revisit library helpers when a consumer needs them.

<a id="expanded-progress"></a>
### Segmented progress and promotion

**P2 · M** · 44 platform entries · 37 AndroidX entries

Provide a basic progress fallback and keep a promotion request separate from eligibility.

<a id="observation"></a>
### Posting settings change signals

**P2 · M** · 6 platform entries · 0 AndroidX entries

Read a fresh snapshot on block-state broadcasts. Refresh other channel fields on return from Settings.

<a id="fullscreen"></a>
### Full-screen requests

**P3 · M** · 3 platform entries · 1 AndroidX entries

Define the activity target, authorization checks and ordinary fallback behavior.

<a id="media"></a>
### Media and call notifications

**P3 · L** · 16 platform entries · 12 AndroidX entries

Integrate with MediaSession and Telecom and let Android evaluate posting exemptions.

<a id="extensions"></a>
### Specialized presentation

**P3 · L** · 141 platform entries · 74 AndroidX entries

RemoteViews, device extenders, bridged notifications and metric styles.

<a id="delegation"></a>
### Delegated publishing

**P3 · L** · 5 platform entries · 0 AndroidX entries

Model the package explicitly for delegated post and cancellation and test authorization.

<a id="listener"></a>
### Listener and ranking integration

**P3 · L** · 73 platform entries · 1 AndroidX entries

The optional toki-listener module exposes live active notifications. Ranking and assistant operations remain available through Android.

<a id="zen"></a>
### Do Not Disturb and automatic rules

**P3 · L** · 135 platform entries · 1 AndroidX entries

Policy access, interruption filters, automatic rules and target SDK behavior form one integration.

<a id="foreground"></a>
### Foreground-service notifications

**P3 · L** · 57 platform entries · 9 AndroidX entries

Deferred. Android requires an integer notification ID. A string-key API would need stable identity and restart behavior.

## Maintenance

Update `decisions.py` when a Toki API lands or a priority changes, then regenerate the tables. Run the generator with Python 3.10+ and a JDK. Supply the installed platform directory and the pinned Core AAR from Gradle's cache.

```text
python generate.py "/path/to/platforms/android-37.2" "/path/to/core-1.17.0.aar" --javap "/path/to/javap"
```

The [SDK index](../sdk-index.md) groups declarations by introduction level. The [version snapshots](../notification-manager/README.md) provide exact per-version manager diffs.
