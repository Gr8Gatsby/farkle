"""Embed native Android captures in a portable tablet usability comparison."""
from base64 import b64encode
from html import escape
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CAPTURES = ROOT / 'screenshots/android-tablet-fix'


def figure(path, title, caption):
    source = CAPTURES / path
    mime = 'png' if source.suffix == '.png' else 'jpeg'
    encoded = b64encode(source.read_bytes()).decode()
    return f'''<figure><figcaption><h3>{escape(title)}</h3><p>{escape(caption)}</p></figcaption>
<button class="capture" aria-label="Enlarge {escape(title)}"><img alt="{escape(title)} — native Android capture" src="data:image/{mime};base64,{encoded}"></button></figure>'''


page = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Farkle · The whole table, the whole win</title><style>
*{box-sizing:border-box}body{margin:0;background:#f3eddf;color:#2b2721;font:17px/1.5 system-ui,sans-serif}main{max-width:1500px;margin:auto;padding:36px}header{max-width:1000px;padding-bottom:24px}.eyebrow{letter-spacing:.14em;text-transform:uppercase;color:#654127;font-size:13px;font-weight:700}h1{font:clamp(40px,5vw,72px)/1.05 Georgia,serif;margin:18px 0}h2{font:36px/1.15 Georgia,serif;margin:0 0 14px}h3{font:26px Georgia,serif;margin:0}p{color:#665c50;margin:10px 0 20px}section{border-top:1px solid #cdbda4;padding:30px 0}.pair{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:28px}figure{margin:0}figcaption{min-height:110px}.capture{display:block;width:100%;padding:0;border:0;background:transparent;cursor:zoom-in}img{display:block;width:100%;height:auto;border-radius:16px}details{margin-top:24px}summary{cursor:pointer;font-size:24px;margin-bottom:24px}footer{padding:24px 0;font-size:14px}dialog{max-width:96vw;max-height:96vh;background:#f3eddf;border:1px solid #cdbda4;border-radius:16px;padding:16px}dialog::backdrop{background:#17140ee6}dialog img{max-width:90vw;max-height:83vh;width:auto}dialog button{font:inherit;background:#654127;color:white;padding:8px 16px;border:0;border-radius:8px;margin-bottom:12px}button:focus-visible,summary:focus-visible{outline:3px solid #2d6b51;outline-offset:4px}@media(max-width:800px){main{padding:20px}.pair{grid-template-columns:1fr}figcaption{min-height:0;margin-bottom:16px}}
</style><main><header><span class="eyebrow">Farkle · Android · implemented</span><h1>The whole table.<br>The whole win.</h1><p>Use the width to keep the people and the outcome in view. Native app captures show the changes below; tap an image to enlarge it.</p></header>
<section><h2>01 / Every player stays in view</h2><p>Flat foldables now put the scorebook beside the scoring pad. Portrait tablets use a two-column score grid, falling back to readable rows when the available height is tight.</p><div class="pair">'''
page += figure('live-before.png', 'Before · one player dominates', 'Actual user game on the open foldable: 1,300 and 1,400 banked; the bottom dock obscures the remaining table.')
page += figure('live-after.png', 'After · both players and the pad', 'Actual same game after the layout fix. The saved game was verified unchanged; both players and the scoring controls are visible.')
page += '</div></section><section><h2>02 / See the win without scrolling</h2><p>The winner and winning score stay in view. On wide displays, final standings sit beside the celebration. Share the win and Rematch share the bottom row.</p><div class="pair">'
page += figure('win-live-before.png', 'Before · the standings fall below the fold', 'Actual completed user game: 11,100 and 11,050. The large crest and stacked actions consume the screen.')
page += figure('fixtures/tablet-visibility/medium-win-2.jpg', 'After · the result in one view', 'Native two-player fixture at 840 × 700 dp, with the same final scores. Winner, both standings, correction, Share, and Rematch fit together.')
page += '</div></section><section><h2>More players. Larger text.</h2><p>Four-player native fixtures at 1.3× system text. Long names can wrap; numeric amounts remain intact. Unusually long standings retain their own scrolling area while the winner and actions stay visible.</p>'
for label, title, dimensions in [('medium-large', 'Open foldable', '840 × 700 dp'), ('portrait-large', 'Portrait tablet', '834 × 1194 dp'), ('wide-large', 'Wide tablet', '1280 × 800 dp')]:
    page += f'<details{" open" if label == "medium-large" else ""}><summary>{title} · {dimensions} · 1.3× text</summary><div class="pair">'
    page += figure(f'fixtures/tablet-visibility/{label}-4.jpg', 'At the table · four players', 'Native fixture. All four names and scores are checked for full visibility before any scrolling; 350 remains a dedicated key.')
    page += figure(f'fixtures/tablet-visibility/{label}-win-4.jpg', 'The win · all four final scores', 'Native fixture. The winner, complete four-player standings, and both actions are checked for full visibility without scrolling.')
    page += '</div></details>'
page += '''</section><footer><p>Validation: 43 unit tests and the full nine-test Android UI suite passed. The two new visibility tests also passed at seven viewport/text profiles: 840 × 700 at 1.0× and 1.3×; 834 × 1194 at 1.0× and 1.3×; 1280 × 800 at 1.3×; 600 × 900 at 1.3×; and 393 × 852 at 1.0×. A separate wide-tablet control check passed with 1.3× text.</p><p>Checks cover complete player-row bounds, banking 350, Undo/Redo, winner and action bounds, Rematch, and the existing scoring, guide, correction, and fold-aware journeys. Screenshots are emulator output; physical hardware and live viewer networking were not exercised. The two-player win after-image is an isolated native fixture, not a replay of the saved user game.</p><p>The self-contained document embeds every screenshot. Its static comparisons remain visible with JavaScript disabled.</p></footer></main><dialog id="zoom"><button type="button">Close</button><img alt="Enlarged native app capture"></dialog><script>
const zoom=document.querySelector('#zoom');document.querySelectorAll('.capture').forEach(button=>button.addEventListener('click',()=>{const source=button.querySelector('img'),image=zoom.querySelector('img');image.src=source.src;image.alt=source.alt;zoom.showModal()}));zoom.querySelector('button').addEventListener('click',()=>zoom.close());zoom.addEventListener('click',event=>{if(event.target===zoom)zoom.close()});
</script></html>'''
output = ROOT / 'docs/android-tablet-visibility.html'
output.write_text(page)
print(f'Wrote {output.name} ({output.stat().st_size:,} bytes)')
