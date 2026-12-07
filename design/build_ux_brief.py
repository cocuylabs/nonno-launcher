#!/usr/bin/env python3
"""UX brief for a design AI. Structure of the current Nonno Launcher, not a new design."""

from reportlab.lib.colors import Color, white
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    BaseDocTemplate,
    Frame,
    PageTemplate,
    Paragraph,
    Spacer,
    KeepTogether,
    Flowable,
    HRFlowable,
)

OUT = "/Users/jcmujica/Code/jc/nonno-launcher/design/nonno-ux-brief.pdf"
FONT_PATH = "/Users/jcmujica/Code/jc/nonno-launcher/app/src/main/res/font/atkinson_hyperlegible_next.ttf"

CREAM = Color(1, 0.988, 0.961)
NAVY = Color(0.078, 0.129, 0.239)
SECONDARY = Color(0.263, 0.314, 0.420)
PRIMARY = Color(0.043, 0.310, 0.424)
ACTION = Color(0.039, 0.420, 0.247)
DANGER = Color(0.651, 0.106, 0.106)
WARNING = Color(1, 0.820, 0.400)
INFO = Color(0.906, 0.953, 0.973)
WARN_BG = Color(1, 0.957, 0.839)
LINE = Color(0.420, 0.463, 0.565)


def esc(text):
    return (
        text.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
    )


def try_font():
    try:
        pdfmetrics.registerFont(TTFont("Nonno", FONT_PATH))
        return "Nonno"
    except Exception:
        return "Helvetica"


FONT = try_font()
BOLD = "Helvetica-Bold" if FONT == "Helvetica" else FONT


def styles():
    return {
        "cover": ParagraphStyle(
            "cover",
            fontName=BOLD,
            fontSize=26,
            leading=32,
            textColor=NAVY,
            spaceAfter=8,
        ),
        "h1": ParagraphStyle(
            "h1",
            fontName=BOLD,
            fontSize=16,
            leading=21,
            textColor=NAVY,
            spaceBefore=14,
            spaceAfter=6,
        ),
        "h2": ParagraphStyle(
            "h2",
            fontName=BOLD,
            fontSize=13,
            leading=17,
            textColor=PRIMARY,
            spaceBefore=10,
            spaceAfter=4,
        ),
        "id": ParagraphStyle(
            "id",
            fontName=BOLD,
            fontSize=11,
            leading=14,
            textColor=NAVY,
            spaceBefore=8,
            spaceAfter=2,
        ),
        "body": ParagraphStyle(
            "body",
            fontName=FONT,
            fontSize=10.5,
            leading=15,
            textColor=NAVY,
            spaceAfter=4,
        ),
        "small": ParagraphStyle(
            "small",
            fontName=FONT,
            fontSize=9.5,
            leading=13,
            textColor=SECONDARY,
            spaceAfter=3,
        ),
        "lock": ParagraphStyle(
            "lock",
            fontName=FONT,
            fontSize=10,
            leading=14,
            textColor=DANGER,
            spaceAfter=2,
        ),
        "open": ParagraphStyle(
            "open",
            fontName=FONT,
            fontSize=10,
            leading=14,
            textColor=ACTION,
            spaceAfter=2,
        ),
        "bullet": ParagraphStyle(
            "bullet",
            fontName=FONT,
            fontSize=10.5,
            leading=14.5,
            textColor=NAVY,
            leftIndent=12,
            bulletIndent=0,
            spaceAfter=2,
        ),
        "footer": ParagraphStyle(
            "footer",
            fontName=FONT,
            fontSize=8,
            leading=10,
            textColor=SECONDARY,
            alignment=TA_LEFT,
        ),
    }


S = styles()


class Phone(Flowable):
    """Labeled stack of the current screen. Not a screenshot and not a proposal."""

    def __init__(self, rows, width=168):
        super().__init__()
        self.rows = rows
        self.box_w = width
        self.gap = 4
        self.pad = 8
        heights = [self._h(kind) for kind, _ in rows]
        self.height = 22 + self.pad * 2 + sum(heights) + self.gap * max(0, len(rows) - 1)
        self.width = width

    def _h(self, kind):
        return {
            "clock": 36,
            "pair": 34,
            "button": 22,
            "outline": 22,
            "danger": 22,
            "text": 16,
            "note": 28,
            "dock": 32,
            "dots": 12,
            "header": 18,
            "field": 22,
            "keys": 52,
            "section": 26,
            "row": 24,
            "code": 28,
        }.get(kind, 18)

    def draw(self):
        c = self.canv
        w, h = self.width, self.height
        c.setStrokeColor(NAVY)
        c.setFillColor(CREAM)
        c.setLineWidth(1.2)
        c.roundRect(0, 0, w, h, 10, stroke=1, fill=1)
        y = h - 16
        c.setFillColor(NAVY)
        c.circle(w / 2, y, 3, stroke=0, fill=1)
        y -= 8
        inner = w - self.pad * 2
        for kind, label in self.rows:
            rh = self._h(kind)
            y -= rh
            self._block(c, self.pad, y, inner, rh, kind, label)
            y -= self.gap

    def _block(self, c, x, y, w, h, kind, label):
        fills = {
            "clock": white,
            "pair": PRIMARY,
            "button": PRIMARY,
            "outline": CREAM,
            "danger": DANGER,
            "text": CREAM,
            "note": WARN_BG,
            "dock": INFO,
            "dots": CREAM,
            "header": CREAM,
            "field": white,
            "keys": white,
            "section": white,
            "row": white,
            "code": white,
        }
        strokes = {
            "outline": PRIMARY,
            "field": LINE,
            "dock": PRIMARY,
            "note": WARNING,
            "section": LINE,
            "row": LINE,
        }
        c.setFillColor(fills.get(kind, CREAM))
        c.setStrokeColor(strokes.get(kind, fills.get(kind, CREAM)))
        c.setLineWidth(1)
        c.roundRect(x, y, w, h, 6, stroke=1, fill=1)
        ink = white if kind in ("pair", "button", "danger") else NAVY
        c.setFillColor(ink)
        c.setFont(FONT, 7.5)
        c.drawString(x + 5, y + h / 2 - 2, label[:34])


def p(text, style="body"):
    return Paragraph(esc(text), S[style])


def bullets(items, style="bullet"):
    flow = []
    for item in items:
        flow.append(Paragraph("• " + esc(item), S[style]))
    return flow


def rule():
    return HRFlowable(width="100%", thickness=0.4, color=LINE, spaceBefore=4, spaceAfter=6)


def screen(title, audience, job, shell, parts, states, locked, open_, wire=None):
    block = [
        Paragraph(esc(title), S["id"]),
        p(f"Quién la usa: {audience}"),
        p(f"Para qué existe: {job}"),
        p(f"Cascarón: {shell}"),
    ]
    if wire:
        block.append(Spacer(1, 4))
        block.append(Phone(wire))
        block.append(Spacer(1, 4))
        block.append(p("El dibujo es la pila actual de componentes, no una captura ni una propuesta.", "small"))
    block.append(p("Piezas, de arriba hacia abajo:"))
    block.extend(bullets(parts))
    block.append(p("Estados:"))
    block.extend(bullets(states))
    block.append(p("No cambiar el comportamiento:", "lock"))
    block.extend(bullets(locked, "lock"))
    block.append(p("Sí se puede rediseñar:", "open"))
    block.extend(bullets(open_, "open"))
    block.append(rule())
    head = block[:6] if wire else block[:5]
    rest = block[len(head):]
    return [KeepTogether(head)] + rest


def header_footer(canvas, doc):
    canvas.saveState()
    canvas.setFillColor(NAVY)
    canvas.rect(0, A4[1] - 12 * mm, A4[0], 12 * mm, stroke=0, fill=1)
    canvas.setFillColor(CREAM)
    canvas.setFont(FONT, 8)
    canvas.drawString(16 * mm, A4[1] - 7.5 * mm, "Nonno Launcher  ·  brief de UX para rediseño")
    canvas.setFillColor(CREAM)
    canvas.rect(0, 0, A4[0], 10 * mm, stroke=0, fill=1)
    canvas.setFillColor(NAVY)
    canvas.setFont(FONT, 8)
    canvas.drawString(16 * mm, 4 * mm, "Estructura actual del producto. No es un diseño nuevo.")
    canvas.drawRightString(A4[0] - 16 * mm, 4 * mm, str(doc.page))
    canvas.restoreState()


def build():
    doc = BaseDocTemplate(
        OUT,
        pagesize=A4,
        leftMargin=16 * mm,
        rightMargin=16 * mm,
        topMargin=18 * mm,
        bottomMargin=16 * mm,
        title="Nonno Launcher — brief de UX",
        author="Cocuy Labs",
    )
    frame = Frame(doc.leftMargin, doc.bottomMargin, doc.width, doc.height, id="main")
    doc.addPageTemplates([PageTemplate(id="main", frames=[frame], onPage=header_footer)])

    story = []
    story.append(Spacer(1, 8 * mm))
    story.append(Paragraph("Nonno Launcher", S["cover"]))
    story.append(Paragraph("Brief de pantallas y componentes para rediseñar la UX", S["h2"]))
    story.append(p(
        "Este PDF describe la app como está hoy, partida en piezas. "
        "Sirve para que una IA de diseño proponga una interfaz mejor sin inventar funciones "
        "ni romper las reglas de seguridad. Los esquemas son la pila real de cada pantalla, no capturas."
    ))
    story.append(p(
        "Idioma de la interfaz: inglés de origen, español (tú, es-419) y portugués de Brasil (você). "
        "Los nombres de este brief están en español. El slogan no cambia: «Nonno dice que no.»"
    ))

    story.append(Paragraph("Cómo usar este brief", S["h1"]))
    story.extend(bullets([
        "Cada pieza reutilizable tiene un id C-. Cada pantalla tiene un id S-. Cada cascarón tiene un id SH-.",
        "Rediseña composición, jerarquía, agrupación, estados vacíos y textos. Vuelve a armar las pantallas con las mismas piezas, o propone piezas nuevas si dices qué C- reemplazan.",
        "Una pantalla de la persona mayor tiene una acción principal. Opciones es del familiar y puede tener varias.",
        "Lo escrito en rojo es comportamiento. Se puede dibujar distinto. No se puede dejar de hacer.",
        "No prometas más de lo que Nonno hace. No uses «protege», «bloquea todas las estafas» ni «100 %».",
        "Entrega esperada: sistema visual, componentes redibujados y cada S- recompuesta. No hace falta código.",
    ]))

    story.append(Paragraph("Qué es el producto", S["h1"]))
    story.append(p(
        "Nonno es la pantalla de inicio de un teléfono Android para una persona mayor. "
        "Un familiar de confianza, en el mismo teléfono y detrás de un PIN, decide qué se ve y cómo suenan las llamadas. "
        "No hay servidor. Nada sale del teléfono hasta que alguien pulsa Enviar en WhatsApp o en Mensajes."
    ))
    story.append(p("Dos personas, a veces en el mismo aparato:"))
    story.extend(bullets([
        "Persona. Toca botones grandes. No arrastra en el modo Básico. No cambia ajustes sin PIN.",
        "Familiar. Entra por Ayuda y el PIN. Reordena el inicio, permite apps, empareja y elige si algunas llamadas se silencian.",
        "El teléfono del familiar puede tener el rol HELPER: muestra un código de 6 dígitos y arma el enlace de una entrega. No es el inicio de la persona.",
    ]))

    story.append(Paragraph("Dos modos de inicio", S["h2"]))
    story.extend(bullets([
        "Básico. Dos botones grandes por fila, con logo y nombre. Solo toques. El familiar reordena en Opciones.",
        "Clásico. Íconos con el nombre debajo, varias páginas, zona fija abajo. Arrastrar es el gesto del familiar o de quien usa el clásico. Un toque corto abre. Una pulsación larga levanta el ícono y no abre la app.",
    ]))

    story.append(Paragraph("Reglas que el rediseño no puede romper", S["h1"]))
    story.extend(bullets([
        "Nunca rechazar una llamada. Nonno avisa. Silenciar es un opt-in del familiar y nace apagado. Si el filtro falla, la llamada suena.",
        "Un número oculto no llega al filtro. No decir que Nonno lo cubre. Un contacto guardado no se silencia. Si no hay permiso de contactos, no se silencia a nadie.",
        "Una emergencia que llama, suena. Sin el botón Teléfono, desde Nonno no se marca. Eso se dice, no se tapa con un marcador extra.",
        "Si Ayuda no está en el inicio, queda un botón para llegar a los ajustes. El inicio no tiene Volver. Atrás del sistema en el inicio no descubre la app anterior.",
        "Olvidar el PIN tiene salida: un código de 8 dígitos que se muestra una sola vez. Si también se pierde, se borran los datos de la app en Ajustes de Android. No hay PIN por defecto. 0000 no abre nada.",
        "Toda pantalla tiene salida visible. Volver queda fijo arriba cuando la lista se desplaza.",
        "Texto de al menos 20 sp. Botones de al menos 56 dp. Contraste AA. El color no es la única señal. Tiene que servir al 200 % de fuente, con TalkBack, en claro y en oscuro.",
        "El nombre de una app no se corta con puntos suspensivos ni se parte a mitad de palabra. El texto de un botón va en una sola línea.",
        "Nonno no cierra otras apps, no impide instalar y no limpia memoria. «Quitar» abre el desinstalador del sistema, que pregunta.",
        "Play, Facebook, el navegador, Archivos y Ajustes muestran un aviso al abrirse desde Nonno. El aviso no bloquea y no pide el PIN.",
        "Una app nueva no entra al inicio hasta que el familiar la permite. Nonno no puede impedir la instalación.",
        "La ventana de entrega no silencia el teléfono. Terminarla antes pide el PIN. Apagada, tampoco acepta el enlace.",
        "La foto de fondo es local. El tema puede ser el del teléfono, claro u oscuro.",
    ]))

    story.append(Paragraph("Sistema visual actual", S["h1"]))
    story.append(p(
        "Se puede proponer otra expresión visual. Estos son el piso y la paleta de hoy. "
        "Tipografía: Atkinson Hyperlegible Next. Fondo crema #FFFCF5, texto navy #14213D, "
        "secundario #43506B, primario #0B4F6C, acción #0A6B3F, peligro #A61B1B, aviso #FFD166, "
        "fondo oscuro #0F1B2E. El ícono es un escudo. La wordmark sigue en boceto y no se rediseña en este encargo."
    ))
    story.extend(bullets([
        "Espaciado: 4, 8, 12, 16, 24, 32, 48 dp. Radio de tarjeta 24. Radio de campo 12. Radio de ícono 16. Trazo 2 dp.",
        "Roles de texto: reloj 72, título de pantalla 32, cuerpo 22, botón 24 en negrita, etiqueta de fila 26, ayuda 20. Nada de cuerpo por debajo de 20.",
        "Claro y oscuro. En oscuro una superficie elevada cambia de tono y no usa sombra.",
        "Escala de texto propia, encima de la del sistema: normal, 1,25, 1,5 y 1,75. La elige el familiar.",
    ]))

    story.append(Paragraph("Cascarones", S["h1"]))
    story.extend(bullets([
        "SH-HOME-BASIC. Sin Volver. Reloj fijo arriba. Debajo, una columna que se desplaza.",
        "SH-HOME-CLASSIC. Sin Volver. Reloj fijo. Páginas que se deslizan. Puntos de página. Zona fija abajo, siempre visible.",
        "SH-SCREEN. Volver fijo. Título. Contenido que se desplaza. Varias piezas en columna, separadas 16 dp. Margen horizontal 24.",
        "SH-FORM. Igual que SH-SCREEN, pero la acción principal queda fija abajo aunque el teclado o la fuente grande empujen el resto.",
        "SH-LIST. Volver fijo. Lista larga. El desplazamiento es de la lista, no de un botón suelto.",
        "SH-OVERLAY. Cubre el inicio. Fondo atenuado. Hoja abajo o diálogo al centro. Se cierra con un botón, no con un gesto escondido.",
        "SH-NOTIF. Notificación del sistema. No es una pantalla de Nonno. Dos acciones como máximo, con texto.",
    ]))

    story.append(Paragraph("Componentes", S["h1"]))
    story.append(p("Estas son las piezas. Una pantalla no inventa un botón distinto si ya existe una de estas."))

    components = [
        ("C-BACK", "Volver. Botón con borde, alto mínimo 56, texto «Volver» en una línea. Siempre visible. El inicio no lo lleva."),
        ("C-HEADER", "Título de pantalla. 32 en negrita. En el PIN va centrado. En el resto, a la izquierda."),
        ("C-BODY", "Frase principal. 22. Explica la consecuencia, no el mecanismo."),
        ("C-HELP", "Frase secundaria. 20, color secundario. Límite, ejemplo o estado."),
        ("C-BUTTON-PRIMARY", "Acción principal. Ancho completo, alto mínimo 56, radio 24, texto 24 en negrita en una línea."),
        ("C-BUTTON-SECONDARY", "Igual, con borde y sin relleno. Segunda acción."),
        ("C-BUTTON-DANGER", "Igual que la principal, en color de peligro. Quitar, desemparejar, pedir ayuda."),
        ("C-NOTE-INFO", "Bloque con explicación, un ejemplo que empieza por «Por ejemplo» y, si hace falta, un límite. El color no es la única señal: el texto lo dice."),
        ("C-NOTE-WARN", "Aviso con una marca «!» dentro de un círculo, además del fondo ámbar. No es un error."),
        ("C-CHOICE", "Tarjeta de una sola opción entre varias. Dos por fila. Borde más grueso y fondo si está elegida. También lleva el texto del estado."),
        ("C-SWITCH", "Fila con título, ayuda opcional e interruptor. Toda la fila se toca. Alto mínimo 56."),
        ("C-SECTION", "Grupo plegable de Opciones. Chevron, título, resumen de una línea y, si hay algo pendiente, la frase «mira esto» en color de peligro además del color."),
        ("C-CHIP", "Pastilla de texto: en orden, falta, o no disponible. No uses solo verde o rojo."),
        ("C-VALUE", "Fila que abre un ajuste del sistema. Título, valor actual y chevron."),
        ("C-FIELD", "Campo de una línea, alto mínimo 56, texto 22 o mayor si es un código."),
        ("C-CLOCK", "Hora grande. Debajo, el día de la semana en una línea y la fecha en otra. Si hay foto, va sobre una pastilla crema."),
        ("C-TILE", "Botón del inicio básico. Logo arriba, nombre en 24 negrita, dos por fila. El nombre no se parte a mitad de palabra."),
        ("C-ICON", "Ícono del clásico. Marca de 48 a 64 y el nombre debajo en 20, hasta dos líneas, sin puntos suspensivos y sin cortar una palabra."),
        ("C-DOCK", "Zona fija del clásico. Permanece abajo. Al arrastrar se ve el borde y los lugares vacíos, sin un título encima. Soltar ahí deja el ícono en todas las páginas."),
        ("C-SLOT", "Lugar vacío del dock. Mismo ancho y alto que el ícono de esa fila. Borde visible mientras se arrastra."),
        ("C-DOTS", "Puntos de página. El activo es más ancho. Cada punto es un blanco de 56 y dice el número de pantalla."),
        ("C-PAGEMENU", "Hoja inferior del clásico, al mantener pulsado el fondo. Agregar pantalla, quitar esta, cerrar."),
        ("C-KEYPAD", "Teclas de 72 de alto. Filas 1-2-3, 4-5-6, 7-8-9 y Borrar más 0."),
        ("C-MASK", "Progreso del PIN: círculos llenos y vacíos, con un texto para el lector de pantalla. No se muestran los dígitos."),
        ("C-CODE", "Código grande, en dos líneas si es el de recuperación o el del QR. Se lee en voz alta como un solo bloque."),
        ("C-QR", "Código QR de 240, con el mismo secreto escrito debajo en letras grandes. No hace falta cámara."),
        ("C-DIALOG", "Diálogo centrado, una explicación y un botón para cerrar. Hoy solo existe «esa app no está»."),
        ("C-HELPDOOR", "Botón «Ayuda» al final del inicio cuando el mosaico Ayuda está oculto. Es la salida hacia los ajustes."),
        ("C-BACKDROP", "Fondo crema, o una foto local recortada a pantalla completa. El reloj y los nombres siguen legibles encima."),
        ("C-ROW", "Fila de lista: nombre, detalle, estado en texto e interruptor o botones Subir, Bajar, Ocultar, Mostrar."),
    ]
    for cid, desc in components:
        story.append(p(f"{cid}. {desc}"))

    story.append(Paragraph("Mapa", S["h1"]))
    story.append(p(
        "Inicio es la raíz. Ayuda pide el PIN y abre Ayuda y ajustes. Desde ahí, Opciones. "
        "El resto cuelga de un botón del inicio o de una sección de Opciones. "
        "Tres actividades aparte nacen de una notificación o de un enlace: app nueva, aviso de llamada y enlace de entrega."
    ))
    story.extend(bullets([
        "Inicio básico o clásico → Teléfono, Mensajes, Cámara, Fotos (apps del sistema).",
        "Inicio → Familia, Necesito ayuda, Espero una entrega, Espacio del teléfono, Ayuda.",
        "Inicio → app permitida. Si es Play, Facebook, navegador, Archivos o Ajustes, antes sale el aviso.",
        "Ayuda → PIN (elegir, confirmar, ver código, o ingresar, o recuperar) → Ayuda y ajustes → Opciones.",
        "Opciones → Inicio y apariencia, Apps, Llamadas, Entrega, Familia y PIN, Permisos y estado.",
        "Notificación de llamada → Es un repartidor, o No lo conozco → mensaje para el familiar.",
        "Notificación de app nueva → ficha → permitir con PIN o código, quitar, o avisar.",
    ]))

    story.append(Paragraph("Pantallas", S["h1"]))
    story.append(p(
        "El orden es el de una persona que acaba de poner Nonno como inicio, y después el del familiar."
    ))

    story.extend(screen(
        "S-HOME-BASIC · Inicio básico",
        "Persona.",
        "Abrir una app o una acción de Nonno con un toque. Es la pantalla de todos los días.",
        "SH-HOME-BASIC.",
        [
            "C-BACKDROP.",
            "C-CLOCK, fijo. No se va al desplazar.",
            "Grilla de C-TILE, dos por fila, con desplazamiento. Orden de fábrica: Teléfono, Mensajes, Cámara, Fotos, Familia, Necesito ayuda, Espero una entrega, Espacio del teléfono, Ayuda.",
            "C-HELPDOOR solo si Ayuda no está en la grilla.",
            "C-DIALOG si la app que se tocó ya no está.",
        ],
        [
            "Sin foto: reloj sobre el fondo crema u oscuro.",
            "Con foto: reloj sobre pastilla y nombres de los botones sobre pastilla, para que se lean.",
            "Lista más alta que la pantalla: se desplaza debajo del reloj.",
            "Fuente al 200 %: los nombres siguen enteros. Hace falta desplazar.",
        ],
        [
            "No hay arrastre. Un toque abre.",
            "No hay botón Volver ni gesto escondido.",
            "Atrás del sistema no sale de Nonno.",
            "El botón redondo de inicio del teléfono vuelve a esta grilla.",
        ],
        [
            "Jerarquía entre marcar, pedir ayuda y cosas menos urgentes como el espacio del teléfono.",
            "Cómo se ve la foto sin tapar los nombres.",
            "Densidad de la grilla y el peso del reloj.",
        ],
        [
            ("clock", "C-CLOCK  jueves"),
            ("text", "4 de diciembre"),
            ("pair", "Teléfono | Mensajes"),
            ("pair", "Cámara | Fotos"),
            ("pair", "Familia | Ayuda"),
            ("outline", "C-HELPDOOR si falta Ayuda"),
        ],
    ))

    story.extend(screen(
        "S-HOME-CLASSIC · Inicio clásico",
        "Persona, y quien ordena los íconos.",
        "El mismo inicio, con íconos y páginas, más una zona que no cambia al pasar de página.",
        "SH-HOME-CLASSIC.",
        [
            "C-BACKDROP y C-CLOCK fijo.",
            "Página de C-ICON. Se desliza en horizontal. Si no cabe, la página se desplaza en vertical, pero solo cuando no se está arrastrando.",
            "C-DOTS, si hay más de una página.",
            "C-DOCK con los íconos fijos. Si no hay ninguno, la zona aparece al empezar a arrastrar.",
            "C-HELPDOOR si Ayuda no está.",
            "C-PAGEMENU al mantener el fondo.",
        ],
        [
            "Quieto: páginas, puntos y fijas. Sin marcos de zona.",
            "Arrastrando: borde en la página y en la zona fija. Lugares vacíos dibujados. El ícono sigue el dedo. Soltar en la zona fija lo deja en todas las páginas. Soltar sobre otro ícono lo pone delante.",
            "Bloqueo de íconos encendido: no se arrastra y no se abre el menú de páginas. Un toque sigue abriendo.",
            "Página vacía: un texto de que está vacía. Una página vacía desaparece al soltar fuera de ella, salvo que sea la única.",
        ],
        [
            "El dedo es el punto donde cae el ícono, no el centro de la celda.",
            "La zona fija no se va de la pantalla al desplazar.",
            "Al borde horizontal se cambia de página.",
            "TalkBack tiene fijar, quitar, pantalla anterior y siguiente.",
            "Los nombres no se cortan.",
        ],
        [
            "Cómo se enseña que se puede mover un ícono, sin un texto permanente.",
            "El aspecto de la zona fija y del lugar vacío.",
            "La diferencia entre página y zona fija cuando no se arrastra.",
        ],
        [
            ("clock", "C-CLOCK"),
            ("pair", "ícono   ícono   ícono"),
            ("pair", "ícono   ícono"),
            ("dots", "C-DOTS  · ● ·"),
            ("dock", "C-DOCK  fijas"),
        ],
    ))

    story.extend(screen(
        "S-PIN · PIN",
        "Familiar la primera vez. Después, quien entra a Ayuda. También abre la ventana de entrega si así se eligió, y la cierra antes de tiempo.",
        "Separar a la persona mayor de los ajustes, sin dejarla atrapada si olvida el número.",
        "SH-FORM, con C-KEYPAD.",
        [
            "C-BACK.",
            "C-HEADER centrado y C-BODY centrado. El texto cambia según el paso.",
            "C-NOTE-WARN sobre el PIN: es local, no hay uno de fábrica.",
            "C-MASK y C-KEYPAD, o C-CODE en el paso de mostrar el código.",
            "C-BUTTON-SECONDARY «Olvidé mi PIN» solo al ingresar.",
            "C-BUTTON-PRIMARY fijo abajo: Continuar, o Ya lo anoté.",
        ],
        [
            "Elegir 4 dígitos. Confirmar los mismos. Si no coinciden, se dice y no se guarda.",
            "Mostrar el código de 8 dígitos una sola vez, en dos líneas. No se guarda hasta pulsar Ya lo anoté.",
            "Ingresar para abrir Ayuda. Error en texto, no solo en color. Varios fallos esperan cada vez más.",
            "Olvidé mi PIN pide los 8 dígitos. Si tampoco están, el texto dice que la salida es borrar los datos de Nonno en Ajustes.",
            "Cambiar el PIN, desde Ayuda, repite elegir y confirmar.",
        ],
        [
            "No hay PIN por defecto. 0000 no sirve.",
            "No se muestra el PIN escrito. No sale del teléfono.",
            "El botón de abajo no se pierde con la fuente grande.",
            "Esta pantalla no borra los datos ella misma.",
        ],
        [
            "La máscara, el teclado y cómo se presenta el código de recuperación para que se anote de verdad.",
            "El orden de la explicación y del aviso.",
        ],
        [
            ("header", "C-HEADER  Ingresa tu PIN"),
            ("text", "C-BODY"),
            ("note", "C-NOTE-WARN"),
            ("code", "C-MASK  ● ● ○ ○"),
            ("keys", "C-KEYPAD"),
            ("button", "Continuar"),
        ],
    ))

    story.extend(screen(
        "S-HELP · Ayuda y ajustes",
        "Familiar, después del PIN. La persona puede llegar si sabe el PIN.",
        "Puerta a los ajustes, al cambio de PIN y al rol de inicio y de llamadas.",
        "SH-SCREEN.",
        [
            "C-BACK, C-HEADER «Ayuda y ajustes».",
            "C-BUTTON-PRIMARY para abrir el ajuste de pantalla de inicio del sistema.",
            "C-BUTTON-SECONDARY para cambiar el PIN.",
            "C-BUTTON-PRIMARY hacia Opciones.",
            "Bloque de llamadas: pedir el rol de filtro y el permiso de notificaciones, con el estado en texto.",
            "C-BODY de qué hace el filtro y C-NOTE-WARN.",
            "C-HELP: los números ocultos no se revisan.",
            "Versión y sabor, en texto secundario.",
        ],
        [
            "El rol de filtro no existe en Android anterior a la versión 10: el texto lo dice y no ofrece un botón inútil.",
            "Si el ajuste de inicio no existe en el teléfono, el botón no hace nada visible. Conviene un estado de error.",
        ],
        [
            "No decir que Nonno revisa números ocultos.",
            "No rechazar llamadas desde aquí.",
        ],
        [
            "Hoy mezcla «haz de Nonno tu inicio», el PIN y un texto largo de llamadas. Se puede separar lo que hace la persona de lo que hace el familiar.",
        ],
    ))

    story.extend(screen(
        "S-OPTIONS · Opciones",
        "Familiar.",
        "El único lugar donde se cambia lo importante. Seis grupos plegados. Uno abierto a la vez.",
        "SH-SCREEN de grupos C-SECTION.",
        [
            "C-BACK y título Opciones.",
            "Inicio y apariencia: modo Básico o Clásico, bloqueo de íconos, grilla de página, grilla fija, botones del inicio, tamaño de texto, tema, foto.",
            "Apps: apps nuevas pendientes, lista de permitidas, accesos a Play, Facebook, navegador, Archivos y Ajustes, y el interruptor de orígenes desconocidos de esas apps.",
            "Llamadas: silenciar avisos naranja y rojos, números silenciados, números que siempre suenan, registro de llamadas quietas.",
            "Entrega: cualquiera, solo con PIN, o apagada. Si este teléfono es el del familiar, botón para enviar una ventana.",
            "Familia y PIN: emparejar este teléfono como el de la persona, o como el del familiar. Si ya está emparejado, mostrar código, comprobar, o desemparejar.",
            "Permisos y estado: notificaciones, ubicación, contactos, filtro de llamadas, pantalla de inicio, app de teléfono, y los avisos legales.",
        ],
        [
            "Cada grupo muestra un resumen cerrado: modo y tamaño, si hay apps esperando, si el silencio está apagado, cómo se abre la entrega, si hay familiar, si falta un permiso.",
            "Si falta algo, el grupo dice «mira esto» además de marcarse.",
            "Al volver de una pantalla hija, se recuerda qué grupo estaba abierto.",
        ],
        [
            "Silenciar nace apagado. El texto dice que una llamada no se rechaza.",
            "Un contacto no se silencia. Sin contactos, esa opción no calla a nadie.",
            "El aviso de orígenes desconocidos abre el ajuste del sistema. Nonno no lo cambia solo.",
            "Quitar la foto no borra el inicio.",
        ],
        [
            "Seis grupos en una sola página es mucho. Se puede proponer otra arquitectura, siempre que el familiar encuentre inicio, apps, llamadas, entrega, familia y permisos, y que la persona mayor no llegue aquí sin PIN.",
            "Los bloques de explicación, ejemplo y límite se repiten. Se puede jerarquizar cuáles son aviso y cuáles son ayuda.",
        ],
        [
            ("header", "Opciones"),
            ("section", "Inicio y apariencia"),
            ("section", "Apps  ·  mira esto"),
            ("section", "Llamadas"),
            ("section", "Entrega"),
            ("section", "Familia y PIN"),
            ("section", "Permisos y estado"),
        ],
    ))

    story.extend(screen(
        "S-TILES · Botones del inicio",
        "Familiar.",
        "Elegir qué botones se ven, en qué orden, en qué página y cuáles quedan fijos.",
        "SH-LIST.",
        [
            "C-BACK, C-HEADER, C-BODY, C-NOTE-WARN de qué pasa si se ocultan Teléfono o Ayuda.",
            "Agregar o quitar una pantalla del clásico.",
            "C-ROW por cada botón visible: arrastrar, subir, bajar, ocultar. Debajo, fijar o mover de página.",
            "Sección de ocultos, con Mostrar.",
            "Sección para sumar una app instalada. Si esa app es de las cuidadosas, la fila lo dice.",
        ],
        [
            "Lista vacía de ocultos y lista vacía de apps para sumar: una frase, no un hueco.",
            "Teléfono, Mensajes, Cámara y Fotos pueden ocultarse del inicio. No se desinstalan.",
        ],
        [
            "Ocultar no desinstala.",
            "Si Ayuda se oculta, C-HELPDOOR sigue en el inicio.",
            "Sin Teléfono en el inicio, desde Nonno no se marca. El aviso lo dice y no pide una confirmación extra.",
            "TalkBack puede subir y bajar la fila.",
        ],
        [
            "La fila mezcla arrastre, tres botones de texto y el destino clásico. Se puede separar «orden del básico» de «página y zona fija».",
        ],
    ))

    story.extend(screen(
        "S-ALLOWED · Apps en la pantalla de inicio",
        "Familiar.",
        "Ver las apps que Nonno conoce y decidir si pueden aparecer en el inicio.",
        "SH-SCREEN con lista.",
        [
            "C-BACK, C-HEADER, C-BODY.",
            "Si Nonno no ve todas las apps, una frase lo dice. Es a propósito: no se pide el permiso de ver todas.",
            "C-FIELD de búsqueda.",
            "C-ROW: nombre, de dónde vino, encendida o apagada, y si al abrirla pide el aviso. Interruptor. Quitar abre el desinstalador.",
        ],
        [
            "Teléfono, Mensajes, Cámara y Fotos aparecen como de fábrica y el interruptor no las apaga.",
            "Búsqueda sin resultados: una frase.",
            "App nueva: apagada hasta que se enciende.",
        ],
        [
            "Encender no abre la app. Solo permite verla en el inicio.",
            "Quitar no borra sola. Abre la pantalla del sistema.",
            "Nonno no impide instalar.",
        ],
        [
            "La fila tiene cuatro textos y un interruptor. Se puede hacer más escaneable el estado «apagada, esperando».",
        ],
    ))

    story.extend(screen(
        "S-NEWAPP · App nueva",
        "Familiar, desde la notificación o desde Opciones.",
        "Decidir si una app recién instalada entra al inicio, o quitarla, o avisar.",
        "SH-FORM en la ficha. SH-SCREEN si hay varias.",
        [
            "Si hay varias: título, frase y un C-BUTTON-PRIMARY por app.",
            "Si no hay ninguna: frase de que no hay apps nuevas.",
            "Ficha: nombre, de dónde vino, límite de lo que Nonno puede hacer, campo del PIN o del código de 6 dígitos.",
            "C-BUTTON-PRIMARY Permitir, fijo abajo.",
            "C-BUTTON-DANGER Quitar. C-BUTTON-SECONDARY Avisar al familiar, si hay número.",
        ],
        [
            "PIN correcto o código de 6 dígitos válido: la app queda permitida.",
            "Código mal: texto de error. A los cinco fallos, un minuto de espera.",
            "Sin PIN todavía: el texto dice que primero hay que crear uno. El código de recuperación no sirve aquí.",
            "No se puede enviar el aviso: texto de que no hay WhatsApp ni Mensajes.",
        ],
        [
            "Permitir pide un secreto. Quitar no pide PIN: abre el desinstalador.",
            "El aviso no muestra un número de teléfono de la persona que llamó. Aquí el mensaje es el nombre de la app y su origen.",
            "Nonno no cierra la app ni impide que se abra desde otro lado.",
        ],
        [
            "La ficha es un formulario largo para una decisión de sí o no. Se puede poner el nombre y el origen primero, y el código después.",
        ],
        [
            ("header", "Nombre de la app"),
            ("text", "Vino de Play"),
            ("text", "Nonno no puede impedirla"),
            ("field", "PIN o código"),
            ("danger", "Quitar"),
            ("outline", "Avisar al familiar"),
            ("button", "Permitir"),
        ],
    ))

    story.extend(screen(
        "S-EDU · Aviso antes de una app cuidadosa",
        "Persona, cada vez que abre Play, Facebook, el navegador, Archivos o Ajustes desde Nonno.",
        "Decir que un anuncio de «el teléfono se llena» es una estafa, y dejar abrir la app.",
        "SH-SCREEN.",
        [
            "C-BACK y C-HEADER con el nombre de la app.",
            "C-NOTE-WARN con el aviso.",
            "C-BUTTON-PRIMARY Abrir.",
            "Si esa app no está, una frase de error y Abrir no lleva a ningún lado.",
        ],
        [
            "Se muestra cada vez. No hay un «no volver a mostrar».",
        ],
        [
            "No bloquea. No pide PIN. No dice que Nonno impide la instalación.",
        ],
        [
            "Es la pantalla más importante de la persona fuera del inicio. Hoy es un aviso y un botón. Se puede darle más calma y una sola lectura.",
        ],
        [
            ("header", "Play Store"),
            ("note", "C-NOTE-WARN  es una estafa"),
            ("button", "Abrir"),
        ],
    ))

    story.extend(screen(
        "S-STORAGE · Espacio del teléfono",
        "Persona.",
        "Decir cuánto espacio queda, sin fingir un limpiador.",
        "SH-SCREEN.",
        [
            "C-BACK, C-HEADER.",
            "Cifra grande: libre de un total.",
            "C-BODY: Nonno no borra archivos ni cierra apps.",
            "C-BUTTON-PRIMARY abre el almacenamiento del sistema.",
        ],
        ["Una sola lectura. No hay gráfico obligatorio hoy."],
        ["No hay botón de limpiar, optimizar ni acelerar."],
        ["La cifra puede ser más fácil de leer. El botón del sistema puede nombrarse por lo que la persona va a ver."],
    ))

    story.extend(screen(
        "S-FAMILY · Familia",
        "Persona.",
        "Escribirle al familiar ya emparejado, o explicar que todavía no hay familiar.",
        "SH-SCREEN.",
        [
            "C-BACK, C-HEADER.",
            "Si hay familiar: el número y C-BUTTON-PRIMARY para preparar un mensaje.",
            "Si no hay: una frase. El emparejamiento está en Ayuda, no aquí.",
        ],
        ["Emparejado o no. No hay un tercer estado."],
        ["Desde aquí no se empareja y no se pide el PIN. Así la persona no cambia el familiar sin querer."],
        ["El estado vacío puede decir con más calma a quién pedirle que lo configure."],
    ))

    story.extend(screen(
        "S-SOS · Necesito ayuda",
        "Persona.",
        "Preparar un mensaje al familiar. La ubicación solo se agrega si la persona lo permite al pulsar.",
        "SH-SCREEN.",
        [
            "C-BACK, C-HEADER.",
            "Sin familiar: una frase y ningún botón de enviar.",
            "Con familiar: C-BODY, C-NOTE-WARN de la ubicación, C-BUTTON-DANGER.",
        ],
        [
            "Permiso de ubicación concedido: el borrador lleva un enlace de mapa aproximado.",
            "Permiso negado o ubicación desconocida: el borrador sale igual, sin mapa.",
        ],
        [
            "No envía solo. La persona confirma en WhatsApp o Mensajes.",
            "No es una llamada de emergencia y no marca al 911.",
        ],
        ["El botón de peligro compite con el título. Se puede dejar una sola acción muy clara y el aviso de ubicación más corto."],
    ))

    story.extend(screen(
        "S-SEND · Elige cómo enviarlo",
        "Persona. También se abre desde la notificación «No lo conozco».",
        "Elegir WhatsApp o Mensajes. El texto ya viene escrito. La persona pulsa Enviar en la otra app.",
        "SH-SCREEN.",
        [
            "C-BACK, C-HEADER, C-BODY, el texto del mensaje.",
            "C-BUTTON-PRIMARY WhatsApp.",
            "C-BUTTON-SECONDARY Mensajes.",
            "Si ninguna app puede abrirse, una frase de error.",
        ],
        [
            "Mensaje de familia, mensaje de ayuda, o aviso de una llamada que no reconoce. El cascarón es el mismo.",
            "Sin familiar: la misma frase que en Necesito ayuda, sin botones.",
        ],
        ["Nonno no tiene permiso de SMS. No envía en silencio."],
        ["Mostrar el destinatario y el texto con más diferencia entre «esto se va a enviar» y los dos canales."],
    ))

    story.extend(screen(
        "S-PAIR · Emparejar",
        "Familiar, en Opciones. Un teléfono es el de la persona (HOME) y el otro es el del familiar (HELPER).",
        "Crear un secreto compartido, en persona, sin servidor y sin cámara.",
        "SH-SCREEN o SH-FORM según el paso.",
        [
            "Consentimiento: título, cuerpo, C-NOTE-WARN, C-BUTTON-PRIMARY Acepto.",
            "Número: C-FIELD de teléfono y Continuar fijo. Un número de 10 dígitos se guarda como de Estados Unidos.",
            "Mostrar: C-QR, el código en letras grandes y un botón de listo.",
            "Escribir el código, en el otro teléfono: C-FIELD y Continuar. Error en texto.",
            "Código de aprobación: 6 dígitos grandes, 10 minutos, botón para generar otro. El anterior también vale.",
            "Comprobar ese código: campo, resultado válido o no, en texto y en color.",
        ],
        [
            "Sin emparejar, Opciones ofrece dos botones: este es el teléfono de la persona, o soy el familiar.",
            "Ya emparejado como casa: mostrar código, comprobar, desemparejar.",
            "Ya emparejado como familiar: generar código y desemparejar.",
        ],
        [
            "El secreto no se envía. El familiar lo copia o lo lee.",
            "Desemparejar es una pantalla propia, con el detalle de lo que se pierde y un botón de peligro.",
            "No hay permiso de cámara.",
        ],
        [
            "Son seis pasos con el mismo cascarón. Se puede diseñar el QR y el código de 6 dígitos como momentos distintos, más fáciles de leer en voz alta.",
        ],
        [
            ("header", "Muéstrale esto"),
            ("code", "C-QR"),
            ("code", "C-CODE"),
            ("button", "Listo"),
        ],
    ))

    story.extend(screen(
        "S-SILENCE · Números y llamadas quietas",
        "Familiar.",
        "Elegir números que se silencian, números que siempre suenan, y ver qué se silenció.",
        "SH-SCREEN, y SH-FORM al escribir un número.",
        [
            "Lista de silenciados: número, desde cuándo, hasta cuándo, cuántas veces, y Quitar.",
            "Agregar número: el mismo campo que el emparejamiento.",
            "Confirmar: el número en grande. Si es una emergencia, no se puede silenciar. Si es un contacto, se dice el nombre y no se ofrece silenciar. Si no hay permiso de contactos, se pide. Si se puede, duración de 7, 30, 90 días o hasta que se quite.",
            "Siempre suenan: lista, quitar, agregar.",
            "Registro: número, día y nivel del aviso. Sin botón de borrar en la fila.",
        ],
        [
            "Listas vacías: una frase.",
            "El número ya está en «siempre suenan»: el texto avisa que saldrá de esa lista.",
        ],
        [
            "Una emergencia no se silencia.",
            "Un contacto guardado no se silencia.",
            "Sin contactos, no se silencia a nadie.",
            "Quitar es reversible y está en la misma lista.",
            "El registro no muestra más de lo necesario y no sale del teléfono.",
        ],
        [
            "Confirmar es la decisión más grave del familiar. Hoy es una lista de duraciones. Se puede hacer evidente a quién se va a callar y por cuánto tiempo.",
        ],
    ))

    story.extend(screen(
        "S-DELIVERY · Espero una entrega",
        "Persona para abrirla. Familiar para la política y para el enlace.",
        "Durante unas horas, una llamada desconocida pesa menos. El teléfono sigue sonando.",
        "SH-SCREEN.",
        [
            "Elegir duración: 1 hora, 2 horas, 4 horas, o lo que queda del día. C-NOTE-WARN. Cada duración es un C-BUTTON-PRIMARY.",
            "En curso: hora en que termina, frase de que un repartidor no pide claves, y Terminar, que pide el PIN.",
            "Apagada por el familiar: solo una explicación.",
            "Si hace falta PIN y todavía no hay PIN: una frase, no un callejón.",
            "En el teléfono del familiar: las mismas duraciones arman un texto con un enlace nonno://delivery y abren el compartir del sistema.",
            "Al abrir el enlace: una frase de que quedó abierta hasta tal hora, de que está apagada, o de que el enlace no sirve. Un botón cierra.",
        ],
        [
            "Cualquiera puede abrirla, solo con PIN, o apagada. Lo elige el familiar.",
            "Diez minutos antes hay una notificación. Si no hay permiso, el botón del inicio igual muestra la hora.",
        ],
        [
            "La llamada sigue sonando.",
            "Terminar antes pide el PIN. Si no hay PIN, termina sola al cumplirse el tiempo.",
            "Un enlace mal firmado, vencido o más largo de lo permitido no cambia nada.",
            "Apagada también rechaza el enlace.",
        ],
        [
            "Elegir la duración es cuatro botones iguales. Se puede distinguir «un rato» de «hasta la noche».",
            "El estado en curso puede ser más visible desde el inicio, no solo dentro de la pantalla.",
        ],
        [
            ("header", "¿Por cuánto tiempo?"),
            ("text", "La llamada sigue sonando"),
            ("note", "C-NOTE-WARN"),
            ("button", "1 hora"),
            ("button", "2 horas"),
            ("outline", "Hoy"),
        ],
    ))

    story.append(Paragraph("Superficies que no son pantallas", S["h1"]))
    story.append(p(
        "También hay que rediseñarlas. Viven en la notificación del sistema o encima del inicio."
    ))

    story.extend(screen(
        "S-NOTIF-CALL · Aviso de llamada",
        "Persona, cuando entra una llamada que Nonno pudo mirar.",
        "Avisar sin mostrar el número y sin impedir que suene.",
        "SH-NOTIF.",
        [
            "Título y texto según el nivel: verde, amarillo, naranja o rojo. El color va con palabras.",
            "Acción «Es un repartidor». Baja el peso de ese número durante la ventana.",
            "Acción «No lo conozco». Cierra el aviso y, si hay familiar, abre S-SEND con un borrador. No muestra el número en la notificación.",
        ],
        [
            "Verde si hay entrega y no hay señales graves. Amarillo si no hay señales o solo es de noche. Naranja con pocas señales. Rojo con varias.",
            "Número oculto: no hay aviso de este tipo, porque el sistema no entrega esa llamada al filtro.",
        ],
        [
            "La llamada ya está permitida antes de que alguien toque la notificación.",
            "Silenciar solo ocurre si el familiar lo encendió, y nunca para un contacto o una emergencia.",
        ],
        ["El texto de cada nivel, y cómo se diferencian las dos acciones sin depender del color."],
    ))

    story.extend(screen(
        "S-NOTIF-APP · App nueva instalada",
        "Familiar, si dio permiso de notificaciones.",
        "Llevar a S-NEWAPP. Si no hay permiso, la app igual queda fuera del inicio y se ve en Opciones.",
        "SH-NOTIF.",
        ["Una notificación. Al tocarla abre la ficha."],
        ["Varias apps nuevas: la pantalla de lista, no una notificación por cada una como única salida."],
        ["No instala ni desinstala desde la notificación."],
        ["El texto puede decir el nombre de la app y que no está en el inicio."],
    ))

    story.extend(screen(
        "S-OVERLAY · Menú de páginas y diálogo",
        "Quien usa el clásico, y cualquiera si falta una app.",
        "Una decisión corta encima del inicio, con cierre visible.",
        "SH-OVERLAY.",
        [
            "Menú de páginas: fondo atenuado, hoja abajo, título, explicación, agregar, quitar esta, cerrar.",
            "Diálogo de app ausente: título, explicación, cerrar.",
        ],
        ["Agregar se esconde al llegar al máximo de páginas. Quitar se esconde si solo hay una."],
        ["Se cierra con un botón. Tocar fuera del menú de páginas también cierra. No hay gesto secreto."],
        ["La hoja y el diálogo pueden ser la misma pieza visual."],
    ))

    story.append(Paragraph("Qué está flojo hoy", S["h1"]))
    story.append(p("Observaciones para el rediseño. No son decisiones ya tomadas."))
    story.extend(bullets([
        "Casi todas las pantallas de la persona son título, párrafo y un botón ancho. Se parecen aunque la urgencia no sea la misma.",
        "En el básico, Teléfono, Necesito ayuda y Espacio del teléfono tienen el mismo peso.",
        "Opciones explica tres veces cada cosa: la frase, el ejemplo y el límite. El familiar tiene que leer mucho para cambiar un interruptor.",
        "El clásico solo enseña las zonas mientras el dedo arrastra. En reposo no se distingue la zona fija de la última fila.",
        "El PIN, el código de 8 dígitos, el QR y el código de 6 dígitos comparten el mismo cascarón. Son momentos distintos: elegir un secreto, anotarlo, mostrarlo y dictarlo.",
        "Los estados vacíos son una frase correcta y poco orientada. Dicen qué falta y casi nunca cuál es el siguiente paso de la persona.",
        "El aviso de la app cuidadosa es el único momento de enseñanza. Está bien que sea corto. Puede ser el patrón de todos los avisos.",
    ]))

    story.append(Paragraph("Qué no inventar", S["h1"]))
    story.extend(bullets([
        "Un servidor, una cuenta, analítica o un chat dentro de Nonno.",
        "Rechazar llamadas, un marcador de emergencia propio, o un botón que prometa bloquear estafas.",
        "Gestos en el modo Básico. El arrastre del clásico sí se queda.",
        "Un limpiador de memoria, un antivirus o una lista de números sospechosos. Esa lista no está en esta versión.",
        "Pedir SMS, registro de llamadas o el servicio de accesibilidad.",
        "Un PIN de fábrica, o una pantalla de PIN que borre los datos.",
        "Más de una acción principal en las pantallas de la persona.",
        "Textos fijos en un solo idioma. Si propones una frase, escríbela en español con tú. Inglés y portugués se traducen después.",
    ]))

    story.append(Paragraph("Pedido", S["h1"]))
    story.append(p(
        "Propón el sistema visual y vuelve a componer cada S- con componentes nombrados. "
        "Para cada pantalla dime qué pieza se queda, cuál cambia y cuál se funde con otra. "
        "Marca en rojo propio cualquier idea que toque una regla de la sección «No cambiar el comportamiento». "
        "La persona mayor tiene que entender la pantalla en una mirada. El familiar puede tener una pantalla más larga, nunca un callejón sin salida."
    ))

    doc.build(story)
    print(OUT)


if __name__ == "__main__":
    build()
