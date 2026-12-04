# Toki notification API tracker

[Android SDK 37.2](platform.md) · [AndroidX Core 1.17.0](androidx.md) · [Toki public API](../public-api.md)

Start with the work queue. Open either inventory to see the exact members, their coverage and the associated work item.

## Coverage

Use **tracked direct or partial** to follow Toki's API coverage. The tracked denominator excludes External and Reference entries. Interop and Pending entries remain in the denominator.

| Surface | Direct (all entries) | Direct or partial (all entries) | Tracked entries | Tracked direct | Tracked direct or partial |
| --- | ---: | ---: | ---: | ---: | ---: |
| Platform | 39.3% | 41.0% | 574 | 96.0% | 100.0% |
| AndroidX | 63.5% | 66.2% | 474 | 96.0% | 100.0% |
| Total | 47.5% | 49.5% | 1,048 | 96.0% | 100.0% |

### Inventory counts

| Surface | Types | Entries | Implemented | Partial | Interop | Pending | External | Reference |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Platform | 66 | 1401 | 551 | 23 | 0 | 0 | 265 | 562 |
| AndroidX | 40 | 716 | 455 | 19 | 0 | 0 | 12 | 230 |

Counts include types, declared members and historical SDK entries. Framework and AndroidX rows can describe the same capability.

- **Implemented** means the operation has a Toki entry point or model property.
- **Partial** means Toki covers part of the signature's behavior or exposes it indirectly.
- **Interop** means callers can use the existing Android or AndroidX types and Toki's native submission or conversion APIs.
- **Pending** identifies a missing publisher or settings operation.
- **External** identifies an integration that uses a separate Android component, authority or platform API.
- **Reference** covers constants, deprecated or removed signatures and object infrastructure.

## Work queue

P1 is the next iteration, P2 follows and P3 covers specialized integrations. S is a small mapping or query, M is a focused compatibility and sample pass, and L needs a separate contract or lifecycle tests.

<a id="actions"></a>
### Advanced action presentation

**P2 · M** · 2 platform entries · 2 AndroidX entries

Toki supports API 37 emphasis and visual hints, editable action copies, and app-supplied framework or AndroidX extenders.

<a id="conversation"></a>
### Conversation metadata

**P2 · M** · 0 platform entries · 1 AndroidX entries

Review shortcut objects and the notification builder defaults they supply.

<a id="bubbles"></a>
### Bubble targets and options

**P2 · M** · 0 platform entries · 0 AndroidX entries

Toki supports platform bubble suppression and standalone framework and AndroidX metadata conversions.

<a id="app"></a>
### App notification settings

**P2 · S** · 1 platform entries · 0 AndroidX entries

Toki can query enablement, importance and temporary hiding. App-wide cancellation also affects posts from other code in the app.

<a id="settings"></a>
### Notification settings destinations

**P2 · S** · 6 platform entries · 0 AndroidX entries

The optional toki-extensions module opens app, channel, bubble and all-app notification settings using ActivityProvider.

<a id="expanded-progress"></a>
### Segmented progress and promotion

**P2 · M** · 2 platform entries · 0 AndroidX entries

Toki supports semantic styles on API 37 and the summarized content flag on API 36.1. The optional settings extension opens the app's promotion settings from API 36.

<a id="fullscreen"></a>
### Full-screen requests

**P3 · M** · 2 platform entries · 0 AndroidX entries

Toki attaches an activity target and queries availability. The app owns the permission and settings.

<a id="media"></a>
### Media and call notifications

**P3 · L** · 0 platform entries · 1 AndroidX entries

Toki supports media playback and call presentation. The app owns its media session and Telecom integration.

<a id="extensions"></a>
### Specialized presentation

**P3 · L** · 7 platform entries · 4 AndroidX entries

Toki supports projection targets, bridge metadata, metric styles and custom extenders. Low-level style construction and subclass hooks remain.

<a id="delegation"></a>
### Delegated publishing

**P3 · L** · 5 platform entries · 0 AndroidX entries

Model the package explicitly for delegated post and cancellation and test authorization.

<a id="listener"></a>
### Listener and ranking integration

**P3 · L** · 73 platform entries · 1 AndroidX entries

The optional toki-listener module exposes live active notifications with rank, importance and interruption-filter status. Advanced ranking metadata and assistant operations remain available through Android.

<a id="zen"></a>
### Do Not Disturb and automatic rules

**P3 · L** · 135 platform entries · 1 AndroidX entries

Policy access, interruption filters, automatic rules and target SDK behavior form one integration.

<a id="foreground"></a>
### Foreground-service notifications

**P3 · L** · 57 platform entries · 9 AndroidX entries

Toki publishes foreground notifications for an app-owned service using a persistent string key. The main module's WorkManager integration supplies a distinct notification ID per work request and cleans up terminal requests. Android and WorkManager own service start, stop, and restart behavior.

## Maintenance

Update `decisions.py` when a Toki API lands or a priority changes, then regenerate the tables. Run the generator with Python 3.10+ and a JDK. Supply the installed platform directory and the pinned Core AAR from Gradle's cache.

```text
python generate.py "/path/to/platforms/android-37.2" "/path/to/core-1.17.0.aar" --javap "/path/to/javap"
```

The [SDK index](../sdk-index.md) groups declarations by introduction level. The [version snapshots](../notification-manager/README.md) provide exact per-version manager diffs.
