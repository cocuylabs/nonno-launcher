package xyz.cocuylabs.nonno.ui.features

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import xyz.cocuylabs.nonno.R
import xyz.cocuylabs.nonno.checkin.CheckInRules
import xyz.cocuylabs.nonno.checkin.hourText
import xyz.cocuylabs.nonno.family.OptionsViewModel
import xyz.cocuylabs.nonno.home.HomeTiles
import xyz.cocuylabs.nonno.home.PhoneProblem

/** The eight settings pages (`INTEGRATION.md` §1). A new page needs its own entry in `DECISIONS.md`. */
internal enum class SettingsPage(
    val section: String,
    @param:StringRes val title: Int,
) {
    HOME(OptionsViewModel.SECTION_HOME, R.string.options_group_home),
    CALLS(OptionsViewModel.SECTION_CALLS, R.string.options_section_calls),
    APPS(OptionsViewModel.SECTION_APPS, R.string.options_group_apps),
    SAFETY(OptionsViewModel.SECTION_SAFETY, R.string.options_group_safety),
    TOOLS(OptionsViewModel.SECTION_TOOLS, R.string.options_group_tools),
    FAMILY(OptionsViewModel.SECTION_FAMILY, R.string.options_group_family),
    STATUS(OptionsViewModel.SECTION_STATUS, R.string.options_group_status),
    ABOUT(OptionsViewModel.SECTION_ABOUT, R.string.options_group_about),
    ;

    companion object {
        fun fromSection(section: String?): SettingsPage? = entries.firstOrNull { it.section == section }
    }
}

/**
 * The Dynamic Header shows one notice at a time: the lowest ordinal wins (`INTEGRATION.md` §1). A new notice takes
 * its place here, explicitly, so two notices can never claim the same priority.
 */
internal enum class HeaderSlot {
    NO_SIGNAL,
    PROTECTION_OFF,
    SILENT,
    MEDICINE,
    DANGER_APP,
    RISKY_CALL,
    LOW_BATTERY,
    SPECIAL_ACCESS,
    CHECK_IN,
    NO_INTERNET,
    STORAGE_FULL,
    TRIAL,
    WEEKLY_CARD,
}

/** Where a feature shows on the home screen, if anywhere. */
internal sealed interface HomePlace {
    data class Tile(
        val tileId: String,
    ) : HomePlace

    data class QuietRow(
        val tileId: String,
    ) : HomePlace

    data class Header(
        val slot: HeaderSlot,
    ) : HomePlace

    data object Clock : HomePlace
}

/** One option of a [FeatureControl.Choice]. [drawing] sits above the name, like a color sample. */
internal data class FeatureOption(
    @param:StringRes val label: Int,
    // For a label that needs a value, such as a time in the phone's format.
    val text: (@Composable () -> String)? = null,
    // How docs/FEATURES.md names it when [text] fills in a value.
    val docLabel: String? = null,
    // Last, so a trailing lambda draws the option's sample.
    val drawing: (@Composable () -> Unit)? = null,
)

/**
 * How a feature is set. A switch or a choice draws its row from the catalog and must bring its
 * «Así se ve» preview, built from the feature's real pieces. [Screen] opens a list or a detail screen
 * the page draws itself; its order still comes from the catalog.
 */
internal sealed interface FeatureControl {
    data class Switch(
        val defaultOn: Boolean,
        val preview: @Composable (on: Boolean) -> Unit,
    ) : FeatureControl

    data class Choice(
        val options: List<FeatureOption>,
        val defaultIndex: Int,
        val preview: @Composable (index: Int) -> Unit,
        val columns: Int = 1,
    ) : FeatureControl

    data object Screen : FeatureControl
}

/**
 * What changing a feature needs once the trial ran out (plan 020, D3). What protects the person never turns off
 * either way; this is only about the helper changing settings.
 */
internal enum class AfterTrial {
    /** Changing it asks for the purchase. */
    LOCKED,

    /** Its screen both changes things (asks for the purchase) and undoes them (always free). */
    MIXED,

    /** Always free: it only shows something, opens the phone's own settings, or undoes. */
    FREE,
}

/**
 * A configurable feature, declared once (plan 018). [explanation], [short], [example] and [limit] are the
 * «Más sobre esto» note; [example] is also what TalkBack reads for the preview. [defaultNote] says, in words,
 * what the feature starts as, and [docName] names it, both for `docs/FEATURES.md` (written in Spanish, like the docs).
 */
internal data class Feature(
    val id: String,
    val page: SettingsPage,
    val order: Int,
    val control: FeatureControl,
    @param:StringRes val title: Int?,
    @param:StringRes val explanation: Int?,
    @param:StringRes val short: Int? = null,
    @param:StringRes val example: Int? = null,
    @param:StringRes val limit: Int? = null,
    val places: List<HomePlace> = emptyList(),
    val afterTrial: AfterTrial,
    val docName: String,
    val defaultNote: String,
)

internal object FeatureCatalog {
    const val HOME_MODE = "home_mode"
    const val CLASSIC_LOCK = "classic_lock"
    const val CLASSIC_PAGE = "classic_page_layout"
    const val CLASSIC_FIXED = "classic_fixed_layout"
    const val CLEAN_LOOK = "clean_look"
    const val HOME_TILES = "home_tiles"
    const val TEXT_SIZE = "text_size"
    const val THEME = "theme"
    const val COLOR = "color"
    const val PHOTO = "home_photo"
    const val PHOTO_PLACE = "photo_place"
    const val PHOTO_LOCK = "photo_lock_screen"
    const val SILENCE_RISKY = "silence_risky"
    const val REPORTED_NUMBERS = "reported_numbers"
    const val INSTALL_APP = "install_app"
    const val RECOMMENDED_APPS = "recommended_apps"
    const val SILENCED_NUMBERS = "silenced_numbers"
    const val FAVORITES = "favorites"
    const val SCAM_CHECK = "scam_check"
    const val WEEKLY_CARD = "weekly_card"
    const val SHARED_MESSAGES = "shared_messages"
    const val READ_ALOUD = "read_aloud"
    const val MEDICINES = "medicines"
    const val DAY_PART = "day_part"
    const val TAP_GUARD = "tap_guard"
    const val SECRET_WORD = "secret_word"
    const val CHECK_IN = "check_in"
    const val WEEKLY_SUMMARY = "weekly_summary"
    const val RECEIVE_CHANGES = "receive_changes"
    const val BACKUP = "backup"
    const val SOS_BUTTON = "sos_button"
    const val STORAGE_BUTTON = "storage_button"
    const val TORCH_BUTTON = "torch_button"
    const val MAGNIFIER_BUTTON = "magnifier_button"
    const val TODAY_BUTTON = "today_button"
    const val NEWS_BUTTON = "news_button"
    const val PHONE_APP = "phone_app"
    const val ALWAYS_RING = "always_ring"
    const val QUIET_LOG = "quiet_log"
    const val DELIVERY_START = "delivery_start"
    const val NEW_APPS = "new_apps"
    const val ALLOWED_APPS = "allowed_apps"
    const val CAREFUL_APPS = "careful_apps"
    const val SPECIAL_ACCESS = "special_access"
    const val UNKNOWN_SOURCES = "unknown_sources"
    const val PAIRING = "pairing"
    const val PIN = "pin"
    const val NOTICE_SILENT = "notice_silent"
    const val NOTICE_AIRPLANE = "notice_airplane"
    const val NOTICE_BATTERY = "notice_battery"
    const val NOTICE_INTERNET = "notice_internet"
    const val NOTICE_PROTECTION = "notice_protection"
    const val NOTICE_STORAGE = "notice_storage"
    const val NOTICE_DANGER_APP = "notice_danger_app"
    const val NOTICE_RISKY_CALL = "notice_risky_call"
    const val NOTICE_ACCESS = "notice_access"
    const val PERMISSIONS = "permissions"
    const val DEFAULT_APPS = "default_apps"
    const val ABOUT = "about"

    val features: List<Feature> =
        listOf(
            Feature(
                HOME_MODE,
                SettingsPage.HOME,
                10,
                FeatureControl.Choice(
                    listOf(FeatureOption(R.string.home_mode_basic), FeatureOption(R.string.home_mode_classic)),
                    defaultIndex = 0,
                    preview = { HomeModePreview(it) },
                ),
                title = null,
                explanation = R.string.home_mode_body,
                short = R.string.home_mode_short,
                example = R.string.example_mode,
                limit = R.string.limit_mode,
                afterTrial = AfterTrial.LOCKED,
                docName = "Modo del inicio",
                defaultNote = "Básico",
            ),
            Feature(
                CLASSIC_LOCK,
                SettingsPage.HOME,
                20,
                FeatureControl.Switch(defaultOn = true, preview = { ClassicLockPreview(it) }),
                title = R.string.classic_lock_title,
                explanation = R.string.classic_lock_body,
                short = R.string.classic_lock_short,
                example = R.string.example_lock,
                afterTrial = AfterTrial.LOCKED,
                docName = "Bloquear íconos del Clásico",
                defaultNote = "Encendido",
            ),
            Feature(
                CLEAN_LOOK,
                SettingsPage.HOME,
                22,
                FeatureControl.Switch(defaultOn = false, preview = { CleanLookPreview(it) }),
                title = R.string.clean_look_title,
                explanation = R.string.clean_look_body,
                example = R.string.example_clean_look,
                afterTrial = AfterTrial.LOCKED,
                docName = "Aspecto limpio (solo el Clásico)",
                defaultNote = "Apagado",
            ),
            Feature(
                CLASSIC_PAGE,
                SettingsPage.HOME,
                30,
                FeatureControl.Screen,
                title = R.string.classic_page_layout_title,
                explanation = R.string.classic_page_layout_body,
                short = R.string.classic_page_layout_short,
                example = R.string.example_page,
                afterTrial = AfterTrial.LOCKED,
                docName = "Columnas de las pantallas del Clásico",
                defaultNote = "Las columnas que caben",
            ),
            Feature(
                CLASSIC_FIXED,
                SettingsPage.HOME,
                40,
                FeatureControl.Screen,
                title = R.string.classic_fixed_layout_title,
                explanation = R.string.classic_fixed_layout_body,
                short = R.string.classic_fixed_layout_short,
                example = R.string.example_fixed,
                afterTrial = AfterTrial.LOCKED,
                docName = "Fijas del Clásico",
                defaultNote = "Una línea de 4",
            ),
            Feature(
                HOME_TILES,
                SettingsPage.HOME,
                50,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.tiles_body,
                short = R.string.tiles_short,
                example = R.string.example_tiles,
                places =
                    listOf(
                        HomePlace.Tile(HomeTiles.PHONE),
                        HomePlace.Tile(HomeTiles.MESSAGES),
                        HomePlace.Tile(HomeTiles.CAMERA),
                        HomePlace.Tile(HomeTiles.PHOTOS),
                        HomePlace.Tile(HomeTiles.FAMILY),
                        HomePlace.QuietRow(HomeTiles.HELP),
                    ),
                afterTrial = AfterTrial.MIXED,
                docName = "Botones del inicio",
                defaultNote = "El orden de fábrica",
            ),
            Feature(
                TEXT_SIZE,
                SettingsPage.HOME,
                60,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.text_size_normal),
                        FeatureOption(R.string.text_size_large),
                        FeatureOption(R.string.text_size_larger),
                        FeatureOption(R.string.text_size_largest),
                    ),
                    defaultIndex = 0,
                    preview = { TextSizePreview(it) },
                ),
                title = R.string.text_size_title,
                explanation = R.string.text_size_body,
                example = R.string.example_text,
                limit = R.string.limit_text,
                afterTrial = AfterTrial.LOCKED,
                docName = "Tamaño del texto",
                defaultNote = "Normal",
            ),
            Feature(
                THEME,
                SettingsPage.HOME,
                70,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.options_theme_system),
                        FeatureOption(R.string.options_theme_light),
                        FeatureOption(R.string.options_theme_dark),
                    ),
                    defaultIndex = 0,
                    preview = { ThemePreview(it) },
                ),
                title = R.string.options_theme,
                explanation = R.string.options_theme_body,
                example = R.string.example_theme,
                afterTrial = AfterTrial.LOCKED,
                docName = "Tema",
                defaultNote = "Tema del teléfono",
            ),
            Feature(
                COLOR,
                SettingsPage.HOME,
                80,
                FeatureControl.Choice(
                    paletteOptions(),
                    defaultIndex = 0,
                    preview = { ColorPreview(it) },
                    columns = 2,
                ),
                title = R.string.options_color,
                explanation = R.string.options_color_body,
                example = R.string.options_color_body,
                afterTrial = AfterTrial.LOCKED,
                docName = "Color",
                defaultNote = "Petróleo",
            ),
            Feature(
                PHOTO,
                SettingsPage.HOME,
                90,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.photo_body,
                example = R.string.example_photo,
                afterTrial = AfterTrial.MIXED,
                docName = "Foto de la familia",
                defaultNote = "Sin foto",
            ),
            Feature(
                TAP_GUARD,
                SettingsPage.HOME,
                97,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.tap_guard_off),
                        FeatureOption(R.string.tap_guard_half),
                        FeatureOption(R.string.tap_guard_one),
                    ),
                    defaultIndex = 0,
                    preview = { TapGuardPreview(it) },
                ),
                title = R.string.tap_guard_title,
                explanation = R.string.tap_guard_body,
                limit = R.string.tap_guard_limit,
                places = emptyList(),
                afterTrial = AfterTrial.LOCKED,
                docName = "Ignorar toques repetidos",
                defaultNote = "No",
            ),
            Feature(
                DAY_PART,
                SettingsPage.HOME,
                95,
                FeatureControl.Switch(defaultOn = false, preview = { DayPartPreview(it) }),
                title = R.string.day_part_title,
                explanation = R.string.day_part_body,
                places = listOf(HomePlace.Clock),
                afterTrial = AfterTrial.LOCKED,
                docName = "Decir el momento del día",
                defaultNote = "Apagado",
            ),
            Feature(
                READ_ALOUD,
                SettingsPage.HOME,
                96,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.read_aloud_off),
                        FeatureOption(R.string.read_aloud_button),
                        FeatureOption(R.string.read_aloud_auto),
                    ),
                    defaultIndex = 0,
                    preview = { ReadAloudPreview(it) },
                ),
                title = R.string.read_aloud_title,
                explanation = R.string.read_aloud_body,
                places = emptyList(),
                afterTrial = AfterTrial.LOCKED,
                docName = "Leer en voz alta",
                defaultNote = "No",
            ),
            Feature(
                PHOTO_PLACE,
                SettingsPage.HOME,
                92,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.photo_place_background),
                        FeatureOption(R.string.photo_place_frame),
                        FeatureOption(R.string.photo_place_clock),
                    ),
                    defaultIndex = 2,
                    preview = { PhotoPlacePreview(it) },
                ),
                title = R.string.photo_place_title,
                explanation = R.string.photo_place_body,
                limit = R.string.photo_place_frame_limit,
                places = listOf(HomePlace.Clock),
                afterTrial = AfterTrial.LOCKED,
                docName = "Dónde va la foto",
                defaultNote = "Junto al reloj (quien ya tenía foto de fondo, de fondo)",
            ),
            Feature(
                PHOTO_LOCK,
                SettingsPage.HOME,
                94,
                FeatureControl.Switch(defaultOn = false, preview = { PhotoLockPreview(it) }),
                title = R.string.photo_lock_title,
                explanation = R.string.photo_lock_body,
                afterTrial = AfterTrial.MIXED,
                docName = "Ponerla también en la pantalla de bloqueo",
                defaultNote = "Apagado",
            ),
            Feature(
                SILENCE_RISKY,
                SettingsPage.CALLS,
                10,
                FeatureControl.Switch(defaultOn = false, preview = { SilencePreview(it) }),
                title = R.string.options_silence,
                explanation = R.string.options_silence_warning,
                example = R.string.example_silence,
                afterTrial = AfterTrial.LOCKED,
                docName = "Silenciar llamadas con señales de riesgo",
                defaultNote = "Apagado",
            ),
            Feature(
                REPORTED_NUMBERS,
                SettingsPage.CALLS,
                12,
                FeatureControl.Switch(defaultOn = true, preview = { ReportedPreview(it) }),
                title = R.string.reported_switch,
                explanation = R.string.reported_body,
                example = R.string.example_reported,
                afterTrial = AfterTrial.FREE,
                docName = "Números reportados en EE. UU.",
                defaultNote = "Encendido, solo en un teléfono de EE. UU. (no aparece en otro país)",
            ),
            Feature(
                SCAM_CHECK,
                SettingsPage.TOOLS,
                50,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.scam_check_body,
                places = listOf(HomePlace.Tile(HomeTiles.SCAM_CHECK)),
                afterTrial = AfterTrial.FREE,
                docName = "¿Esto es una estafa?",
                defaultNote = "Siempre en Ayuda; el botón empieza oculto",
            ),
            Feature(
                WEEKLY_CARD,
                SettingsPage.TOOLS,
                110,
                FeatureControl.Switch(defaultOn = false, preview = { WeeklyCardPreview(it) }),
                title = R.string.weekly_card_switch,
                explanation = R.string.weekly_card_body,
                places = listOf(HomePlace.Header(HeaderSlot.WEEKLY_CARD)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Tarjeta de la semana en el inicio",
                defaultNote = "Apagado",
            ),
            Feature(
                SHARED_MESSAGES,
                SettingsPage.SAFETY,
                42,
                FeatureControl.Switch(defaultOn = true, preview = { SharedMessagePreview(it) }),
                title = R.string.shared_messages_switch,
                explanation = R.string.shared_messages_body,
                places = emptyList(),
                afterTrial = AfterTrial.LOCKED,
                docName = "Revisar mensajes compartidos",
                defaultNote = "Encendido",
            ),
            Feature(
                SECRET_WORD,
                SettingsPage.TOOLS,
                100,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.secret_word_settings_body,
                places = emptyList(),
                afterTrial = AfterTrial.MIXED,
                docName = "Palabra secreta",
                defaultNote = "Sin palabra",
            ),
            Feature(
                SOS_BUTTON,
                SettingsPage.TOOLS,
                10,
                FeatureControl.Switch(defaultOn = true, preview = { ToolTilePreview(HomeTiles.SOS, it) }),
                title = R.string.sos_button_title,
                explanation = R.string.sos_button_body,
                places = listOf(HomePlace.Tile(HomeTiles.SOS)),
                afterTrial = AfterTrial.FREE,
                docName = "Botón «Necesito ayuda»",
                defaultNote = "En el inicio",
            ),
            Feature(
                STORAGE_BUTTON,
                SettingsPage.TOOLS,
                30,
                FeatureControl.Switch(defaultOn = false, preview = { ToolTilePreview(HomeTiles.STORAGE, it) }),
                title = R.string.storage_button_title,
                explanation = R.string.storage_button_body,
                places = listOf(HomePlace.QuietRow(HomeTiles.STORAGE)),
                afterTrial = AfterTrial.FREE,
                docName = "Botón «Espacio del teléfono»",
                defaultNote = "Oculto (quien actualiza lo conserva)",
            ),
            Feature(
                TORCH_BUTTON,
                SettingsPage.TOOLS,
                60,
                FeatureControl.Switch(defaultOn = false, preview = { ToolTilePreview(HomeTiles.TORCH, it) }),
                title = R.string.torch_button_title,
                explanation = R.string.torch_button_body,
                places = listOf(HomePlace.Tile(HomeTiles.TORCH)),
                afterTrial = AfterTrial.FREE,
                docName = "Botón Linterna",
                defaultNote = "Oculto",
            ),
            Feature(
                MAGNIFIER_BUTTON,
                SettingsPage.TOOLS,
                65,
                FeatureControl.Switch(defaultOn = false, preview = { ToolTilePreview(HomeTiles.MAGNIFIER, it) }),
                title = R.string.magnifier_button_title,
                explanation = R.string.magnifier_button_body,
                places = listOf(HomePlace.Tile(HomeTiles.MAGNIFIER)),
                afterTrial = AfterTrial.FREE,
                docName = "Botón Lupa",
                defaultNote = "Oculto",
            ),
            Feature(
                TODAY_BUTTON,
                SettingsPage.TOOLS,
                66,
                FeatureControl.Switch(defaultOn = false, preview = { ToolTilePreview(HomeTiles.TODAY, it) }),
                title = R.string.today_button_title,
                explanation = R.string.today_button_body,
                places = listOf(HomePlace.Tile(HomeTiles.TODAY)),
                afterTrial = AfterTrial.FREE,
                docName = "Página Hoy (en el Clásico, la primera página; en el Básico, un botón)",
                defaultNote = "Oculta",
            ),
            Feature(
                NEWS_BUTTON,
                SettingsPage.TOOLS,
                67,
                FeatureControl.Switch(defaultOn = false, preview = { ToolTilePreview(HomeTiles.NEWS, it) }),
                title = R.string.news_button_title,
                explanation = R.string.news_button_body,
                places = listOf(HomePlace.Tile(HomeTiles.NEWS)),
                afterTrial = AfterTrial.FREE,
                docName = "Botón Noticias",
                defaultNote = "Oculto",
            ),
            Feature(
                FAVORITES,
                SettingsPage.TOOLS,
                40,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.favorites_edit_body,
                places = listOf(HomePlace.Tile(HomeTiles.FAVORITES)),
                afterTrial = AfterTrial.MIXED,
                docName = "Favoritos",
                defaultNote = "Vacía; el botón empieza oculto",
            ),
            Feature(
                SILENCED_NUMBERS,
                SettingsPage.CALLS,
                20,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.options_numbers_body,
                example = R.string.example_numbers,
                afterTrial = AfterTrial.MIXED,
                docName = "Números silenciados y rechazados",
                defaultNote = "Vacía",
            ),
            Feature(
                PHONE_APP,
                SettingsPage.CALLS,
                5,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.phone_app_body,
                afterTrial = AfterTrial.MIXED,
                docName = "Nonno como app de teléfono",
                defaultNote = "Apagado (la activa el familiar; Android pregunta)",
            ),
            Feature(
                ALWAYS_RING,
                SettingsPage.CALLS,
                30,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.ban_always,
                example = R.string.example_always,
                afterTrial = AfterTrial.MIXED,
                docName = "Siempre suenan",
                defaultNote = "Vacía",
            ),
            Feature(
                QUIET_LOG,
                SettingsPage.CALLS,
                40,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.ban_log_open,
                example = R.string.example_log,
                afterTrial = AfterTrial.FREE,
                docName = "Llamadas silenciadas y rechazadas",
                defaultNote = "—",
            ),
            Feature(
                DELIVERY_START,
                SettingsPage.TOOLS,
                20,
                FeatureControl.Choice(
                    listOf(
                        FeatureOption(R.string.delivery_options_home),
                        FeatureOption(R.string.delivery_options_pin),
                        FeatureOption(R.string.delivery_options_off),
                    ),
                    defaultIndex = 0,
                    preview = { DeliveryStartPreview(it) },
                ),
                title = R.string.delivery_options_title,
                explanation = R.string.delivery_options_body,
                short = R.string.delivery_options_short,
                example = R.string.example_delivery,
                limit = R.string.notice_delivery,
                places = listOf(HomePlace.QuietRow(HomeTiles.DELIVERY)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Ventana «espero una entrega»",
                defaultNote = "Desde el inicio; el botón empieza oculto (quien actualiza lo conserva)",
            ),
            Feature(
                INSTALL_APP,
                SettingsPage.APPS,
                5,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.install_app_body,
                afterTrial = AfterTrial.FREE,
                docName = "Instalar una app",
                defaultNote = "Abre Google Play; lo que se instala espera al familiar con el PIN",
            ),
            Feature(
                RECOMMENDED_APPS,
                SettingsPage.APPS,
                7,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.rec_settings_body,
                afterTrial = AfterTrial.FREE,
                docName = "Apps recomendadas",
                defaultNote = "Una lista corta con su porqué; Nonno no está afiliado",
            ),
            Feature(
                NEW_APPS,
                SettingsPage.APPS,
                10,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.apps_settings_body,
                short = R.string.apps_settings_short,
                example = R.string.example_apps_new,
                limit = R.string.limit_apps_new,
                afterTrial = AfterTrial.MIXED,
                docName = "Apps nuevas",
                defaultNote = "Fuera del inicio hasta que el familiar la permite",
            ),
            Feature(
                ALLOWED_APPS,
                SettingsPage.APPS,
                20,
                FeatureControl.Screen,
                title = null,
                explanation = null,
                afterTrial = AfterTrial.MIXED,
                docName = "Apps permitidas",
                defaultNote = "Las de fábrica",
            ),
            Feature(
                CAREFUL_APPS,
                SettingsPage.APPS,
                30,
                FeatureControl.Screen,
                title = R.string.options_apps_title,
                explanation = R.string.options_apps_body,
                example = R.string.example_careful,
                limit = R.string.limit_careful,
                afterTrial = AfterTrial.FREE,
                docName = "Apps de cuidado",
                defaultNote = "Play, Facebook, navegador, Archivos, Ajustes",
            ),
            Feature(
                SPECIAL_ACCESS,
                SettingsPage.SAFETY,
                10,
                FeatureControl.Screen,
                title = null,
                explanation = null,
                afterTrial = AfterTrial.MIXED,
                docName = "Acceso especial y lista de protección",
                defaultNote = "—",
            ),
            Feature(
                UNKNOWN_SOURCES,
                SettingsPage.SAFETY,
                20,
                FeatureControl.Screen,
                title = R.string.options_sources_title,
                explanation = R.string.options_sources_body,
                example = R.string.example_sources,
                afterTrial = AfterTrial.FREE,
                docName = "Apps de orígenes desconocidos",
                defaultNote = "El ajuste del teléfono",
            ),
            Feature(
                RECEIVE_CHANGES,
                SettingsPage.TOOLS,
                120,
                FeatureControl.Switch(defaultOn = true, preview = { ChangesPreview(it) }),
                title = R.string.changes_title,
                explanation = R.string.changes_body,
                places = emptyList(),
                afterTrial = AfterTrial.MIXED,
                docName = "Recibir cambios de tu familiar",
                defaultNote = "Encendido",
            ),
            Feature(
                CHECK_IN,
                SettingsPage.TOOLS,
                80,
                FeatureControl.Choice(
                    CheckInRules.HOURS.map { hour ->
                        if (hour < 0) {
                            FeatureOption(R.string.checkin_off)
                        } else {
                            FeatureOption(
                                R.string.checkin_hour,
                                text = { stringResource(R.string.checkin_hour, hourText(hour)) },
                                docLabel = "A las $hour",
                            )
                        }
                    },
                    defaultIndex = 0,
                    preview = { CheckInPreview(it) },
                ),
                title = R.string.checkin_title,
                explanation = R.string.checkin_body,
                places = listOf(HomePlace.Header(HeaderSlot.CHECK_IN)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso diario «estoy bien»",
                defaultNote = "No",
            ),
            Feature(
                WEEKLY_SUMMARY,
                SettingsPage.TOOLS,
                90,
                FeatureControl.Switch(defaultOn = false, preview = { SummaryPreview(it) }),
                title = R.string.summary_title,
                explanation = R.string.summary_body,
                // It shares the check-in notice: the Dynamic Header shows the daily one first, then the summary.
                places = emptyList(),
                afterTrial = AfterTrial.LOCKED,
                docName = "Resumen semanal",
                defaultNote = "Apagado; usa el lugar del aviso diario",
            ),
            Feature(
                PAIRING,
                SettingsPage.FAMILY,
                10,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.pair_consent_body,
                example = R.string.example_pair,
                afterTrial = AfterTrial.MIXED,
                docName = "Emparejamiento",
                defaultNote = "Sin familiar",
            ),
            Feature(
                PIN,
                SettingsPage.FAMILY,
                20,
                FeatureControl.Screen,
                title = null,
                explanation = null,
                afterTrial = AfterTrial.FREE,
                docName = "Cambiar el PIN",
                defaultNote = "Sin PIN de fábrica",
            ),
            Feature(
                BACKUP,
                SettingsPage.TOOLS,
                130,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.backup_settings_body,
                places = emptyList(),
                afterTrial = AfterTrial.FREE,
                docName = "Respaldo",
                defaultNote = "Sin respaldo",
            ),
            Feature(
                MEDICINES,
                SettingsPage.TOOLS,
                70,
                FeatureControl.Screen,
                title = null,
                explanation = R.string.medicines_body,
                places = listOf(HomePlace.Header(HeaderSlot.MEDICINE)),
                afterTrial = AfterTrial.MIXED,
                docName = "Medicamentos",
                defaultNote = "Sin recordatorios",
            ),
            Feature(
                NOTICE_SILENT,
                SettingsPage.STATUS,
                1,
                FeatureControl.Switch(defaultOn = true, preview = { PhoneNoticePreview(PhoneProblem.SILENT, it) }),
                title = R.string.notice_silent_switch,
                explanation = R.string.notices_body,
                example = R.string.notices_body,
                places = listOf(HomePlace.Header(HeaderSlot.SILENT)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: el teléfono en silencio",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_AIRPLANE,
                SettingsPage.STATUS,
                2,
                FeatureControl.Switch(defaultOn = true, preview = { PhoneNoticePreview(PhoneProblem.AIRPLANE, it) }),
                title = R.string.notice_airplane_switch,
                explanation = R.string.notices_body,
                example = R.string.notices_body,
                limit = R.string.notice_airplane_limit,
                places = listOf(HomePlace.Header(HeaderSlot.NO_SIGNAL)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: modo avión",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_BATTERY,
                SettingsPage.STATUS,
                3,
                FeatureControl.Switch(defaultOn = true, preview = { PhoneNoticePreview(PhoneProblem.LOW_BATTERY, it) }),
                title = R.string.notice_battery_switch,
                explanation = R.string.notice_battery_body,
                example = R.string.notices_body,
                places = listOf(HomePlace.Header(HeaderSlot.LOW_BATTERY)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: batería baja",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_INTERNET,
                SettingsPage.STATUS,
                4,
                FeatureControl.Switch(defaultOn = true, preview = { PhoneNoticePreview(PhoneProblem.NO_INTERNET, it) }),
                title = R.string.notice_internet_switch,
                explanation = R.string.notice_internet_body,
                example = R.string.notices_body,
                limit = R.string.notice_internet_limit,
                places = listOf(HomePlace.Header(HeaderSlot.NO_INTERNET)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: sin internet",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_PROTECTION,
                SettingsPage.STATUS,
                0,
                FeatureControl.Switch(
                    defaultOn = true,
                    preview = { PhoneNoticePreview(PhoneProblem.PROTECTION_OFF, it) },
                ),
                title = R.string.notice_protection_switch,
                explanation = R.string.notice_protection_body,
                example = R.string.notices_body,
                places = listOf(HomePlace.Header(HeaderSlot.PROTECTION_OFF)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: Nonno no puede avisar de las llamadas",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_STORAGE,
                SettingsPage.STATUS,
                5,
                FeatureControl.Switch(
                    defaultOn = true,
                    preview = { PhoneNoticePreview(PhoneProblem.STORAGE_FULL, it) },
                ),
                title = R.string.notice_storage_switch,
                explanation = R.string.notice_storage_body,
                example = R.string.notices_body,
                places = listOf(HomePlace.Header(HeaderSlot.STORAGE_FULL)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: el teléfono casi lleno",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_DANGER_APP,
                SettingsPage.APPS,
                15,
                FeatureControl.Switch(defaultOn = true, preview = { DangerAppNoticePreview(it) }),
                title = R.string.notice_danger_app_switch,
                explanation = R.string.notice_danger_app_body,
                places = listOf(HomePlace.Header(HeaderSlot.DANGER_APP)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: se instaló una app peligrosa",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_RISKY_CALL,
                SettingsPage.CALLS,
                15,
                FeatureControl.Switch(defaultOn = true, preview = { RiskyCallNoticePreview(it) }),
                title = R.string.notice_risky_call_switch,
                explanation = R.string.notice_risky_call_body,
                places = listOf(HomePlace.Header(HeaderSlot.RISKY_CALL)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: te llamó un número con señales de estafa",
                defaultNote = "Encendido",
            ),
            Feature(
                NOTICE_ACCESS,
                SettingsPage.SAFETY,
                15,
                FeatureControl.Switch(defaultOn = true, preview = { AccessNoticePreview(it) }),
                title = R.string.notice_access_switch,
                explanation = R.string.notice_access_body,
                places = listOf(HomePlace.Header(HeaderSlot.SPECIAL_ACCESS)),
                afterTrial = AfterTrial.LOCKED,
                docName = "Aviso: una app puede ver tu teléfono",
                defaultNote = "Encendido",
            ),
            Feature(
                PERMISSIONS,
                SettingsPage.STATUS,
                10,
                FeatureControl.Screen,
                title = null,
                explanation = null,
                afterTrial = AfterTrial.FREE,
                docName = "Permisos",
                defaultNote = "—",
            ),
            Feature(
                DEFAULT_APPS,
                SettingsPage.STATUS,
                20,
                FeatureControl.Screen,
                title = R.string.options_defaults,
                explanation = null,
                afterTrial = AfterTrial.FREE,
                docName = "Apps predeterminadas",
                defaultNote = "—",
            ),
            Feature(
                ABOUT,
                SettingsPage.ABOUT,
                10,
                FeatureControl.Screen,
                title = null,
                explanation = null,
                afterTrial = AfterTrial.FREE,
                docName = "Versión, términos y privacidad",
                defaultNote = "—",
            ),
        )

    fun on(page: SettingsPage): List<Feature> = features.filter { it.page == page }.sortedBy { it.order }
}
