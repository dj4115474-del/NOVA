from pathlib import Path

manifest = Path("app/src/main/AndroidManifest.xml")
gradle = Path("app/build.gradle.kts")
main = Path("app/src/main/java/com/nova/money/MainActivity.kt")
workflow = Path(".github/workflows/android.yml")
for p in (manifest, gradle, main, workflow):
    if not p.exists():
        raise SystemExit(f"Missing expected project file: {p}")

g = gradle.read_text()
dep = 'implementation("androidx.core:core-splashscreen:1.0.1")'
if dep not in g:
    if "dependencies {" not in g:
        raise SystemExit("Cannot find dependencies block in app/build.gradle.kts")
    g = g.replace("dependencies {", "dependencies {\n    " + dep, 1)
    gradle.write_text(g)

m = main.read_text()
imp = "import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen"
if imp not in m:
    anchor = "import androidx.core.content.ContextCompat"
    if anchor not in m:
        raise SystemExit("Cannot find import anchor in MainActivity.kt")
    m = m.replace(anchor, anchor + "\n" + imp, 1)

if "installSplashScreen()" not in m:
    anchor = "        super.onCreate(savedInstanceState)"
    if anchor not in m:
        raise SystemExit("Cannot find onCreate insertion point")
    m = m.replace(anchor, "        installSplashScreen()\n" + anchor, 1)

image_import = "import androidx.compose.foundation.Image"
if image_import not in m:
    anchor = "import androidx.compose.foundation.background"
    if anchor not in m:
        raise SystemExit("Cannot find Compose foundation import anchor")
    m = m.replace(anchor, image_import + "\n" + anchor, 1)

painter_import = "import androidx.compose.ui.res.painterResource"
if painter_import not in m:
    anchor = "import androidx.compose.ui.text.font.FontWeight"
    if anchor not in m:
        raise SystemExit("Cannot find Compose import anchor")
    m = m.replace(anchor, painter_import + "\n" + anchor, 1)

old_header = '''        Column(Modifier.weight(1f)) {
            Text("NOVA", color = Electric, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(page.label, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }'''
new_header = '''        Image(
            painter = painterResource(id = com.nova.money.R.mipmap.ic_launcher),
            contentDescription = "NOVA logo",
            modifier = Modifier.size(44.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("NOVA", color = Electric, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(page.label, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }'''
if new_header not in m:
    if old_header not in m:
        raise SystemExit("Cannot find expected Header layout")
    m = m.replace(old_header, new_header, 1)

main.write_text(m)
print("Visual patch applied. Review git diff before committing.")
