import pathlib
import shutil
import zipfile

ROOT = pathlib.Path(__file__).parent
BUILD = ROOT / "build"
CLASSES = BUILD / "classes"
RES = ROOT / "src/main/resources"
OUT = BUILD / "libs/madparticle-26.2-2+fabric.1.jar"

# 资源进 classes 目录（排除 NeoForge 元数据）。
for p in RES.rglob("*"):
    if not p.is_file():
        continue
    rel = p.relative_to(RES)
    if rel.parts[:2] == ("META-INF",) and rel.name == "neoforge.mods.toml":
        continue
    dst = CLASSES / rel
    dst.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(p, dst)

# exp4j 直接打进 jar。
with zipfile.ZipFile(ROOT / "libs/exp4j-0.4.8.jar") as z:
    for n in z.namelist():
        if n.endswith("/"):
            continue
        dst = CLASSES / n
        dst.parent.mkdir(parents=True, exist_ok=True)
        dst.write_bytes(z.read(n))

# MixinExtras 是 RenderPipelineBuilderMixin 的运行时依赖，内嵌避免额外安装。
MIXINEXTRAS = ROOT / "libs/mixinextras-fabric-0.5.5.jar"
if not MIXINEXTRAS.exists():
    raise FileNotFoundError(MIXINEXTRAS)
nested = CLASSES / "META-INF/jars/mixinextras-fabric-0.5.5.jar"
nested.parent.mkdir(parents=True, exist_ok=True)
shutil.copy2(MIXINEXTRAS, nested)

OUT.parent.mkdir(parents=True, exist_ok=True)
with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
    for p in CLASSES.rglob("*"):
        if p.is_file():
            z.write(p, p.relative_to(CLASSES).as_posix())

print(OUT)
print("size", OUT.stat().st_size)
