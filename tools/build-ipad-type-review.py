"""Build a portable review from native iPad fixture captures."""
from pathlib import Path
import base64
import json

root = Path(__file__).resolve().parents[1]
shots = root / 'screenshots'
paths = {
    'before-landscape': shots / 'ipad-typography/before-landscape.png',
    'after-landscape': shots / 'ipad-layout/landscape-three.png',
    'before-portrait': shots / 'ipad-typography/before-portrait.png',
    'after-portrait': shots / 'ipad-layout/portrait-three.png',
    'large': shots / 'ipad-layout/portrait-eight-large.png',
    'edit': shots / 'ipad-typography/edit-large.png',
    'final': shots / 'ipad-typography/final-landscape-large.png',
}
data = {key: 'data:image/png;base64,' + base64.b64encode(path.read_bytes()).decode()
        for key, path in paths.items()}
font = base64.b64encode((root / 'Farkle/Resources/Fonts/IBMPlexSans-Regular.ttf').read_bytes()).decode()
html = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Farkle · Readable iPad typography</title><style>
@font-face{font-family:Plex;src:url(data:font/ttf;base64,__FONT__)}
*{box-sizing:border-box}body{margin:0;color:#302b24;background:#f3eddf;font:18px/1.5 Plex,system-ui,sans-serif}main{max-width:1800px;margin:auto;padding:32px}h1{font:48px/1.12 Georgia,serif;margin:12px 0 16px}h2{font-size:24px;margin-top:32px}p{max-width:850px}.muted,figcaption{color:#665c50;font-size:16px}a{color:#5b3a1f}.pair{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:24px}figure{margin:0;min-width:0}figure>img,svg{width:100%;height:auto;border-radius:12px;border:1px solid #d5c9b5;background:#f3eddf}figcaption{margin:8px 0 12px}.detail svg{aspect-ratio:820/100;display:block}.detail figcaption{font-size:18px;font-weight:bold}.tools{display:flex;gap:12px;margin:20px 0;align-items:center}button{font:inherit;color:#5b3a1f;background:#fbf7eb;border:1px solid #c8b99f;padding:8px 16px;border-radius:8px;cursor:pointer}button[aria-pressed=true]{background:#5b3a1f;color:#fff4df}button:focus-visible,a:focus-visible{outline:3px solid #315d4a;outline-offset:3px}.scale{display:flex;flex-wrap:wrap;gap:24px;padding:20px 0;border-block:1px solid #d5c9b5;margin:24px 0}.scale div{min-width:150px}.scale strong{display:block;color:#5b3a1f}.checks{display:grid;grid-template-columns:1fr 1fr;gap:24px}.checks img{display:block;width:100%;height:auto;border:1px solid #d5c9b5;border-radius:12px}.checks .sheet{max-width:600px}.checks figure:last-child{grid-column:1/-1;max-width:1194px}.screens img{cursor:zoom-in}dialog{border:1px solid #c8b99f;border-radius:12px;padding:14px;background:#f3eddf;max-width:96vw;max-height:96vh;overflow:auto}dialog img{display:block;max-width:none}dialog button{position:sticky;top:0;float:right}dialog::backdrop{background:#211b16bb}@media(max-width:1000px){main{padding:20px}.pair,.checks{grid-template-columns:1fr}.checks figure:last-child{grid-column:auto}h1{font-size:38px}}
</style><main><a href="ipad-table-layout.html">iPad layout study</a><h1>Readable at the table.</h1><p>The edit control now sits beside the turn amount. Time belongs beneath the player's name, with enough size and contrast to read comfortably.</p>
<div class="pair detail"><figure><figcaption>Before · 10 pt time beside 26 pt icon</figcaption><svg viewBox="0 390 820 100" role="img" aria-label="Previous native recent turn row"><image data-shot="before-landscape" width="1194" height="834"/></svg></figure><figure><figcaption>Updated · 16 pt time, 20 pt name, 24 pt amount</figcaption><svg viewBox="0 390 820 100" role="img" aria-label="Updated native recent turn row"><image data-shot="after-landscape" width="1194" height="834"/></svg></figure></div>
<div class="scale"><div><strong>16 pt</strong>Time and reference labels</div><div><strong>18 pt</strong>Section headings</div><div><strong>20 pt</strong>Names and controls</div><div><strong>24 pt</strong>Recent turn amounts</div><div><strong>26 pt / 44 pt</strong>Edit icon / touch target</div></div>
<h2>The whole table</h2><p class="muted">Native SwiftUI captures with equivalent in-memory sample games. Click a screen to inspect it at its original size.</p><div class="tools"><button aria-pressed="true" data-layout="landscape">Landscape</button><button aria-pressed="false" data-layout="portrait">Portrait</button></div><div class="pair screens"><figure><figcaption>Before</figcaption><img id="before" data-shot="before-landscape" alt="Previous iPad layout"></figure><figure><figcaption>Updated</figcaption><img id="after" data-shot="after-landscape" alt="Updated iPad layout"></figure></div>
<h2>Consistency beyond this row</h2><p>Round and target information, Players, Clear, Scoring Dice, reference values, final-round guidance, and the score correction sheet use larger tablet sizes. The scoring pad, dedicated 350, and single-line numeric amounts remain available.</p><div class="checks screens"><figure><figcaption>8 players · 1.3× theme text · scrollable standings and history</figcaption><img data-shot="large" alt="Eight players with enlarged theme text"></figure><figure class="sheet"><figcaption>Correction sheet · 1.3× theme text</figcaption><img data-shot="edit" alt="Larger iPad score correction sheet"></figure><figure><figcaption>Final round · 1.3× theme text</figcaption><img data-shot="final" alt="Larger iPad final round guidance"></figure></div><p class="muted">Verified with native fixture renders in portrait, landscape, narrow split view, and 1.3× theme text. These are sample-game captures; they do not represent physical-device or international comprehension testing.</p></main><dialog><button id="close">Close</button><img alt="Original size native capture"></dialog><script>
const shots=__SHOTS__;document.querySelectorAll('[data-shot]').forEach(n=>{if(n.tagName.toLowerCase()==='image')n.setAttribute('href',shots[n.dataset.shot]);else n.src=shots[n.dataset.shot]});document.querySelectorAll('[data-layout]').forEach(b=>b.onclick=()=>{document.querySelectorAll('[data-layout]').forEach(x=>x.setAttribute('aria-pressed',String(x===b)));for(const id of ['before','after'])document.getElementById(id).src=shots[id+'-'+b.dataset.layout]});const dialog=document.querySelector('dialog');document.querySelectorAll('.screens img').forEach(n=>n.onclick=()=>{dialog.querySelector('img').src=n.src;dialog.showModal()});document.getElementById('close').onclick=()=>dialog.close();dialog.onclick=e=>{if(e.target===dialog)dialog.close()};
</script></html>'''
html = html.replace('__FONT__', font).replace('__SHOTS__', json.dumps(data))
output = root / 'docs/ipad-typography-review.html'
output.write_text(html)
print(output)
