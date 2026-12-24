# Voz de Nonno

Cómo hablan los textos de Nonno. Léelo antes de tocar `values/strings.xml`, `values-es/`, `values-pt-rBR/`, `store-listing/` o los changelogs de `fastlane/`. Nace de `PLAN.md` §7 (Tono) y de los textos que ya están en la app; no inventa una voz nueva, la fija. Los textos que esperan revisión están en [`TEXTOS-REVISION.md`](TEXTOS-REVISION.md).

## 1. Quién habla

**Un nieto paciente que sabe de teléfonos.** Habla claro y corto, no se asusta ni asusta a nadie, y nunca hace sentir torpe a la persona. Si algo es una estafa, lo dice sin vueltas y le da algo concreto que hacer.

Nunca suena a: alarma de antivirus, banco, soporte técnico, «app para viejitos» (diminutivos, exclamaciones, tono infantil), ni vendedor.

## 2. Las reglas

1. **Frases cortas, una idea cada una.** Si una frase lleva «y» dos veces, son dos frases.
2. **Primero lo que pasa, después qué hacer.** «Esta app puede dejar que otra persona controle tu teléfono. […] Cuelga y llama a tu familia.»
3. **Siempre hay algo que hacer, y casi siempre es llamar al familiar o no hacer nada.** «Está bien no hacer nada» es una respuesta válida.
4. **Nunca culpar.** Si ya cayó, no se le reprocha: se le dice qué hacer ahora.
5. **Honestidad (regla 11).** Nada de «protege», «bloquea todas las estafas», «100 %», «seguro». Se dice lo que Nonno hace y lo que no: «Nonno nunca rechaza una llamada si tu familiar no lo pidió. No ve los números ocultos.»
6. **Sin tecnicismos.** «Espacio del teléfono», no «almacenamiento»; «Ajustes de Nonno», no «configuración»; nada de «RAM», «caché», «permisos» o «servicio» en lo que ve la persona mayor. En las pantallas del familiar se puede ser más preciso, pero en llano.
7. **Tuteo** en español y «você» en portugués, en toda la app y en la ficha.
8. **El familiar tiene nombre cuando se conoce.** «Pregúntale a Ana», no «pregúntale a tu contacto de confianza».
9. **Los botones dicen lo que hacen**, con verbo: «Llamar a mi familiar», «Ver el espacio en Ajustes», «Abrir Facebook». Nunca «Aceptar» cuando se puede decir qué se acepta.
10. **El color nunca habla solo.** Cada aviso lleva palabras; el rojo no reemplaza «Esto parece una estafa».

## 3. Así sí, así no

| En vez de | Decir |
| --- | --- |
| «¡PELIGRO! Posible amenaza detectada» | «Esto parece una estafa. Está bien no hacer nada.» |
| «Se ha detectado una aplicación sospechosa» | «Se instaló algo nuevo. ¿Lo conoces? Pregúntale a Ana.» |
| «Acceso denegado» | «Para esto necesitas a Ana. Puedes llamarla.» |
| «Optimiza tu memoria» | «Nonno no borra archivos ni cierra apps. El teléfono limpia solo su memoria de trabajo.» |
| «Nonno te protege de las estafas» | «Tú decides qué entra. Nonno avisa.» |

## 4. Los avisos de llamadas

Un título por nivel y una frase. La frase de cuidado se repite siempre: **nunca dar claves ni códigos**.

| Nivel | Título | Frase |
| --- | --- | --- |
| Verde (entrega esperada) | «Llamada esperada» | «Tu entrega sigue abierta hasta las {hora}. Un repartidor nunca pide claves ni códigos.» |
| Amarillo | «Número que no tienes guardado» | «Puede ser un repartidor. Nunca des claves ni códigos.» |
| Naranja | «Esta llamada tiene señales de estafa» | «Nunca des claves ni códigos.» |
| Rojo | «Esto parece una estafa» | «Nunca des claves, códigos ni dinero.» |

## 5. Para quién es cada texto

- **La persona mayor:** inicio, Ayuda, avisos, Familia, SOS. Las reglas de arriba al pie de la letra. Cuerpo de al menos 20 sp, y el texto tiene que funcionar al 200 %.
- **El familiar:** Ajustes de Nonno, emparejamiento, números, apps. Puede llevar detalle y ejemplos («Más sobre esto»), y siempre dice el límite («Nonno no puede impedir que se instale una app»).
- **La ficha de Play:** le habla al familiar. Misma honestidad; ver `store-listing/` y `DECISIONS.md` (2026-12-03, Posicionamiento).

## 6. Idiomas

El inglés es la fuente (`values/`). El español es neutro latinoamericano: sin voseo, sin modismos de un solo país. El portugués es de Brasil. Si falta una traducción se muestra el inglés, nunca un texto vacío (regla 14). Al cambiar un texto, se cambian los tres en el mismo commit.
