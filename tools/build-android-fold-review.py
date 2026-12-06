"""Self-contained review of actual Android foldable emulator captures."""
from pathlib import Path
from base64 import b64encode
from html import escape

root = Path(__file__).resolve().parents[1]
captures = root / "screenshots/android-fold"


def figure(path, title, caption, narrow=False):
    data = b64encode((captures / path).read_bytes()).decode()
    return f'''<figure class="{'narrow' if narrow else ''}"><figcaption><h3>{escape(title)}</h3>
    <p>{escape(caption)}</p></figcaption><button class="capture" aria-label="Enlarge {escape(title)}">
    <img alt="{escape(title)} — native Android app capture" src="data:image/jpeg;base64,{data}"></button></figure>'''


html = '''<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>Farkle · Android foldable implementation</title><style>
*{box-sizing:border-box}body{margin:0;background:#f3eddf;color:#2b2721;font:17px/1.5 system-ui,sans-serif}
main{max-width:1540px;padding:36px;margin:auto}header{border-bottom:1px solid #cdbda4;padding-bottom:24px}.eyebrow{letter-spacing:.14em;font-size:13px;font-weight:700;text-transform:uppercase;color:#654127}
h1{font:clamp(40px,5vw,72px)/1.05 Georgia,serif;margin:16px 0 20px}h2{font:36px Georgia,serif;margin:0 0 16px}h3{font:26px Georgia,serif;margin:0}p{color:#665c50;margin:8px 0 16px}header p{max-width:850px}
section{padding:30px 0;border-bottom:1px solid #cdbda4}.grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:30px}figure{margin:0}figcaption{min-height:100px}.capture{display:block;width:100%;border:0;padding:0;background:transparent;cursor:zoom-in}img{display:block;max-width:100%;height:auto;margin:auto;border-radius:14px}.narrow img{max-height:680px;width:auto}
summary{cursor:pointer;font-size:24px;margin:8px 0 24px}details+details{margin-top:30px}footer{padding:24px 0;font-size:14px}a{color:#654127}dialog{max-width:96vw;max-height:96vh;border:1px solid #cdbda4;background:#f3eddf;padding:16px;border-radius:14px}dialog::backdrop{background:#17140ee6}dialog img{max-height:83vh;max-width:90vw;width:auto}dialog button{font:inherit;padding:8px 16px;margin-bottom:12px;background:#654127;color:#fff;border:0;border-radius:8px}button:focus-visible,summary:focus-visible{outline:3px solid #2d6b51;outline-offset:4px}
@media(max-width:800px){main{padding:20px}.grid{grid-template-columns:1fr}figcaption{min-height:0;margin-bottom:14px}}
</style><main><header><span class="eyebrow">Farkle · Android · implemented</span>
<h1>A scorebook on one side.<br>A turn tray on the other.</h1>
<p>The Android app now follows the hinge in book and tabletop poses. Larger scoring controls use the available pane; short panes keep Bank and Farkle fixed while entry scrolls.</p>
<p>Actual API 35 Pixel Fold emulator captures, using clearly identified sample games. Tap any image to enlarge it. The captures show flat display output; the hinge is respected by the app layout.</p></header>
<section><h2>Same state, before and after</h2><p>The table pair has the same three players, 1,900 / 700 / 1,000 banked, and 350 pending. Each before/after pair uses matching state and the same open inner display size.</p>'''
for screen, title in [("play", "At the table"), ("final", "Final round")]:
    html += f'<details open><summary>{title}</summary><div class="grid">'
    html += figure(f"before/fold-before/{screen}.jpg", "Before · bottom dock across the display", "Original Android tablet composition; no hinge-aware separation.")
    html += figure(f"after/open/{screen}.jpg", "After · scorebook + turn tray", "The same state with a dedicated entry pane and independent score context.")
    html += "</div></details>"
html += '</section><section><h2>One game across poses</h2><div class="grid">'
for path, title, caption, narrow in [
    ("after/closed/play.jpg", "Closed · familiar scoring dock", "All quick values, including 350, fit above Bank and Farkle. The dock uses 12 dp side padding.", True),
    ("after/book/play.jpg", "Book · each side has one job", "Actual half-open emulator posture. The hinge separates standings and turn entry.", False),
    ("after/tabletop/play.jpg", "Tabletop · read above, score below", "The short-pane heading removes redundant copy so the normal-size keys fit. The guide remains one tap away.", True),
    ("after/open/eight.jpg", "Eight players · independent scrolling", "Crowded sample game. The scorebook scrolls without moving the scoring pad.", False),
]:
    html += figure(path, title, caption, narrow)
html += '</div></section><section><h2>More useful space around the pad</h2><div class="grid">'
html += figure("after/camera-large/play.jpg", "Closed landscape · side camera cutout", "1.3× system text and an Android simulated side camera cutout. Only rows crossing the cutout reserve its strip; lower keys and turn actions use the clear width.")
html += figure("after/tabletop-large/play.jpg", "Tabletop · enlarged system text", "1.3× system text. Input can scroll in the shorter pane; the two turn actions remain fixed.", True)
html += '''</div></section><footer>
<p>Preserved: dedicated 350 shortcut; banked versus pending values; opening minimum; Clear; Other/custom amount; full scoring guide; editable turn history; Undo/conditional Redo; player controls; viewer controls; final round and completion. Existing count-up and progress animation remain in use.</p>
<p>Validation: 43 unit tests passed, plus seven Android UI tests covering WindowManager posture updates, an off-center opaque hinge, RTL pane order, intact amounts at enlarged text sizes, banking, Undo/Redo, custom entry across posture changes, final-round transitions, score corrections, guide access, and viewer room entry. Existing scoring/correction journeys also passed on the closed outer display with 1.3× system text.</p>
<p>Native captures use actual emulator fold states and Android's cutout emulation. The hinge geometry/RTL tests inject WindowManager features through its testing library. Physical foldable hardware, expanded translations, TalkBack exploration, and a live viewer network were not exercised in this pass.</p>
<p>Implementation: <code>ui/layout/ScorebookLayout.kt</code> partitions at the reported hinge bounds in window coordinates. A single WindowManager subscription stays alive through final-round transitions. <code>PendingTurnCard.kt</code> measures the key labels before choosing four or two columns; cutout clearance is applied per region instead of reserving an entire keyboard gutter.</p>
<p>Android reference: <a href="https://developer.android.com/develop/adaptive-apps/guides/foldables/make-your-app-fold-aware">Make your app fold aware</a>. Debug APK: <code>android/app/build/outputs/apk/debug/app-debug.apk</code>.</p>
</footer></main><dialog id="zoom"><button type="button">Close</button><img alt="Enlarged native app capture"></dialog>
<script>const zoom=document.querySelector('#zoom');document.querySelectorAll('.capture').forEach(button=>button.addEventListener('click',()=>{const source=button.querySelector('img'),image=zoom.querySelector('img');image.src=source.src;image.alt=source.alt;zoom.showModal()}));zoom.querySelector('button').addEventListener('click',()=>zoom.close());zoom.addEventListener('click',event=>{if(event.target===zoom)zoom.close()});</script></html>'''
(root / "docs/android-foldable-review.html").write_text(html)
print("Wrote docs/android-foldable-review.html")
