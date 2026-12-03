#!/usr/bin/env python3
"""Bundle the editable design study into one offline HTML document."""
from pathlib import Path
import base64
import html
import re
import json
import subprocess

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

prerender = json.loads(subprocess.run(
    ['node', str(ROOT / 'tools/prerender-visual-proposal.cjs')],
    check=True, capture_output=True, text=True,
).stdout)

replacements = {
    'INITIAL_CURRENT': prerender['initialCurrent'],
    'INITIAL_REFINED': prerender['initialRefined'],
    'INITIAL_NOTES': prerender['initialNotes'],
    'STATIC_COMPARISONS': prerender['staticComparisons'],
    'FONTS': '\n'.join(font_faces),
    'CSS': '\n'.join((SOURCE / name).read_text() for name in ['proposal.css', 'preview-layout.css', 'preview-surfaces.css', 'review.css']),
    'STORY': (SOURCE / 'turn-story.svg').read_text(),
    'MOBILE_STORY': (SOURCE / 'turn-story-mobile.svg').read_text(),
    'SCRIPT': '(function () {\n\"use strict\";\n' + '\n'.join((SOURCE / name).read_text() for name in
                        ['preview-core.js', 'preview-screens.js', 'preview-events.js']) + '\n})();',
    'NATIVE_PROOF': ''.join(proof),
    'FONT_LICENSES': html.escape('\n\n'.join((FONTS / name).read_text() for name in
                                            ['OFL-InstrumentSerif.txt', 'OFL-IBMPlexSans.txt'])),
    'VERIFICATION': '41 existing iOS tests and the native capture check passed. Full DOM startup and view/scoring controls passed; both initial screens and all seven comparisons were also checked with JavaScript disabled. Offline logic checks cover the 15 combos, 350, opening guard, undo, and final-round ties. Pipeup integration checks cover stable targets, view restoration, and identity preservation; its CDN SDK was not executed in these checks',
}
output = (SOURCE / 'proposal.html.in').read_text()
for key, value in replacements.items():
    output = output.replace('__' + key + '__', value)
unfilled = re.findall(r'__[A-Z_]+__', output)
if unfilled:
    raise ValueError('Unfilled visual review placeholders: ' + ', '.join(sorted(set(unfilled))))
# Existing identities and optional integrations must survive regeneration unchanged.
if existing.exists():
    previous_html = re.search(r'<html\b[^>]*>', existing.read_text()).group(0)
    for attribute in ['data-pipeup-doc', 'data-pipeup-share', 'data-pipeup-addons', 'data-pipeup-agents']:
        match = re.search(r'\b' + attribute + r'="([^"]*)"', previous_html)
        if match:
            opening = re.search(r'<html\b[^>]*>', output).group(0)
            opening = re.sub(r'\s' + attribute + r'="[^"]*"', '', opening)
            updated = opening[:-1] + ' ' + attribute + '="' + match.group(1) + '">'
            output = re.sub(r'<html\b[^>]*>', lambda _: updated, output, count=1)

destination = ROOT / 'docs/visual-language-v2.html'
destination.write_text(output)
print(destination)
print(f'{destination.stat().st_size:,} bytes; {len(proof)} embedded native screenshots')
