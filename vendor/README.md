# Vendored Elytrium dependencies

These source modules are included locally so the LimboAPI fork can be built without resolving Elytrium artifacts from `maven.elytrium.net`.

| Component | Upstream source | Revision | License |
|---|---|---|---|
| Elytrium Java Commons | https://github.com/Elytrium/java-commons | `17972215b452e9af0cf118986e1a63c419f8a3cc` (1.2.3) | AGPL-3.0-or-later |
| FastPrepareAPI | https://github.com/Elytrium/FastPrepareAPI | `f99faac143fbe5b8a5a5d3e3a8a77f21641dbb11` (1.1.0) | AGPL-3.0-or-later |

The Java sources retain their original copyright and license headers. The complete AGPL-3.0 text is in [LICENSE-AGPL-3.0.txt](LICENSE-AGPL-3.0.txt).

The vendored libraries are built as separate Gradle subprojects, rather than being merged into LimboAPI source modules. This keeps their package and component boundaries intact.
