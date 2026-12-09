"""Embed actual simulator captures and native layout fixtures in one review file."""
from pathlib import Path
from base64 import b64encode
from html import escape

root = Path(__file__).resolve().parents[1]
captures = root / "screenshots/iphone-duo"


def figure(name, title, caption, narrow=False):
    data = b64encode((captures / f"{name}.png").read_bytes()).decode()
    return f'''<figure class="{'narrow' if narrow else ''}"><figcaption>
    <h2>{escape(title)}</h2><p>{escape(caption)}</p></figcaption>
    <img alt="{escape(title)}: native Farkle interface" src="data:image/png;base64,{data}"></figure>'''


poses = [
    ("closed", "Closed · a wider keyboard", "The navigation bar ends above the scoring pad. The lower side strip now holds wider scoring keys and actions.", True),
    ("open", "Open · scorebook + turn tray", "Standings and editable recent turns on one side; pending points, visual reference, and score entry on the other.", False),
    ("book", "Book fold · each side has one job", "The system arrangement keeps each pane on its own side of the fold. Same 700 / 1,000 banked and 350 pending.", False),
    ("tabletop", "Tabletop · read above, score below", "The reference yields space to the keyboard. Standings scroll independently; Bank, Farkle, Clear, Other, and the guide remain available.", True),
    ("final-open", "Final round · same controls", "The target-crossing confirmation and final round use the same adaptive entry pane. This capture shows the later final-round state.", False),
]
fixtures = [
    ("tray-wide", "430 × 650 pt", "Native fixture · standard theme text · sample 8,450 banked / 350 pending.", True),
    ("tray-narrow-large", "320 × 650 pt · larger text", "Native fixture · 1.3× theme text · two key columns keep numeric amounts intact.", True),
    ("tray-tabletop-large", "600 × 420 pt · larger text", "Native fixture · 1.3× theme text · input scrolled to the lower keys; Bank and Farkle stay pinned.", False),
]
html = '''<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Farkle · Duo implementation review</title><style>
*{box-sizing:border-box}body{margin:0;background:#f3eddf;color:#2b2721;font:17px/1.5 system-ui,sans-serif}
main{max-width:1440px;margin:auto;padding:36px}header{border-bottom:1px solid #cdbda4;margin-bottom:24px;padding-bottom:24px}
h1{font:clamp(40px,5vw,72px)/1.05 Georgia,serif;margin:12px 0 20px}header p{max-width:800px}.eyebrow{color:#654127;letter-spacing:.15em;text-transform:uppercase;font-size:13px;font-weight:700}
h2{font:28px Georgia,serif;margin:0}p{margin:10px 0;color:#665c50}.poses{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:32px}
figure{margin:0;border-top:1px solid #cdbda4;padding-top:18px}figcaption{min-height:120px}img{display:block;max-width:100%;height:auto;border-radius:16px;margin:auto;background:#faf6eb}
.narrow img{max-height:650px;width:auto;max-width:100%}section{margin-top:42px}summary{cursor:pointer;font-size:24px;padding:12px 0}footer{margin-top:40px;padding-top:16px;border-top:1px solid #cdbda4;font-size:14px}a{color:#664128}
@media(max-width:800px){main{padding:20px}.poses{grid-template-columns:1fr}figcaption{min-height:0;margin-bottom:18px}}
</style><main><header><span class="eyebrow">Farkle · implemented in SwiftUI</span>
<h1>A scorebook that follows the fold.</h1>
<p>The empty lower gutter becomes useful keyboard space. Camera and status areas stay clear; standings and turn entry separate across the inner display.</p>
<p>Actual iOS 27.2 Duo simulator captures below. The first four preserve the same game state. Captures show flat display output; the hardware fold is visible in Device Hub.</p></header><div class="poses">'''
html += "".join(figure(*pose) for pose in poses)
html += '''</div><section><details><summary>Narrow panes and larger text · native fixtures</summary><div class="poses">'''
html += "".join(figure(*fixture) for fixture in fixtures)
html += '''</div></details></section><footer>
<p>Validation: 50 tests passed on the Duo (iOS 27.2) and regular iPhone (iOS 26.5) simulators. Native layout assertions cover intact numeric shortcuts and visible turn actions in wide, narrow, and short panes. Simulator interaction checked banking, custom entry, Undo/Redo, final-round entry and undo, and closed/open/book/tabletop transitions. No physical-device or live viewer-network verification in this pass.</p>
<p>Implementation: <code>ScorebookLayout</code> adapts to division regions, including inactive folds. <code>DuoTurnTray</code> trades optional reference space for input space; short panes scroll entry while keeping the turn actions fixed. The dedicated 350 shortcut and count-up/progress animation remain.</p>
<p>Reference: <a href="https://developer.apple.com/design/human-interface-guidelines/designing-for-iphone-duo">Apple’s Duo design guidance</a>. The existing iPhone and iPad layouts remain the fallback where no display division crosses the app.</p>
</footer></main></html>'''
(root / "docs/iphone-duo-implementation.html").write_text(html)
print("Wrote docs/iphone-duo-implementation.html")
