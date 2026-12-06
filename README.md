# MonoCreate Aeronautica Enchantments — staged candidate

Local candidate only; not installed, published or runtime-accepted.
Production Java and runtime payload preserve the reviewed monocreate-aeronautica-enchantments-1.0.1 stage.
This source uses editable resource files, including formerly generated local metadata
and policy outputs. It does not need private audit snapshots or an instance layout.

## Offline build

Use Python 3.11+ and JDK 21+ (`javac`, `java`, `javap` on PATH; `--release 21`).
Independently provision Minecraft 1.21.1 / NeoForge 21.1.265 named patched client
libraries using their supported tooling and applicable terms. Official NeoForge:
https://neoforged.net/ . Provision the exact official mods identified by filename
and SHA-256 in BUILD-DEPENDENCIES.json through their official project downloads.
No dependency bytes, credentials, downloader or launcher is included. The lock is
the tested external classpath, not a minimal dependency set; do not loosen pins.
Preserve library-relative paths from the lock and place named mod JARs in a separate
directory. Dependency identifiers/hashes are measurements, not copying permission.

```text
python -B -m unittest discover -s . -p "test_*.py" -v
python -B build.py --libraries /path/to/libraries --mods /path/to/dependencies --output /path/to/stage
```

On Windows use quoted Windows paths. Build writes only to the explicit output
directory (default: source/build). It freshly compiles allowlisted Java, runs the
listed offline Java tests/bytecode checks, and creates a JAR plus matching source
ZIP. SOURCE-MANIFEST.json is the exact source/resource/test boundary. Resource
hashes intentionally require review when editable resource inputs are changed.
Test/build logs are not release payload. There is no installer or network action.

## Scope and release gates

Retain LICENSE and every scoped provenance/third-party notice in this source and
the JAR; local MIT does not relicense dependency mods or their resources. Pair the
JAR with this exact preferred source ZIP and equivalent-access source links when
a destination is approved. Repository names, public destinations and links are not
yet approved. Packaging instructions/tests added locally with AI assistance under
the local LICENSE; existing scoped notices continue to govern resource bodies.

Keep existing gameplay controls, compatibility pins and user settings. Do not
replace whole configs, reset saved plans or relax restrictions on failure.
Offline tests do not prove Mixin application, registry/codec loading, actual
generation, reload/restart behavior, C2ME safety or integrated/dedicated acceptance.
Those checks, installation and any publication require separate explicit scope.

## Canonical packaging

Canonical build stem: `monocreate-aeronautica-enchantments-1.0.1`. Display/packaging only; runtime IDs,
namespaces, dependency pins, saved data and gameplay are preserved.
Output must be empty; both binary/data downloads and matching source
must retain all scoped licenses/notices. PACKAGING-PROVENANCE.json records
parent hashes. Historical export records describe parents, not current hashes.
Source-only build/test instructions above use external dependencies only.
No publication, installation or runtime acceptance is implied.
