# Releasing Stoa

This checklist covers the remaining account and repository work required to publish Stoa on
JetBrains Marketplace. The project itself already contains a 40 × 40 SVG icon, English metadata,
Apache-2.0 license text, tests, a Plugin Verifier configuration, and automated CI/release workflows.

## 1. Create the public project home

1. Create a public GitHub repository for Stoa and push this project.
2. Add a valid support email and website to the `<vendor>` element in
   `src/main/resources/META-INF/plugin.xml`. These details must belong to the actual publisher;
   placeholders should never be shipped.
3. Add the public source repository, issue tracker, and this release documentation to the
   Marketplace listing after the first upload.
4. Confirm that the name **Stoa** is still available and does not conflict with a current product or
   trademark. No indexed JetBrains Marketplace listing named Stoa was found on 2026-08-22, but the
   Marketplace form is the authoritative check.

JetBrains requires an original name, a functional vendor website and email, English-first
description text, valid links, and an open-source code link for open-source plugins:
[Marketplace approval guidelines](https://plugins.jetbrains.com/docs/marketplace/jetbrains-marketplace-approval-guidelines.html).

## 2. Create the Marketplace publisher account

1. Sign in to [JetBrains Marketplace](https://plugins.jetbrains.com/).
2. Create or select the Vendor profile that should own Stoa.
3. Accept the JetBrains Marketplace Developer Agreement.
4. Declare the publisher's EEA trader or non-trader status.
5. Use **Apache License 2.0** as the listing license and provide the public source URL. The repository
   `LICENSE` file is the corresponding Developer EULA for this free, open-source release.

JetBrains documents the first-upload flow here:
[Uploading a new plugin](https://plugins.jetbrains.com/docs/marketplace/uploading-a-new-plugin.html).

## 3. Prepare signing and publishing secrets

Generate the private key and certificate chain according to JetBrains' current
[plugin-signing guide](https://plugins.jetbrains.com/docs/intellij/plugin-signing.html). Store the
private material only in GitHub Actions secrets, never in the repository or workflow YAML.

Create these repository secrets:

| Secret | Content |
| --- | --- |
| `CERTIFICATE_CHAIN` | PEM certificate chain used to sign the plugin |
| `PRIVATE_KEY` | PEM private key corresponding to the certificate |
| `PRIVATE_KEY_PASSWORD` | Password for the encrypted private key |
| `PUBLISH_TOKEN` | JetBrains Marketplace permanent token from **Profile → My Tokens** |

GitHub preserves multiline secrets; paste the complete PEM values including their BEGIN/END lines.
Limit repository administration and Actions-secret access to trusted maintainers.

## 4. Validate the release locally

Update the version in `build.gradle.kts`, update `CHANGELOG.md` and `changeNotes`, then run:

```shell
./gradlew clean test buildPlugin verifyPlugin verifyPluginProjectConfiguration
```

Install the resulting ZIP from `build/distributions/` into a fresh instance of every supported IDE
before publishing. JetBrains explicitly recommends testing the distribution from disk and requires
Plugin Verifier compatibility checks for each upload.

For 1.0.0, the expected unsigned artifact is:

```text
build/distributions/Stoa-1.0.0.zip
```

## 5. Make the first upload manually

JetBrains requires the plugin to be uploaded manually at least once before Gradle can publish later
versions automatically. Upload the ZIP, select the correct Vendor profile, set the Apache-2.0
license and public source URL, and choose only relevant tags.

Recommended listing assets:

- the bundled `pluginIcon.svg` (already 40 × 40 and different from JetBrains product logos);
- at least one clean screenshot of the settings page and a three-pane editor layout, ideally
  1200 × 760 or larger;
- a concise getting-started section: install Stoa, create horizontal editor splits, then configure
  **Settings → Appearance & Behavior → Stoa**.

Every new plugin and update is reviewed by JetBrains before it becomes publicly available.

## 6. Publish later versions through GitHub Actions

1. Increase `version` in `build.gradle.kts` and update release notes.
2. Merge only after the CI workflow is green.
3. Create and push a matching version tag, for example `v1.0.1`.
4. Approve the protected GitHub release environment if one is configured.
5. Confirm the signed artifact and Marketplace publish job succeed.
6. Check the uploaded version in Marketplace and complete any review feedback from JetBrains.

JetBrains documents Gradle publishing, token handling, version uniqueness, and the first-manual-upload
requirement in [Publishing a Plugin](https://plugins.jetbrains.com/docs/intellij/publishing-plugin.html).

## Final pre-publication checklist

- [ ] Real vendor email and website added to `plugin.xml`
- [ ] Public source and issue-tracker URLs exist and are reachable
- [ ] Stoa name and branding checked for current Marketplace/trademark conflicts
- [ ] Marketplace agreement accepted and EEA trader status declared
- [ ] Apache-2.0 selected and public source URL supplied
- [ ] Four GitHub Actions secrets configured
- [ ] Local tests, build, project validation, and Plugin Verifier are green
- [ ] ZIP tested in a fresh supported IDE
- [ ] Marketplace description, changelog, icon, screenshot, and tags reviewed
- [ ] First release uploaded manually; later versions use version tags

The license choice is a practical open-source default with an explicit patent grant; it is not
individual legal advice.
