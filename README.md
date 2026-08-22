# Stoa

![Stoa icon](src/main/resources/META-INF/pluginIcon.svg)

Stoa gives the IntelliJ editor pane you are working in more horizontal space. Move focus with
the mouse, IntelliJ shortcuts, or IdeaVim and Stoa smoothly rebalances side-by-side splits while
keeping every pane visible.

The name comes from the Greek *stoa*: an open, structured space designed for moving between
places of focus.

## Features

- Focus-driven resizing for any number of horizontal editor splits
- Retargetable animation for fast keyboard navigation
- Native IntelliJ settings with live previews for two, three, and four panes
- Configurable focused-pane weight and transition speed
- No layout changes when there is no horizontal split, including Distraction Free Mode

## Settings

Open **Settings → Appearance & Behavior → Stoa**.

- **Layout** switches the live preview between two, three, and four panes. It does not limit the
  number of panes Stoa supports.
- **Resize the pane I’m working in** enables or disables all resizing.
- **Focused pane** controls the active pane's weight relative to every other pane.
- **Transition** selects Off, Quick, Smooth, or Gentle motion.

## Performance and privacy

Stoa is event-driven. It does no work while focus remains inside the current editor. On an actual
pane change, it inspects only visible editors and IntelliJ's editor splitter tree. The default
160 ms transition uses one coalescing Swing timer on the UI thread and stops immediately afterward.

Stoa:

- does not read or transmit source code;
- does not access the network or project files directly;
- does not collect analytics or telemetry;
- does not start background threads or persistent background tasks;
- removes its focus listener and stops its timer when the project closes.

## Compatibility

Stoa 1.0.0 targets IntelliJ Platform 2025.2 (`since-build 252.25557`). Compatibility is checked
with JetBrains Plugin Verifier before release.

## Build and test

```shell
./gradlew test
./gradlew buildPlugin
./gradlew verifyPlugin
```

The installable ZIP is written to `build/distributions/`.

See [RELEASING.md](RELEASING.md) for the official Marketplace release checklist.

## License

Stoa is available under the [Apache License 2.0](LICENSE).
