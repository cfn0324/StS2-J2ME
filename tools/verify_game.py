"""Compile and verify with reliable exit codes and UTF-8 logs on Windows."""
import os
from pathlib import Path
import subprocess
import sys
import json
import hashlib
import zipfile

ROOT=Path(__file__).resolve().parents[1]
jdk=Path(os.environ.get('JDK_HOME',r'D:\java\jdk'))
qa=ROOT/'tools/qa';qa.mkdir(exist_ok=True)
parts=[]
def run(command):
    result=subprocess.run([str(x) for x in command],cwd=ROOT,stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
    output=result.stdout.decode('utf-8',errors='replace')
    parts.append(output)
    (qa/'final-validation.log').write_text('\n'.join(parts),encoding='utf-8')
    if result.returncode:
        print(output);raise SystemExit(result.returncode)

sources=sorted((ROOT/'src/sts2').glob('*.java'))
sources=[p for p in sources if p.name!='StS2MIDlet.java']
stubs=sorted((ROOT/'tools/harness/javax').rglob('*.java'))
tests=['PresentationRegression','DebugHarness2','VisualHarness','CardReadabilityRegression','BackgroundRegression','CombatVfxRegression','SkillRegression']
packaged='--packaged' in sys.argv
out='tools/harness/packaged' if packaged else 'tools/harness/visual'
java=Path(os.environ.get('JRE8_HOME',r'D:\java\jre8'))/'bin/java.exe' if packaged else jdk/'bin/java.exe'
inputs=['-source','8','-target','8','-cp','StS2.jar'] if packaged else sources
classpath=os.pathsep.join(['StS2.jar',out] if packaged else [out,'StS2.jar'])
run([jdk/'bin/javac.exe','-encoding','UTF-8','-nowarn','-d',out]+inputs+stubs+[ROOT/'tools/harness/sts2'/ (x+'.java') for x in tests])
run([sys.executable,'tools/test_texture_decoder.py'])
run([sys.executable,'tools/test_packaged_backgrounds.py'])
for test in tests:
    run([java,'-Dfile.encoding=UTF-8','-Djava.awt.headless=true','-cp',classpath,'sts2.'+test])
run([sys.executable,'tools/audit_presentation.py'])
log='\n'.join(parts)
version=next(line.split(': ',1)[1] for line in (ROOT/'manifest.mf').read_text().splitlines() if line.startswith('MIDlet-Version:'))
jar = ROOT/'StS2.jar'
jad = dict(line.split(': ', 1) for line in (ROOT/'StS2.jad').read_text(encoding='utf-8').splitlines() if ': ' in line)
assert jad['MIDlet-Version'] == version and int(jad['MIDlet-Jar-Size']) == jar.stat().st_size
with zipfile.ZipFile(jar) as package:
    assert 'MIDlet-Version: '+version in package.read('META-INF/MANIFEST.MF').decode().splitlines()
    assert package.testzip() is None
    classes=[n for n in package.namelist() if n.endswith('.class')]
    assert classes and all(n.startswith('sts2/') and int.from_bytes(package.read(n)[6:8],'big')==48 for n in classes)
summary=dict(version=version,packaged=packaged,jarBytes=jar.stat().st_size,skillChecks=log.count('SKILL PASS '),
    sha256=hashlib.sha256((ROOT/'StS2.jar').read_bytes()).hexdigest(),
    gameplayAssertions=log.count('assert ok:'),presentationChecks=log.count('PASS '),decoderTests=2,
    flowCompleted='ALL DONE' in log,rendered='Visual scenes rendered' in log,
    cards='606 catalog cards: native-font wrapping, scrolling, upgrade preview, inspection safety and paginated selection checked.',
    backgrounds=log.count('BACKGROUND PASS '),vfxChecks=log.count('VFX PASS '),
    emulator='Separate interactive emulator validation; not asserted by this automated runner.')
assert summary['flowCompleted'] and summary['rendered']
(qa/'validation-summary.json').write_text(json.dumps(summary,indent=2),encoding='utf-8')
print(json.dumps(summary))
