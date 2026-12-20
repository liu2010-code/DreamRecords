"""Run the packaged-JAR control, fresh-world, replay and upgrade surveys (Java 21)."""
import argparse
import os
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
WRAPPER = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
AREAS = """port dream sunken_port 71 -6 9 9
woods dream withered_woods 84 29 9 9
crypt dream deep_necropolis 87 8 7 4
crypt_east dream deep_necropolis 787 8 7 4
cloud dream cloud -6 -6 13 13
grove dream - 9 58 5 5
snow dream - -59 -71 5 5
sky dream - 86 -49 5 5
abyss dream - 149 63 5 5
vanilla overworld - 45 46 5 5
"""
FRONTIER = """new_port dream sunken_port 1471 -6 9 9
new_woods dream withered_woods 1484 29 9 9
new_crypt dream deep_necropolis 1487 8 7 4
"""


def prepare_driver(project):
    project.mkdir()
    for name in ("build.gradle", "settings.gradle", "gradle.properties"):
        shutil.copyfile(ROOT / name, project / name)
    source = project / "src/main/java/qa/voidstone/VoidstoneSurvey.java"
    source.parent.mkdir(parents=True)
    shutil.copyfile(HERE / source.name, source)
    metadata = project / "src/main/resources/META-INF/neoforge.mods.toml"
    metadata.parent.mkdir(parents=True)
    metadata.write_text('modLoader="javafml"\nloaderVersion="[4,)"\nlicense="CC0"\n'
                        '[[mods]]\nmodId="voidstoneqa"\nversion="1.0"\ndisplayName="Voidstone survey"\n')
    with (project / "build.gradle").open("a", encoding="utf-8") as build:
        build.write("""
dependencies { compileOnly files(providers.gradleProperty('baselineJar').get()) }
neoForge.runs.server {
    gameDirectory = file(providers.gradleProperty('surveyDir').get())
    jvmArgument '-Xmx1700m'
    jvmArgument '-XX:ActiveProcessorCount=2'
    jvmArgument '-Dmax.bg.threads=1'
}
""")


def saved_chunk(world, cx, cz):
    path = world / "dimensions/dreamingofvisitingcoraltrees/citong_dream/region" / f"r.{cx//32}.{cz//32}.mca"
    if not path.exists():
        return False
    with path.open("rb") as region:
        region.seek(4 * (cx % 32 + 32 * (cz % 32)))
        return int.from_bytes(region.read(3), "big") != 0


def run(project, baseline, artifact, folder, seed, old=None):
    folder.mkdir()
    mods = folder / "mods"
    mods.mkdir()
    shutil.copyfile(artifact, mods / artifact.name)
    areas = AREAS
    if old:
        for line in FRONTIER.splitlines():
            x, z, width, depth = map(int, line.split()[3:])
            if any(saved_chunk(old / "world", cx, cz) for cx in range(x, x+width) for cz in range(z, z+depth)):
                raise ValueError(f"upgrade frontier already contains saved chunks: {line}")
        shutil.copytree(old / "world", folder / "world")
        areas += FRONTIER
    (folder / "areas.txt").write_text(areas)
    (folder / "eula.txt").write_text("eula=true\n")
    (folder / "server.properties").write_text(
        f"level-seed={seed}\nserver-ip=127.0.0.1\nserver-port=0\nonline-mode=false\n"
        "max-tick-time=0\nview-distance=3\nsimulation-distance=3\n")
    cmd = [str(WRAPPER), "-p", str(project), "--offline", "--no-configuration-cache", "-Pmod_id=voidstoneqa",
           f"-PbaselineJar={baseline}", f"-PsurveyDir={folder}", "runServer"]
    log = folder / "launch.log"
    with log.open("wb") as stream:
        subprocess.run(cmd, cwd=project, stdout=stream, stderr=subprocess.STDOUT, check=True, timeout=900)
    if (folder / "survey-complete.txt").read_text() != f"seed={seed}":
        raise ValueError(f"server sampled the wrong seed: {folder}")
    created = b"No existing world data, creating new world" in log.read_bytes()
    if created == bool(old):
        raise ValueError(f"unexpected world creation state: {log}")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("baseline", type=Path)
    parser.add_argument("candidate", type=Path)
    parser.add_argument("output", type=Path, help="new output directory")
    args = parser.parse_args()
    baseline, candidate, output = (p.resolve() for p in (args.baseline, args.candidate, args.output))
    output.mkdir(parents=True, exist_ok=False)
    project = output / "driver"
    prepare_driver(project)
    verify = [sys.executable, str(HERE / "verify.py")]
    for seed in (61027, 9001, 43117, -71237):
        old, new = output / f"baseline-{seed}", output / f"candidate-{seed}"
        run(project, baseline, baseline, old, seed)
        run(project, baseline, candidate, new, seed)
        verify.extend(("--pair", str(old), str(new)))
    replay, upgrade = output / "replay-61027", output / "upgrade-61027"
    run(project, baseline, candidate, replay, 61027)
    run(project, baseline, candidate, upgrade, 61027, output / "baseline-61027")
    verify.extend(("--replay", str(output / "candidate-61027"), str(replay),
                   "--upgrade", str(output / "baseline-61027"), str(upgrade)))
    with (output / "verification.json").open("wb") as stream:
        subprocess.run(verify, stdout=stream, check=True)


if __name__ == "__main__":
    main()
