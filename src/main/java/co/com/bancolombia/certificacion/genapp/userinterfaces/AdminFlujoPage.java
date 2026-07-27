package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

public final class AdminFlujoPage {

    private AdminFlujoPage() {}

    // ─── RC05 – Pantalla principal Administrar Flujo ──────────────────────────

    public static final Target DDL_CATEGORIA =
            Target.the("combo Categoría")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    // Después de seleccionar categoría, el input de la categoría se cierra y solo queda
    // el input del flujo como [1] — por eso el índice es 1, no 2.
    public static final Target DDL_FLUJO =
            Target.the("combo Flujo")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    public static final Target BTN_IR_A_CONFIGURAR =
            Target.the("botón Ir a Configurar")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Ir a configurar']]");

    // ─── RC05 – Pantalla configuración ───────────────────────────────────────

    public static final Target TAB_PARAMETROS =
            Target.the("pestaña Parámetros del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Parámetros del flujo']]");

    public static final Target TAB_ACTIVIDADES =
            Target.the("pestaña Actividades del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Actividades del flujo']]");

    public static final Target TAB_CAMPOS =
            Target.the("pestaña Campos por actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Campos por actividad']]");

    public static final Target TAB_CERTIFICACION =
            Target.the("pestaña Resultados Certificación")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Resultados Certificación']]");

    public static final Target TAB_APROBACION =
            Target.the("pestaña Aprobación del flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Aprobación del flujo']]");

    // ─── RC06 – Sección Parámetros ────────────────────────────────────────────

    // En Administrar Flujo → Parámetros el nombre se muestra en un input o en un elemento
    // con placeholder 'Ej: Flujo Bancolombia' (edición) o como texto visible (lectura).
    // Se amplía el selector para cubrir ambos modos (editable y solo-lectura).
    public static final Target LBL_NOMBRE_FLUJO =
            Target.the("nombre del flujo en parámetros")
                    .locatedBy(
                        "//input[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia'] | " +
                        "//*[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia'] | " +
                        "(//input[@aria-label='GenApp'])[1]"
                    );

    // Estado del flujo: botón o etiqueta que contiene 'Activado' o 'Desactivado'.
    // XPath corregido para aplicar @role='button' a ambas condiciones con paréntesis.
    public static final Target LBL_ESTADO_FLUJO =
            Target.the("estado del flujo")
                    .locatedBy(
                        "//*[@role='button' and " +
                        "(contains(normalize-space(.),'Desactivado') or contains(normalize-space(.),'Activado'))]"
                    );

    // ─── RC09 – Toggles en popup Crear Actividad ─────────────────────────────

    // Toggle "Plantilla de la actividad" en el popup Crear/Editar actividad.
    // Power Apps puede renderizarlo como <input role='switch'> o como <div role='switch'>.
    // Se usa selector amplio: cualquier role='switch' en el DOM, sin restricción de tag ni aria-label.
    public static final Target TOGGLE_PLANTILLA =
            Target.the("toggle Plantilla de la actividad")
                    .locatedBy("(//*[@role='switch'])[1]");

    public static final Target SECCION_CONFIGURACIONES_ADICIONALES =
            Target.the("sección Configuraciones adicionales")
                    .locatedBy("//*[@title='CONFIGURACIONES ADICIONALES' or normalize-space(.)='CONFIGURACIONES ADICIONALES']");

    public static final Target TOGGLE_ADJUNTO_OBLIGATORIO =
            Target.the("toggle Adjunto obligatorio")
                    .locatedBy("(//*[@role='switch'])[2]");

    // ─── RC11 – Activar flujo ─────────────────────────────────────────────────

    public static final Target BTN_ACTIVAR_FLUJO =
            Target.the("botón Activar flujo")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[contains(normalize-space(text()),'Activar')]]");

    // ─── RC10 – Usuarios ─────────────────────────────────────────────────────

    public static final Target SECCION_ADMIN_USUARIOS =
            Target.the("sección administración de usuarios")
                    .locatedBy("//*[contains(normalize-space(.),'Usuarios') and (@role='heading' or @role='button')]");

    // ─── RC03 – Editar parámetros ─────────────────────────────────────────────

    public static final Target BTN_EDITAR_PARAMETROS =
            Target.the("botón Editar parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']]");

    public static final Target BTN_GUARDAR_PARAMETROS =
            Target.the("botón Guardar parámetros")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar']]");

    public static final Target INPUT_NOMBRE_FLUJO_EDIT =
            Target.the("input nombre del flujo (edición)")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Ej: Flujo Bancolombia']");

    public static final Target INPUT_MENSAJE_BIENVENIDA =
            Target.the("input mensaje de bienvenida")
                    .locatedBy("//textarea[@aria-label='GenApp'] | //input[@aria-label='GenApp' and @placeholder='Mensaje que verá al ingresar al flujo...']");

    // ─── RC03 – Actividades: editar / eliminar ────────────────────────────────

    public static final Target BTN_EDITAR_ACTIVIDAD =
            Target.the("botón Editar actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']]");

    public static final Target BTN_ELIMINAR_ACTIVIDAD =
            Target.the("botón Eliminar actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Eliminar']]");

    public static final Target BTN_GUARDAR_ACTIVIDAD =
            Target.the("botón Guardar actividad")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Guardar actividad']]");

    public static final Target BTN_CONFIRMAR_ELIMINAR =
            Target.the("botón confirmar eliminación")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and (.//div[normalize-space(text())='Confirmar'] or .//div[normalize-space(text())='Aceptar'] or .//div[normalize-space(text())='Sí'])]");

    // ─── RC03 – Campos: editar / posición / eliminar ──────────────────────────

    public static final Target BTN_EDITAR_CAMPO =
            Target.the("botón Editar campo")
                    .locatedBy("(//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']])[1]");

    public static final Target BTN_ELIMINAR_CAMPO =
            Target.the("botón Eliminar campo")
                    .locatedBy("(//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Eliminar']])[1]");

    public static final Target BTN_SUBIR_POSICION =
            Target.the("botón subir posición del campo")
                    .locatedBy("(//*[@aria-label='btn_Up' or .//*[@data-testid='ChevronUpFilled'] or .//*[@data-testid='ArrowUpFilled']])[1]");

    public static final Target BTN_BAJAR_POSICION =
            Target.the("botón bajar posición del campo")
                    .locatedBy("(//*[@aria-label='btn_Down' or .//*[@data-testid='ChevronDownFilled'] or .//*[@data-testid='ArrowDownFilled']])[1]");

    public static final Target PRIMER_CAMPO_LISTADO =
            Target.the("primer campo del listado")
                    .locatedBy("(//*[@role='listitem' or @role='row'])[1]");

    // ─── RC03 – Certificación / Solicitar autorización ────────────────────────

    public static final Target TAB_CERTIFICACION_ADM =
            Target.the("pestaña Resultados Certificación (admin)")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Resultados Certificación']]");

    public static final Target BTN_SOLICITAR_AUTORIZACION =
            Target.the("botón Solicitar autorización")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and (.//div[contains(normalize-space(text()),'Solicitar autorización')] or .//div[contains(normalize-space(text()),'Solicitar activación')])]");

    public static final Target DDL_ESTADO_SOLICITUD =
            Target.the("dropdown estado de solicitud")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    public static final Target LBL_CONFIRMACION_ENVIO =
            Target.the("confirmación de envío de solicitud")
                    .locatedBy("//*[contains(normalize-space(.),'enviada') or contains(normalize-space(.),'solicitada') or contains(normalize-space(.),'éxito')]");

    // ─── RC03 – Usuarios: crear / editar / estado / eliminar ─────────────────

    public static final Target BTN_CREAR_USUARIO =
            Target.the("botón Crear usuario")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and (.//div[normalize-space(text())='Crear usuario'] or .//div[normalize-space(text())='Agregar usuario'] or .//div[normalize-space(text())='Nuevo usuario'])]");

    public static final Target PRIMER_USUARIO_LISTADO =
            Target.the("primer usuario del listado")
                    .locatedBy("(//*[@role='listitem' or @role='row'])[1]");

    public static final Target BTN_EDITAR_USUARIO =
            Target.the("botón Editar usuario")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Editar']]");

    public static final Target BTN_ELIMINAR_USUARIO =
            Target.the("botón Eliminar usuario")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='Eliminar']]");

    public static final Target TOGGLE_ESTADO_USUARIO =
            Target.the("toggle estado del usuario")
                    .locatedBy("(//*[@role='switch'])[1]");

    public static final Target BTN_GUARDAR_USUARIO =
            Target.the("botón Guardar usuario")
                    .locatedBy("//button[contains(@class,'appmagic-button-container') and (.//div[normalize-space(text())='Guardar usuario'] or .//div[normalize-space(text())='Guardar'])]");

    public static final Target INPUT_NOMBRE_USUARIO =
            Target.the("input nombre del usuario")
                    .locatedBy("//input[@aria-label='GenApp' and (@placeholder='Nombre' or @placeholder='Ej: Juan García')]");

    public static final Target INPUT_CORREO_USUARIO =
            Target.the("input correo del usuario")
                    .locatedBy("//input[@aria-label='GenApp' and (@placeholder='Correo' or @placeholder='Ej: juan@bancolombia.com.co')]");

    public static final Target DDL_AREA_USUARIO =
            Target.the("dropdown área del usuario")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    public static final Target DDL_ROL_USUARIO =
            Target.the("dropdown rol del usuario")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[2]");

    public static final Target DDL_ACTIVIDAD_USUARIO =
            Target.the("dropdown actividad del usuario")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[3]");
}
