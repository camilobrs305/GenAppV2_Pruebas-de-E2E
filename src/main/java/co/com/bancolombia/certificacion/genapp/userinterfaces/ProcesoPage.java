package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

/**
 * UI Map del módulo Proceso (RC02 Crear Flujo, RC03/RC04 Administrar Flujo).
 *
 * NOTA TÉCNICA — Inspección DOM real (23/06/2026):
 *   - GenApp Crear Flujo: la app Power Apps NO asigna aria-labels significativos.
 *     Casi todos los elementos tienen aria-label="GenApp" o vacío.
 *     → Se usan selectores XPath por texto visible (normalize-space(.)).
 *   - GenApp Administrar Flujo: sí usa aria-labels propios (GalTable, btn_NavGalTable…).
 *     → Se usan selectores por aria-label.
 */
public final class ProcesoPage {

    private ProcesoPage() {
    }

    // ─── Portal: navegación a módulos (dentro de iframe fullscreen-app-host) ─────

    /**
     * Galería principal del portal con los tiles de módulos.
     * El texto de cada tile incluye el nombre del módulo.
     */
    public static final Target GAL_PORTAL =
            Target.the("galería del portal")
                    .locatedBy("//*[@aria-label='gal_ContenidoBody']");

    /**
     * Botón "Navegar" de cada tile — todos tienen aria-label="btn_NavCopy".
     * Usar el N-ésimo elemento: .resolveAllFor(actor).get(index)
     */
    public static final Target BTN_NAVEGAR_PORTAL =
            Target.the("botón Navegar del portal")
                    .locatedBy("//*[@aria-label='btn_NavCopy']");

    // ─── RC02: GenApp Crear Flujo ─────────────────────────────────────────────────
    // Selectores por texto (DOM real no usa aria-labels específicos)

    /** Pantalla principal del módulo Crear Flujo. */
    public static final Target SCREEN_CREAR_FLUJO =
            Target.the("pantalla Crear Flujo")
                    .locatedBy("//*[@aria-label='CreacionAplicacionesScreen']");

    /** Stepper completo de pasos (contiene los 4 tabs). */
    public static final Target STEPPER_PASOS =
            Target.the("stepper de pasos del flujo")
                    .locatedBy("//*[normalize-space(text())='Parámetros del flujo' or normalize-space(.)='Parámetros del flujo']");

    /** Tab paso 1: Parámetros del flujo — native button appmagic-button-container. */
    public static final Target TAB_PARAMETROS_FLUJO =
            Target.the("tab Parámetros del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Parámetros del flujo']]");

    /** Tab paso 2: Actividades del flujo — native button appmagic-button-container. */
    public static final Target TAB_ACTIVIDADES_FLUJO =
            Target.the("tab Actividades del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Actividades del flujo']]");

    /** Tab paso 3: Campos por actividad — native button appmagic-button-container. */
    public static final Target TAB_CAMPOS_ACTIVIDAD =
            Target.the("tab Campos por actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Campos por actividad']]");

    /** Tab paso 4: Certificación del flujo — native button appmagic-button-container. */
    public static final Target TAB_CERTIFICACION_FLUJO =
            Target.the("tab Certificación del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Certificación del flujo']]");

    /** Estado vacío — aparece cuando no hay parámetros creados aún. */
    public static final Target LBL_ESTADO_VACIO =
            Target.the("estado vacío sin parámetros")
                    .locatedBy("//*[normalize-space(text())='No hay ningún elemento para mostrar']");

    /** Texto de ayuda del estado vacío. */
    public static final Target LBL_AYUDA_ESTADO_VACIO =
            Target.the("ayuda estado vacío")
                    .locatedBy("//*[normalize-space(text())='Crea los parámetros de tu flujo para comenzar']");

    /** Botón "Crear parámetros" — native &lt;button class="appmagic-button-container"&gt; al pie de la pantalla. */
    public static final Target BTN_CREAR_PARAMETROS =
            Target.the("botón Crear parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Crear parámetros']]");

    // ─── RC02: Popup "Crear parámetros" ──────────────────────────────────────────

    /**
     * Indicador de que el formulario "Crear parámetros" está abierto.
     * Se detecta por el input de NOMBRE DEL FLUJO con su placeholder único.
     * (El DOM real no tiene un heading "Crear parámetros" dentro del popup.)
     */
    public static final Target POPUP_TITULO_CREAR_PARAMETROS =
            Target.the("formulario Crear parámetros abierto")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia']");

    /** Subtítulo del popup. */
    public static final Target POPUP_SUBTITULO =
            Target.the("subtítulo popup parámetros")
                    .locatedBy("//*[normalize-space(text())='Configura los parámetros del flujo']");

    /**
     * Campo de texto NOMBRE DEL FLUJO (primer input en el popup).
     * Todos los inputs tienen aria-label='GenApp' — se usa posición ordinal.
     */
    public static final Target INPUT_NOMBRE_FLUJO =
            Target.the("campo Nombre del flujo")
                    .locatedBy("(//input[@aria-label='GenApp'])[1]");

    /**
     * Dropdown CATEGORÍA (primer elemento 'Buscar elementos...').
     * aria-label='input_FilterStatus_Example'
     */
    public static final Target DDL_CATEGORIA =
            Target.the("dropdown Categoría")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    /**
     * Dropdown ÁREA (segundo elemento 'Buscar elementos...').
     */
    public static final Target DDL_AREA =
            Target.the("dropdown Área")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[2]");

    /**
     * Dropdown PROCESO (tercer elemento 'Buscar elementos...').
     */
    public static final Target DDL_PROCESO =
            Target.the("dropdown Proceso")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[3]");

    /**
     * Segundo input de texto en el popup (campo SIGLA / NOMBRE CORTO).
     */
    public static final Target INPUT_SIGLA =
            Target.the("campo Sigla / nombre corto")
                    .locatedBy("(//input[@aria-label='GenApp'])[2]");

    /**
     * Tercer input de texto (campo DESCRIPCIÓN / amplio).
     */
    public static final Target INPUT_DESCRIPCION =
            Target.the("campo Descripción")
                    .locatedBy("(//input[@aria-label='GenApp'])[3]");

    /** Sección de configuraciones adicionales. */
    public static final Target LBL_CONFIG_ADICIONALES =
            Target.the("sección Configuraciones adicionales")
                    .locatedBy("//*[normalize-space(text())='CONFIGURACIONES ADICIONALES']");

    /** Switch "Restringir consulta de casos" (primero). */
    public static final Target SWITCH_RESTRINGIR_CONSULTA =
            Target.the("switch Restringir consulta de casos")
                    .locatedBy("(//input[@role='switch' and @aria-label='GenApp'])[1]");

    /** Switch "Restringir radicación" (segundo). */
    public static final Target SWITCH_RESTRINGIR_RADICACION =
            Target.the("switch Restringir radicación")
                    .locatedBy("(//input[@role='switch' and @aria-label='GenApp'])[2]");

    /** Switch "Carga masiva" (tercero). */
    public static final Target SWITCH_CARGA_MASIVA =
            Target.the("switch Carga masiva")
                    .locatedBy("(//input[@role='switch' and @aria-label='GenApp'])[3]");

    /** Botón "Cancelar" en el popup — native &lt;button class="appmagic-button-container"&gt;. */
    public static final Target BTN_CANCELAR_PARAMETROS =
            Target.the("botón Cancelar parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Cancelar']]");

    /**
     * Botón "Guardar parámetros" — native &lt;button class="appmagic-button-container"&gt;.
     * Tiene disabled="true" cuando el formulario está vacío (CP03).
     * data-control-name="btn_guardarpopup_CreacionAplicacionesScreen"
     */
    public static final Target BTN_GUARDAR_PARAMETROS =
            Target.the("botón Guardar parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar parámetros']]");

    // ─── RC03/RC04: GenApp Administrar Flujo — SeleccionFlujoScreen ──────────────
    // Flujo real (confirmado por inspección DOM 23/06/2026):
    //   1. SeleccionFlujoScreen: DDL_SELECCION_CATEGORIA → option → DDL_SELECCION_FLUJO → option → "Ir a configurar"
    //   2. ConfiguracionUsuariosScreen: "Configurar flujo"
    //   3. CreacionActividadesScreen: tabs de Actividades, Campos, etc.

    /** Pantalla inicial de selección de flujo. */
    public static final Target SCREEN_SELECCION_FLUJO =
            Target.the("pantalla Selección de Flujo")
                    .locatedBy("//*[@aria-label='SeleccionFlujoScreen']");

    /**
     * Dropdown CATEGORÍA en SeleccionFlujoScreen.
     * aria-label='input_FilterStatus_Example' — primer elemento.
     */
    public static final Target DDL_SELECCION_CATEGORIA =
            Target.the("dropdown Categoría en Selección de Flujo")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    /**
     * Dropdown FLUJO en SeleccionFlujoScreen.
     * Tras seleccionar CATEGORÍA, el FLUJO queda como el único aria-label='input_FilterStatus_Example'
     * (la CATEGORÍA obtiene un aria-label distinto con el valor seleccionado).
     */
    public static final Target DDL_SELECCION_FLUJO =
            Target.the("dropdown Flujo en Selección de Flujo")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    /** Primera opción de cualquier dropdown Power Apps (role=option). */
    public static final Target PRIMERA_OPCION_DROPDOWN =
            Target.the("primera opción en dropdown")
                    .locatedBy("(//*[@role='option'])[1]");

    /** Botón "Ir a configurar" al final de SeleccionFlujoScreen — native appmagic-button-container. */
    public static final Target BTN_IR_A_CONFIGURAR =
            Target.the("botón Ir a configurar")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Ir a configurar']]");

    // ─── ConfiguracionUsuariosScreen ─────────────────────────────────────────────

    /** Galería de usuarios en ConfiguracionUsuariosScreen. aria-label='gal_Example'. */
    public static final Target GAL_USUARIOS_ADMIN =
            Target.the("galería de usuarios en Administrar")
                    .locatedBy("//*[@aria-label='gal_Example']");

    /** Botón "Configurar flujo" en ConfiguracionUsuariosScreen — native appmagic-button-container. */
    public static final Target BTN_CONFIGURAR_FLUJO_REAL =
            Target.the("botón Configurar flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Configurar flujo']]");

    // ─── CreacionActividadesScreen (RC03/RC04) ────────────────────────────────────

    /** Pantalla de creación/configuración de actividades (confirmada aria-label). */
    public static final Target SCREEN_CREACION_ACTIVIDADES =
            Target.the("pantalla Creación de Actividades")
                    .locatedBy("//*[@aria-label='CreacionActividadesScreen']");

    /**
     * Tab "Actividades del flujo" — native appmagic-button-container.
     */
    public static final Target TAB_ACTIVIDADES =
            Target.the("tab Actividades del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Actividades del flujo']]");

    /**
     * Tab "Campos por actividad" — native appmagic-button-container.
     */
    public static final Target TAB_CAMPOS =
            Target.the("tab Campos por actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Campos por actividad']]");

    /**
     * Botón "Crear actividad" en la lista de actividades — native appmagic-button-container.
     */
    public static final Target BTN_CREAR_ACTIVIDAD =
            Target.the("botón Crear actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Crear actividad']]");

    /**
     * Ítems de la galería de actividades.
     * En el DOM real son divs role=listitem que contienen botones "Editar"/"Eliminar".
     */
    public static final Target GAL_ACTIVIDADES =
            Target.the("galería de actividades")
                    .locatedBy("//*[@role='listitem' and .//*[normalize-space(.)='Editar']]");

    /**
     * Primera tarjeta de actividad.
     */
    public static final Target PRIMERA_ACTIVIDAD =
            Target.the("primera actividad")
                    .locatedBy("(//*[@role='listitem'])[1]");

    /**
     * Actividad por el nombre truncado visible en tarjeta.
     * Usa normalize-space sobre divs role=button dentro del listitem.
     */
    public static final Target ACTIVIDAD_POR_NOMBRE =
            Target.the("actividad '{0}' en la galería")
                    .locatedBy("(//*[@role='listitem']//*[@role='button' and contains(normalize-space(.),'{0}')])[1]");

    /**
     * Botón "Editar" dentro de una tarjeta de actividad — native appmagic-button-container.
     * Existen múltiples; usar el primero visible.
     */
    public static final Target BTN_EDITAR_ACTIVIDAD =
            Target.the("botón Editar actividad")
                    .locatedBy("(//*[(@role='button' or self::button) and (normalize-space(.)='Editar' or .//div[normalize-space(text())='Editar'])])[1]");

    /**
     * Botón "Editar" en la cabecera del detalle de parámetros — native appmagic-button-container.
     * Aparece cuando hay un flujo ya creado y se quiere modificar.
     */
    public static final Target BTN_EDITAR_PARAMETROS =
            Target.the("botón Editar parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']]");

    /**
     * Botón "Eliminar" dentro de una tarjeta de actividad — native appmagic-button-container.
     */
    public static final Target BTN_ELIMINAR_ACTIVIDAD =
            Target.the("botón Eliminar actividad")
                    .locatedBy("(//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Eliminar']])[1]");

    // ─── RC03: Popup Crear Actividad ──────────────────────────────────────────────
    // Selectores confirmados por inspección DOM real (23/06/2026).

    /**
     * Campo nombre en el popup Crear actividad.
     * aria-label='GenApp', primer input visible cuando el popup está abierto.
     */
    public static final Target INPUT_NOMBRE_ACTIVIDAD =
            Target.the("campo nombre de actividad")
                    .locatedBy("(//input[@aria-label='GenApp'])[1]");

    /**
     * Dropdown tipo de asignación en el popup Crear actividad.
     * aria-label='input_FilterStatus_Example' — único en contexto del popup.
     */
    public static final Target DDL_ASIGNACION =
            Target.the("dropdown asignación")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    /**
     * Campo duración en el popup Crear actividad.
     * aria-label='GenApp', segundo input visible cuando el popup está abierto.
     */
    public static final Target INPUT_DURACION =
            Target.the("campo duración")
                    .locatedBy("(//input[@aria-label='GenApp'])[2]");

    /**
     * Botón "Guardar actividad" en el popup — native appmagic-button-container.
     */
    public static final Target BTN_GUARDAR_ACTIVIDAD =
            Target.the("botón Guardar actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar actividad']]");

    // ─── RC04: Crear Campos ───────────────────────────────────────────────────────
    // Nota: el popup "Crear campo" no fue capturado en la inspección DOM del 23/06/2026
    // porque el popup "Crear actividad" estaba abierto al intentar cambiar de tab.
    // Los selectores RC04 son estimados por analogía con RC03 + patrones Power Apps.
    // Requieren verificación en próxima inspección.

    /** Botón "Crear campo" en la sección Campos por actividad — native appmagic-button-container. */
    public static final Target BTN_CREAR_CAMPO =
            Target.the("botón Crear campo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Crear campo']]");

    /** Galería de campos — listitem con botones Editar/Eliminar en tab Campos. */
    public static final Target GAL_CAMPOS =
            Target.the("galería de campos")
                    .locatedBy("//*[@role='listitem' and .//*[normalize-space(.)='Editar']]");

    /** Campo por nombre en el listado. */
    public static final Target CAMPO_POR_NOMBRE =
            Target.the("campo '{0}' en el listado")
                    .locatedBy(
                        "//*[@role='listitem' and .//*[contains(normalize-space(.),'{0}')]] | " +
                        "//*[@role='button' and contains(normalize-space(.),'{0}')]"
                    );

    /** Primer campo en el listado. */
    public static final Target PRIMER_CAMPO =
            Target.the("primer campo en el listado")
                    .locatedBy("(//*[@role='listitem' and .//*[normalize-space(.)='Editar']])[1]");

    /**
     * Campo NOMBRE DEL CAMPO en popup Crear campo.
     * DOM confirmado: <input aria-label="GenApp" placeholder="Ej: Nombre del solicitante">
     * control: txt_nombreaplicacion1_CreacionAplicacionesScreen_4
     */
    public static final Target INPUT_NOMBRE_CAMPO =
            Target.the("campo nombre del campo")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Ej: Nombre del solicitante']");

    /**
     * Dropdown TIPO DE CAMPO en popup Crear campo.
     * DOM confirmado: cmb_filtrarcategoria_CreacionAplicacionesScreen_4
     * El elemento clickable es un div role='button' aria-haspopup='dialog' aria-label='input_FilterStatus_Example...'
     * Primer combo con esas características tras el input de nombre.
     */
    public static final Target DDL_TIPO_CAMPO =
            Target.the("dropdown tipo de campo")
                    .locatedBy("(//input[@placeholder='Ej: Nombre del solicitante']" +
                               "/following::*[@role='button' and @aria-haspopup='dialog'" +
                               " and contains(@aria-label,'input_FilterStatus_Example')])[1]");

    /**
     * Dropdown NOMBRE DE ACTIVIDAD en popup Crear campo.
     * DOM confirmado: cmb_filtrarcategoria_CreacionAplicacionesScreen_5
     * Segundo combo role='button' aria-haspopup='dialog' con aria-label que contiene 'input_FilterStatus_Example'.
     */
    public static final Target DDL_ACTIVIDAD_CAMPO =
            Target.the("dropdown actividad del campo")
                    .locatedBy("(//input[@placeholder='Ej: Nombre del solicitante']" +
                               "/following::*[@role='button' and @aria-haspopup='dialog'" +
                               " and contains(@aria-label,'input_FilterStatus_Example')])[2]");

    /**
     * Campo MENSAJE DE AYUDA en popup Crear campo — es textarea multiline, NO input.
     * DOM confirmado: <textarea aria-label="GenApp" placeholder="Ej: Ingresa solo valores numéricos...">
     * El placeholder varía según el tipo de campo, se identifica solo por aria-label='GenApp'.
     * control: txt_textinput_CreacionAplicacionesScreen_4
     */
    public static final Target INPUT_MENSAJE_AYUDA_CAMPO =
            Target.the("campo Mensaje de ayuda del campo")
                    .locatedBy("//textarea[@aria-label='GenApp']");

    /**
     * Switch/checkbox "obligatorio" en popup Crear campo.
     * Por analogía con Crear actividad: primer role=switch.
     */
    public static final Target CHK_OBLIGATORIO =
            Target.the("switch campo obligatorio")
                    .locatedBy("(//input[@role='switch' and @aria-label='GenApp'])[1]");

    /**
     * Input para agregar ítem a lista (tipo Lista).
     * Por analogía: tercer input aria-label='GenApp' en popup.
     */
    public static final Target INPUT_ITEM_LISTA =
            Target.the("campo agregar ítem lista")
                    .locatedBy("(//input[@aria-label='GenApp'])[3]");

    /**
     * Botón "+" para agregar ítem a lista — Fluent UI button (fui-Button), NO appmagic-button-container.
     * DOM confirmado: btn_chevron_intrucciones_RadicarSolicitudScreen_2
     * <button class="fui-Button ..."><svg data-testid="AddFilled">...</svg></button>
     */
    public static final Target BTN_AGREGAR_ITEM =
            Target.the("botón agregar ítem")
                    .locatedBy("//button[contains(@class,'fui-Button') and .//*[@data-testid='AddFilled']]");

    /** Botón "Guardar campo" en el popup — native appmagic-button-container. */
    public static final Target BTN_GUARDAR_CAMPO =
            Target.the("botón Guardar campo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar campo']]");

    /** Botón "Cancelar" en popup de campo — native appmagic-button-container. */
    public static final Target BTN_CANCELAR_CAMPO =
            Target.the("botón Cancelar campo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Cancelar']]");

    // ─── Genérico: opción en dropdown ────────────────────────────────────────────

    /** Opción en cualquier dropdown Power Apps por texto. */
    public static final Target OPCION_DROPDOWN =
            Target.the("opción '{0}' en dropdown")
                    .locatedBy(
                        "//*[@role='option' and normalize-space(text())='{0}'] | " +
                        "//*[@role='menuitem' and normalize-space(text())='{0}'] | " +
                        "//*[@role='menuitemradio' and normalize-space(text())='{0}']"
                    );

    // ─── Aliases y constantes adicionales requeridas por StepDefinitions/Tasks ──

    /** Alias de STEPPER_PASOS — requerido por ProcesoStepDefinitions. */
    public static final Target TABS_PASOS_FLUJO = STEPPER_PASOS;

    /** Alias de POPUP_TITULO_CREAR_PARAMETROS — usado en CrearParametrosFlujo y StepDefinitions. */
    public static final Target POPUP_CREAR_PARAMETROS = POPUP_TITULO_CREAR_PARAMETROS;

    /** Alias de INPUT_NOMBRE_FLUJO — las tasks de RC02 usan este nombre. */
    public static final Target INPUT_NOMBRE_APLICACION = INPUT_NOMBRE_FLUJO;

    /**
     * Alias para el paso "selecciona el flujo por defecto" del background RC03/RC04.
     * Apunta al tab "Actividades del flujo" que ya es visible tras completar
     * SeleccionarFlujoAdministrar (el cual navega toda la cadena de 3 pantallas).
     * Hacer click en él es idempotente.
     */
    public static final Target PRIMER_FLUJO = TAB_ACTIVIDADES_FLUJO;

    /**
     * Alias para el paso "accede a la configuración del flujo" (RC03/RC04 background).
     * Apunta a "Ir a configurar" — el botón real en SeleccionFlujoScreen.
     * SeleccionarFlujoAdministrar ya lo presiona; esta constante existe para compatibilidad.
     */
    public static final Target BTN_CONFIGURAR_FLUJO = BTN_IR_A_CONFIGURAR;

    /**
     * Alias para "selecciona el flujo a configurar" (RC03/RC04 background).
     * Apunta a "Configurar flujo" en ConfiguracionUsuariosScreen.
     * SeleccionarFlujoAdministrar ya lo presiona; esta constante queda como fallback.
     */
    public static final Target PRIMER_FLUJO_A_CONFIGURAR = BTN_CONFIGURAR_FLUJO_REAL;

    /**
     * CATEGORÍA dropdown en SeleccionFlujoScreen.
     * Alias de DDL_SELECCION_CATEGORIA para SeleccionarFlujoAdministrar.
     */
    public static final Target PRIMERA_CATEGORIA = DDL_SELECCION_CATEGORIA;

    // ─── RC03: Popup Crear Actividad — selectores confirmados DOM ───────────────

    /**
     * Detector del popup Crear actividad.
     * Se detecta por el input de NOMBRE DE ACTIVIDAD con su placeholder único.
     * control: txt_nombreaplicacion1_CreacionAplicacionesScreen_3
     */
    public static final Target POPUP_CREAR_ACTIVIDAD =
            Target.the("popup Crear actividad")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Ej: Radicar formulario']");

    /**
     * Campo INSTRUCCIONES DE LA ACTIVIDAD — es un textarea (multiline), NO un input.
     * control: txt_textinput_CreacionAplicacionesScreen_3
     * DOM confirmado: <textarea aria-label="GenApp" placeholder="Ej:\n1. Instrucciones...">
     */
    public static final Target INPUT_INSTRUCCIONES_ACTIVIDAD =
            Target.the("campo Instrucciones de la actividad")
                    .locatedBy("//textarea[@aria-label='GenApp']");

    /**
     * Detector del popup Crear campo.
     * DOM confirmado: input único NOMBRE DEL CAMPO con placeholder exclusivo del popup.
     * control: txt_nombreaplicacion1_CreacionAplicacionesScreen_4
     */
    public static final Target POPUP_CREAR_CAMPO =
            Target.the("popup Crear campo")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Ej: Nombre del solicitante']");

    /**
     * Contador de campos — título "N   Campos" en cabecera de la sección.
     * DOM confirmado: lbl_ItemCaso_AtenderSolicitudesScreen_24, title="0   Campos"
     */
    public static final Target LBL_CONTADOR_CAMPOS =
            Target.the("contador de campos")
                    .locatedBy("//*[contains(@title,'Campos') and not(contains(@title,'por actividad'))]");

    /**
     * Primer ítem de actividad visible (tiene botones Editar/Eliminar).
     * Alias de PRIMERA_ACTIVIDAD para compatibilidad con StepDefinitions.
     */
    public static final Target ITEMS_ACTIVIDADES = PRIMERA_ACTIVIDAD;

    /**
     * Contador de actividades — div con texto "N Actividades" visible en la cabecera.
     * Confirmado en DOM: role=button, texto "4 Actividades", sin aria-label, fuera de listitem.
     */
    public static final Target LBL_CONTADOR_ACTIVIDADES =
            Target.the("contador de actividades")
                    .locatedBy(
                        "//*[@role='button' and " +
                        "contains(normalize-space(.),'Actividades') and " +
                        "not(ancestor::*[@role='listitem']) and " +
                        "not(ancestor::*[@role='list'])]"
                    );

    /**
     * Estado vacío de la sección Actividades.
     */
    public static final Target ESTADO_VACIO_ACTIVIDADES =
            Target.the("estado vacío de actividades")
                    .locatedBy(
                        "//*[normalize-space(text())='No hay ningún elemento para mostrar' or " +
                        "normalize-space(text())='No hay actividades creadas']"
                    );

    /**
     * Valor del tipo de asignación dentro de la primera tarjeta de actividad.
     * Busca cualquier nodo texto no vacío que siga al label "ASIGNACIÓN"
     * dentro del primer listitem. Power Apps anida el valor en sub-elementos.
     */
    public static final Target TARJETA_TIPO_ASIGNACION =
            Target.the("tipo de asignación en tarjeta de actividad")
                    .locatedBy(
                        "(//*[@role='listitem']" +
                        "//*[normalize-space(text())='ASIGNACIÓN']" +
                        "/following-sibling::*[normalize-space(.)!=''])[1]"
                    );

    /**
     * Valor de la duración dentro de la primera tarjeta de actividad.
     * Busca cualquier nodo texto no vacío que siga al label "DURACIÓN".
     */
    public static final Target TARJETA_DURACION =
            Target.the("duración en tarjeta de actividad")
                    .locatedBy(
                        "(//*[@role='listitem']" +
                        "//*[normalize-space(text())='DURACIÓN']" +
                        "/following-sibling::*[normalize-space(.)!=''])[1]"
                    );
}
