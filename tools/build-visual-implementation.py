#!/usr/bin/env python3
"""Embed native screenshots in a portable review. Optional Pillow losslessly reduces size."""
from pathlib import Path
import base64
import html
import io
try:
    from PIL import Image
except ImportError:
    Image = None

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'docs/visual-language'
CAPTURES = ROOT / 'screenshots/visual-language'
SURFACES = [('play', 'At the table'), ('guide', 'Guide'), ('setup', 'Setup'), ('learn', 'One turn'),
            ('home', 'Home'), ('viewers', 'Viewers'), ('final-round', 'Final round'), ('finish', 'Winner')]
SIZES = [('phone', 'Phone'), ('narrow', 'Narrow'), ('large', 'Larger text'),
         ('tablet', 'Tablet portrait'), ('landscape', 'Tablet landscape'), ('split', 'iPad split view')]
DEVICES = [
    ('iphone', 'iPhone', 'phone', '393 × 852 pt · 1× theme text'),
    ('android-phone', 'Android', 'phone', '411 × 914 dp · 1× system text'),
    ('iphone-narrow', 'iPhone', 'narrow', '320 × 568 pt · 1× theme text'),
    ('android-narrow', 'Android', 'narrow', '320 × 568 dp · 1× system text'),
    ('iphone-large', 'iPhone', 'large', '393 × 852 pt · 1.3× theme text'),
    ('android-large', 'Android', 'large', '411 × 914 dp · 1.3× system text'),
    ('ipad-portrait', 'iPad', 'tablet', '834 × 1194 pt · 1× theme text'),
    ('android-tablet', 'Android tablet', 'tablet', '800 × 1200 dp · 1× system text'),
    ('ipad-landscape', 'iPad', 'landscape', '1194 × 834 pt · 1× theme text'),
    ('android-tablet-landscape', 'Android tablet', 'landscape', '1200 × 800 dp · 1× system text'),
    ('ipad-split', 'iPad', 'split', '507 × 1024 pt · 1.3× theme text'),
]

def data_url(path):
    if Image:
        buffer = io.BytesIO()
        with Image.open(path) as image:
            image.save(buffer, format='WEBP', lossless=True, method=6)
        content, media = buffer.getvalue(), 'image/webp'
    else:
        content, media = path.read_bytes(), 'image/png'
    return 'data:' + media + ';base64,' + base64.b64encode(content).decode()

figures = []
for surface, title in SURFACES:
    for folder, device, size, details in DEVICES:
        path = CAPTURES / folder / (surface + '.png')
        if not path.exists():
            raise FileNotFoundError(path)
        label = html.escape(device + ' · ' + title)
        figures.append(f'<figure data-surface="{surface}" data-size="{size}" class="{"tablet" if size in ["tablet", "landscape", "split"] else "phone"}">'
                       f'<figcaption><strong>{label}</strong><span class="meta">{html.escape(details)}</span></figcaption>'
                       f'<img loading="lazy" src="{data_url(path)}" alt="{label}, native view fixture"></figure>')
fonts = []
for family, file in [('Instrument', 'InstrumentSerif-Regular.ttf'), ('Plex', 'IBMPlexSans-Regular.ttf')]:
    encoded = base64.b64encode((ROOT / 'Farkle/Resources/Fonts' / file).read_bytes()).decode()
    fonts.append(f"@font-face{{font-family:{family};src:url(data:font/ttf;base64,{encoded}) format('truetype');font-display:swap;}}")
output = (SOURCE / 'implementation.html.in').read_text()
for key, value in {
    'FONTS': '\n'.join(fonts), 'FIGURES': '\n'.join(figures),
    'SURFACES': ''.join(f'<option value="{key}">{label}</option>' for key, label in SURFACES),
    'SIZES': ''.join(f'<option value="{key}">{label}</option>' for key, label in SIZES),
}.items():
    output = output.replace('__' + key + '__', value)
destination = ROOT / 'docs/visual-language-implementation.html'
destination.write_text(output)
print(f'{destination}: {len(figures)} native captures, {destination.stat().st_size:,} bytes')
