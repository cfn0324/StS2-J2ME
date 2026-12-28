"""Audit the shipped PNGs and catalog-to-rig coverage, not just source files."""
import json
import re
import zipfile
from pathlib import Path
from PIL import Image
import io

ROOT=Path(__file__).resolve().parents[1]
manifest=json.loads((ROOT/'res/presentation/actors/manifest.json').read_text())
aliases=dict(re.findall(r'if\("([^"]+)".equals\(key\)\)return "([^"]+)";', (ROOT/'src/sts2/ActorCatalog.java').read_text()))
enemies=json.loads((ROOT/'res/data/enemies.json').read_text(encoding='utf-8'))
with zipfile.ZipFile(ROOT/'StS2.jar') as jar:
    packaged=set(jar.namelist())
    valid=[]; empty=[]; corrupt=[]
    for name in packaged:
        if not name.endswith('.png'):continue
        try:
            image=Image.open(io.BytesIO(jar.read(name))).convert('RGBA')
            image.load()
            if '/actors/' in name and image.getchannel('A').getbbox() is None:empty.append(name)
            if '/actors/' in name and name.endswith('/idle.png') and name not in empty:valid.append(name.split('/')[-2])
        except Exception as exc:corrupt.append(dict(file=name,error=str(exc)))
    mapped=[];missing=[]
    for enemy in enemies:
        key=enemy['id'].lower().replace('-','_');rig=aliases.get(key,key)
        (mapped if rig in valid else missing).append(dict(id=enemy['id'],rig=rig))
    report=dict(jarBytes=(ROOT/'StS2.jar').stat().st_size,rigsBaked=len([r for r in manifest if not r['id'].startswith('main_menu_')]),
        usableIdleRigs=len(valid),enemyRecords=len(enemies),animatedEnemyRecords=len(mapped),fallbackEnemies=missing,
        emptySheets=sorted(empty),corruptPngs=corrupt,
        animationFallbacks=[dict(id=r['id'],states=r['states']) for r in manifest if not r['id'].startswith('main_menu_') and any(r['states'][x]==r['states']['idle'] for x in ('attack','hit','death'))],
        eventIllustrations=len(list((ROOT/'res/presentation/events').glob('*.png'))))
    (ROOT/'tools/qa').mkdir(exist_ok=True)
    (ROOT/'tools/qa/coverage.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
    assert not corrupt,corrupt
    print(json.dumps({k:report[k] for k in ('jarBytes','rigsBaked','usableIdleRigs','enemyRecords','animatedEnemyRecords','eventIllustrations')}))
    print('Fallback IDs:',', '.join(x['id'] for x in missing))
    print('Empty sheets:',len(empty))
