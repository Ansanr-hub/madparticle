import pathlib
import shutil
import subprocess
import sys

ROOT = pathlib.Path(__file__).parent
MC = pathlib.Path(r"F:/桌面/桌面/.minecraft")
LIBS = MC / "libraries"
BUILD = ROOT / "build"

jars = [str(p).replace("\\", "/") for p in LIBS.rglob("*.jar")]
# 旧 MC jar 会先被 javac 解析，导致 API 差异假错误；排除它们并把 26.2 本体放最前。
jars = [j for j in jars if "/net/minecraft/client/" not in j and "/net/neoforged/minecraft-client" not in j]
jars.insert(0, str(ROOT / "build/minecraft-widened.jar").replace("\\", "/"))
jars += [str(p).replace("\\", "/") for p in (ROOT / "libs/fapi").glob("*.jar")]
jars += [
    str(ROOT / "libs/fabric-api-0.161.0+26.2.jar").replace("\\", "/"),
    str(ROOT / "libs/t88-26.2-1.jar").replace("\\", "/"),
    str(ROOT / "libs/exp4j-0.4.8.jar").replace("\\", "/"),
    r"C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/org.jetbrains/annotations/26.0.2/c7ce3cdeda3d18909368dfe5977332dfad326c6d/annotations-26.0.2.jar",
    r"C:/Users/Administrator/.gradle/caches/modules-2/files-2.1/io.github.llamalad7/mixinextras-fabric/0.5.5/d1055b99c0ab08a8403fe2da3d79ca28e6340a76/mixinextras-fabric-0.5.5.jar",
]
cp = ";".join(jars)
sources = [str(p).replace("\\", "/") for p in (ROOT / "src/main/java").rglob("*.java")]
EXCLUDE = (
    "/cn/ussshenzhou/t88/network/ClientHandlerWrapper.java",
    "/cn/ussshenzhou/t88/networkanalyzer/",
    "/cn/ussshenzhou/t88/analyzer/",
    "/cn/ussshenzhou/t88/modnetwork/",
    "/cn/ussshenzhou/t88/gui/TestScreen.java",
    "/cn/ussshenzhou/t88/config/MultiInstanceConfigHelper.java",
    "/cn/ussshenzhou/t88/util/RawQuad.java",
    "/cn/ussshenzhou/t88/gui/widegt/TItem.java",
    "/cn/ussshenzhou/t88/mixin/",
)
sources = [s for s in sources if not any(x in s for x in EXCLUDE)]
args = ["-nowarn", "-Xmaxerrs", "10000", "-encoding", "UTF-8", "-cp", f'"{cp}"', "-d", "build/classes"] + sources
BUILD.mkdir(exist_ok=True)
if (BUILD / "classes").exists():
    shutil.rmtree(BUILD / "classes")
(BUILD / "classes").mkdir()
(BUILD / "javac.args").write_text("\n".join(args), encoding="utf-8")

result = subprocess.run(["javac", f"@{BUILD / 'javac.args'}"], cwd=ROOT)
sys.exit(result.returncode)
