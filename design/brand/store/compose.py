"""
Builds the Play phone screenshots (1080 x 1920): headline, navy phone frame, real screen.

Usage: python3 compose.py <locale> <raw dir> <out dir>
<raw dir> holds emulator captures (1080 x 2400): home.png, shade.png (notification shade
with Nonno's call warning expanded), card.txt (that card's bounds as "x1 y1 x2 y2"),
remote.png, status.png (a home notice), sos.png and scam.png. Needs Pillow.
"""

import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

FONT = str(Path(__file__).resolve().parents[3] / 'app/src/main/res/font/atkinson_hyperlegible_next.ttf')
CREAM, NAVY = (0xFF, 0xFC, 0xF5), (0x14, 0x21, 0x3D)
W, H = 1080, 1920
FRAME_X, FRAME_Y, FRAME_W, STROKE, RADIUS = 156, 450, 768, 12, 90
INSET = 18
STATUS_BAR = 130  # the raw status bar shows debug icons; the originals had none

HEADLINES = {
    'en-US': ['Big buttons. Only what your helper chose.',
              'Warns about calls with signs of a scam. The call still rings.',
              'Nonno warns when a remote-control app is installed.',
              'Says what is wrong with the phone, in plain words.',
              '“I need help” calls your helper with one tap.',
              'Not sure? A few questions to stop and think.'],
    'es-419': ['Botones grandes. Solo lo que tu familiar eligió.',
               'Avisa si una llamada tiene señales de estafa. La llamada sigue sonando.',
               'Si se instala una app de control remoto, Nonno avisa.',
               'Dice qué le pasa al teléfono, con palabras simples.',
               '«Necesito ayuda» llama a tu familiar con un toque.',
               '¿Tienes dudas? Unas preguntas para pensarlo con calma.'],
    'pt-BR': ['Botões grandes. Só o que seu familiar escolheu.',
              'Avisa se uma ligação tem sinais de golpe. A ligação continua tocando.',
              'O Nonno avisa quando um app de controle remoto é instalado.',
              'Diz o que está errado com o telefone, em palavras simples.',
              '«Preciso de ajuda» liga para seu familiar com um toque.',
              'Em dúvida? Algumas perguntas para pensar com calma.'],
}

def font(size):
    f = ImageFont.truetype(FONT, size)
    f.set_variation_by_name('Bold')
    return f

def wrap(draw, text, f, width):
    lines, line = [], ''
    for word in text.split():
        trial = (line + ' ' + word).strip()
        if draw.textlength(trial, font=f) <= width:
            line = trial
        else:
            lines.append(line); line = word
    lines.append(line)
    return lines

def screen_area():
    x = FRAME_X + STROKE + INSET
    return x, FRAME_Y + STROKE + INSET, FRAME_W - 2 * (STROKE + INSET)

def place(canvas, shot):
    x, y, w = screen_area()
    shot = shot.crop((0, STATUS_BAR, shot.width, shot.height))
    scale = w / shot.width
    shot = shot.resize((w, int(shot.height * scale)), Image.LANCZOS)
    mask = Image.new('L', shot.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, shot.width, shot.height + RADIUS), RADIUS - STROKE - INSET, fill=255)
    canvas.paste(shot, (x, y), mask)
    return scale

def compose(locale, index, shot, card=None):
    canvas = Image.new('RGB', (W, H), CREAM)
    d = ImageDraw.Draw(canvas)
    f = font(64)
    text = HEADLINES[locale][index]
    lines = wrap(d, text, f, 900)
    # Same number of lines, but as even as possible, so no word sits alone at the end.
    width = 900
    while width > 300 and len(wrap(d, text, f, width - 10)) == len(lines):
        width -= 10
    lines = wrap(d, text, f, width)
    line_h = 80
    top = 110 + (3 - len(lines)) * line_h // 2
    for i, line in enumerate(lines):
        d.text((W / 2, top + i * line_h), line, font=f, fill=NAVY, anchor='ma')
    scale = place(canvas, shot)
    if card is not None:
        x, y, w = screen_area()
        dim = Image.new('RGBA', (w, H - y), (0x14, 0x21, 0x3D, 120))
        canvas.paste(dim, (x, y), dim)
        cw = int(card.width * scale)
        card = card.resize((cw, int(card.height * scale)), Image.LANCZOS)
        cmask = Image.new('L', card.size, 0)
        ImageDraw.Draw(cmask).rounded_rectangle((0, 0, card.width, card.height), 28, fill=255)
        canvas.paste(card, (x + (w - cw) // 2, y + 40), cmask)
    d.rounded_rectangle((FRAME_X, FRAME_Y, FRAME_X + FRAME_W, H + 200), RADIUS, outline=NAVY, width=STROKE)
    return canvas

if __name__ == '__main__':
    locale, raw, out = sys.argv[1], sys.argv[2], sys.argv[3]
    home = Image.open(f'{raw}/home.png').convert('RGB')
    shade = Image.open(f'{raw}/shade.png').convert('RGB')
    x1, y1, x2, y2 = map(int, open(f'{raw}/card.txt').read().split())
    card = shade.crop((x1, y1, x2, y2))
    shots = [home, home] + [Image.open(f'{raw}/{name}.png').convert('RGB') for name in ('remote', 'status', 'sos', 'scam')]
    for i, s in enumerate(shots):
        compose(locale, i, s, card if i == 1 else None).save(f'{out}/{i + 1}.png', optimize=True)
