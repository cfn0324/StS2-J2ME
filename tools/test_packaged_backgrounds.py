"""Check the actual shipped PNG pixels and format, not merely source images."""
import io
import json
import zipfile
from pathlib import Path
from PIL import Image, ImageStat

ROOT=Path(__file__).resolve().parents[1]
report=[]
with zipfile.ZipFile(ROOT/'StS2.jar') as jar:
    for zone in ('overgrowth','hive','glory','underdocks'):
        for rest in ('','-rest'):
            path='res/presentation/rooms/'+zone+rest+'.png'
            source=Image.open(ROOT/path).convert('RGB')
            packed=Image.open(io.BytesIO(jar.read(path)));packed.load()
            assert packed.mode=='RGB',(path,packed.mode)
            assert packed.size==(320,240),(path,packed.size)
            assert source.tobytes()==packed.tobytes(),path+' was quantized'
            colors=len(packed.getcolors(320*240))
            mean=ImageStat.Stat(packed.convert('L')).mean[0]
            assert colors>500 and mean>35,(path,colors,mean)
            report.append(dict(file=path,colors=colors,meanLuma=round(mean,2),lossless=True))
(ROOT/'tools/qa/background-validation.json').write_text(json.dumps(report,indent=2),encoding='utf-8')
print('Packaged backgrounds: 8 opaque full-screen RGB images; source pixels preserved.')
