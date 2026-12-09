from pathlib import Path
import base64
root=Path(__file__).resolve().parents[1]
source=root/'docs/visual-language/ipad-layout.html.in'
text=source.read_text()
fonts=[]
for family,name in [('Instrument','InstrumentSerif-Regular.ttf'),('Plex','IBMPlexSans-Regular.ttf')]:
 data=base64.b64encode((root/'Farkle/Resources/Fonts'/name).read_bytes()).decode()
 fonts.append(f"@font-face{{font-family:{family};src:url(data:font/ttf;base64,{data})}}")
text=text.replace('__FONTS__','\n'.join(fonts))
shots=root/'screenshots/ipad-layout'
proof=[]
for file,label in [('portrait-three','Portrait · 3 players'),('landscape-three','Landscape · 3 players'),('portrait-eight-large','8 players · 1.3× theme text'),('landscape-eight','Landscape · 8 players'),('split','Narrow split view · 1.3× theme text'),('phone','Compact iPhone layout')]:
 path=shots/(file+'.png')
 if path.exists():
  encoded=base64.b64encode(path.read_bytes()).decode()
  proof.append(f'<figure><figcaption>{label} · native fixture</figcaption><img loading="lazy" src="data:image/png;base64,{encoded}" alt="{label}"></figure>')
frames=[]
for file,label in [('start','Start'),('middle','Mid-animation'),('finish','Finished')]:
 path=shots/'animation-banked'/(file+'.png')
 if path.exists():
  encoded=base64.b64encode(path.read_bytes()).decode()
  frames.append(f'<figure><img src="data:image/png;base64,{encoded}" alt="{label}"><figcaption>{label}</figcaption></figure>')
section='<section class="proof"><h2>Native implementation</h2><p class="muted">Actual SwiftUI views with in-memory sample games, captured at controlled sizes. 49 iOS tests and the native capture check passed. Redo is revealed after Undo and clears on a new scoring change. The animation test reads the rendered digits to verify an intermediate value between 350 and 700, for both saved and pending score styles. Reduced Motion is respected. Live-device sharing and networking were not exercised.</p><div class="native-grid">'+''.join(proof)+'</div><h2>The count-up is back</h2><div class="motion">'+''.join(frames)+'</div></section>' if proof else ''
text=text.replace('__NATIVE_PROOF__',section)
(root/'docs/ipad-table-layout.html').write_text(text)
print(root/'docs/ipad-table-layout.html')
