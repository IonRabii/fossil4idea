# Fossil Integration for IntelliJ IDEA

A plugin that provides [Fossil SCM](https://www.fossil-scm.org/) integration for JetBrains IDEs.

## About This Fork

This repository is a fork of the original [fossil4idea](https://github.com/irengrig/fossil4idea) plugin.

### Scope & Goals

The primary goal of this fork is **maintenance and compatibility** with modern IntelliJ Platform versions (2025.x and beyond). The original plugin was developed for older IDE versions and required updates to work with the current IntelliJ Platform APIs.

**What this fork provides:**
- Compatibility with IntelliJ IDEA 2025.1+ (build 250+)
- Updated deprecated APIs to modern equivalents
- Gradle-based build system using IntelliJ Platform Gradle Plugin 2.x
- Standard project structure following current plugin development best practices

## Features

- Local changes tracking
- Commit and push
- Update (pull + checkout)
- File history
- File annotation (blame)
- Show diff
- Run Fossil web UI
- Checkout (clone + open)
- Clone repository
- Open repository
- Create repository

## Requirements

- IntelliJ IDEA 2025.1 or later (build 250+)
- Fossil SCM installed and available in PATH

## Building

```bash
./gradlew buildPlugin
```

The plugin artifact will be created in `build/distributions/`.

## Installation

1. Build the plugin or download from releases
2. In IntelliJ IDEA: Settings → Plugins → ⚙️ → Install Plugin from Disk...
3. Select the built `.zip` file

## Acknowledgments

**Special thanks to [Irina Chernushina](https://github.com/irengrig)** for the original implementation of this plugin. Her work made Fossil SCM integration possible for IntelliJ-based IDEs. This fork builds upon that foundation to ensure continued compatibility with modern IDE versions.

## License

This project maintains the same license as the original fossil4idea plugin.

## Links

- [Original Repository](https://github.com/irengrig/fossil4idea)
- [Fossil SCM](https://www.fossil-scm.org/)
- [IntelliJ Platform SDK](https://plugins.jetbrains.com/docs/intellij/welcome.html)
