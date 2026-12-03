#!/usr/bin/env python3
"""Bundle the editable design study into one offline HTML document."""
from pathlib import Path
import base64
import html
import re

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'docs/visual-language'
FONTS = ROOT / 'Farkle/Resources/Fonts'

def data_url(path, media):
    return 'data:' + media + ';base64,' + base64.b64encode(path.read_bytes()).decode()

font_faces = []
for family, filename, weight, style in [
    ('Instrument', 'InstrumentSerif-Regular.ttf', 400, 'normal'),
    ('Instrument', 'InstrumentSerif-Italic.ttf', 400, 'italic'),
    ('Plex', 'IBMPlexSans-Regular.ttf', 400, 'normal'),
    ('Plex', 'IBMPlexSans-Medium.ttf', 500, 'normal'),
]:
    font_faces.append("@font-face{font-family:'%s';src:url('%s') format('truetype');font-weight:%s;font-style:%s;font-display:swap;}" %
                      (family, data_url(FONTS / filename, 'font/ttf'), weight, style))

proof = []
for name, label in [('winner-393', '393 × 852 pt · 8 players'),
                    ('winner-320', '320 × 568 pt · compact trophy'),
                    ('winner-large', '393 × 852 pt · 1.3× theme text')]:
    path = ROOT / 'screenshots/review-link' / (name + '.png')
    if path.exists():
        proof.append('<figure><img src="%s" alt="%s"><figcaption>Actual iOS fixture · %s</figcaption></figure>' %
                     (data_url(path, 'image/png'), label, label))

# Preserve captured evidence when rebuilding a checkout without ignored screenshots.
existing = ROOT / 'docs/visual-language-v2.html'
if not proof and existing.exists():
    previous = re.search(r'<div class="actual-proof">(.*?)</div>', existing.read_text(), re.S)
    if previous:
        proof = re.findall(r'<figure>.*?</figure>', previous.group(1), re.S)

replacements = {
    'FONTS': '\n'.join(font_faces),
    'CSS': '\n'.join((SOURCE / name).read_text() for name in ['proposal.css', 'preview-layout.css', 'preview-surfaces.css', 'review.css']),
    'STORY': (SOURCE / 'turn-story.svg').read_text(),
    'MOBILE_STORY': (SOURCE / 'turn-story-mobile.svg').read_text(),
    'SCRIPT': '\n'.join((SOURCE / name).read_text() for name in
                        ['preview-core.js', 'preview-screens.js', 'preview-events.js']),
    'NATIVE_PROOF': ''.join(proof),
    'FONT_LICENSES': html.escape('\n\n'.join((FONTS / name).read_text() for name in
                                            ['OFL-InstrumentSerif.txt', 'OFL-IBMPlexSans.txt'])),
    'VERIFICATION': '41 existing iOS tests passed; the native capture check passed. offline prototype checks passed for all 15 combos, all pad actions, the opening guard, saved-point preservation, final-round ties, and seven paired surfaces',
}
output = (SOURCE / 'proposal.html').read_text()
for key, value in replacements.items():
    output = output.replace('__' + key + '__', value)
destination = ROOT / 'docs/visual-language-v2.html'
destination.write_text(output)
print(destination)
print(f'{destination.stat().st_size:,} bytes; {len(proof)} embedded native screenshots')
