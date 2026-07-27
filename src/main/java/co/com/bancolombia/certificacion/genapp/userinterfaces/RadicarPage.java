package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

public final class RadicarPage {

    private RadicarPage() {}

    // ─── Pantalla inicial: selección de categoría y flujo ────────────────────
    // Los combos de selección están en la pantalla previa al formulario.
    // Se usan role='button' con aria-label='input_FilterStatus_Example'.

    public static final Target DDL_CATEGORIA_RADICAR =
            Target.the("combo Categoría Radicar")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    public static final Target DDL_FLUJO_RADICAR =
            Target.the("combo Flujo Radicar")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[2]");

    public static final Target BTN_IR_A_RADICAR =
            Target.the("botón Ir a Radicar")
                    .locatedBy("//button[contains(normalize-space(.),'Ir a Radicar')]");

    // ─── Formulario de radicación ─────────────────────────────────────────────
    // DOM real: primer campo editable es un TEXTAREA con aria-label='GenApp'

    public static final Target PRIMER_INPUT_FORMULARIO =
            Target.the("primer campo del formulario de radicación")
                    .locatedBy("(//textarea[@aria-label='GenApp'])[1]");

    public static final Target TEXTAREA_CAMPO_EXTENDIDO =
            Target.the("campo de texto extendido (comentarios)")
                    .locatedBy("//textarea[@aria-label='GenApp' and @placeholder='Escribe tus comentarios u observaciones aquí...']");

    public static final Target INPUT_TEXTO_SIMPLE =
            Target.the("campo de texto simple")
                    .locatedBy("//input[@aria-label='GenApp' and @placeholder='Escribe aquí...']");

    // ─── Campos de tipo lista / dropdown ─────────────────────────────────────
    // DOM real: DIV role='button' aria-label='input_FilterStatus_Example'

    public static final Target DDL_CAMPO_LISTA =
            Target.the("campo de tipo lista")
                    .locatedBy("(//*[@aria-label='input_FilterStatus_Example'])[1]");

    public static final Target DDL_USUARIO =
            Target.the("dropdown Selecciona un usuario")
                    .locatedBy("//*[@aria-label='input_FilterStatus_Example' and contains(normalize-space(.),'usuario')]");

    // ─── Toggle ───────────────────────────────────────────────────────────────

    public static final Target TOGGLE_FORMULARIO =
            Target.the("toggle del formulario de radicación")
                    .locatedBy("//input[@role='switch' and @aria-label='GenApp']");

    // ─── Adjuntar archivo ─────────────────────────────────────────────────────
    // DOM real: BUTTON con texto "Adjuntar Archivo ( 0 )"

    public static final Target BTN_ADJUNTAR =
            Target.the("botón Adjuntar Archivo")
                    .locatedBy("//button[contains(normalize-space(.),'Adjuntar Archivo')]");

    public static final Target INPUT_FILE_ADJUNTO =
            Target.the("input de archivo adjunto")
                    .locatedBy("//input[@type='file']");

    public static final Target LBL_NOMBRE_ARCHIVO_ADJUNTO =
            Target.the("nombre del archivo adjunto")
                    .locatedBy("//button[contains(normalize-space(.),'Adjuntar Archivo') and not(contains(normalize-space(.),'( 0 )'))]");

    public static final Target LBL_MENSAJE_ADJUNTO_INVALIDO =
            Target.the("mensaje de validación de adjunto inválido")
                    .locatedBy("//*[contains(normalize-space(.),'no permitido') or contains(normalize-space(.),'formato') or contains(normalize-space(.),'extensión') or contains(normalize-space(.),'tamaño')]");

    // ─── Enviar / Confirmar / Cancelar ────────────────────────────────────────

    public static final Target BTN_ENVIAR_SOLICITUD =
            Target.the("botón Enviar solicitud")
                    .locatedBy("//button[contains(normalize-space(.),'Enviar solicitud')]");

    // Confirmado por diagnóstico DOM en vivo (DIAG-RC04-CONFIRMAR): el popup de
    // confirmación NO usa role="dialog" (Power Apps Canvas no lo renderiza) — es un
    // control PopUp propio identificado por data-control-name='btn_Secondary_PopUp',
    // mismo patrón ya usado en AtenderSolicitudStepDefinitions para popups de PowerApps.
    public static final Target BTN_CONFIRMAR =
            Target.the("botón Confirmar del popup de radicación")
                    .locatedBy("//div[@data-control-name='btn_Secondary_PopUp']//button[contains(normalize-space(.),'Confirmar')]");

    public static final Target BTN_CANCELAR_CONFIRMACION =
            Target.the("botón Cancelar confirmación")
                    .locatedBy("//button[contains(normalize-space(.),'Cancelar')]");

    // ─── Popup de éxito / número de caso ─────────────────────────────────────

    // Popup éxito: cualquier mensaje de confirmación post-Confirmar.
    // Se usa un selector amplio porque el texto exacto varía entre versiones de GenApp.
    public static final Target POPUP_EXITO =
            Target.the("popup de éxito — solicitud radicada")
                    .locatedBy(
                        "//*[contains(normalize-space(.),'PRG_') or " +
                        "contains(normalize-space(.),'exitosa') or " +
                        "contains(normalize-space(.),'éxito') or " +
                        "contains(normalize-space(.),'Solicitud creada') or " +
                        "contains(normalize-space(.),'radicada') or " +
                        "contains(normalize-space(.),'Número de la solicitud') or " +
                        "contains(normalize-space(.),'caso generado')]");

    public static final Target LBL_NUMERO_CASO =
            Target.the("número de caso generado (PRG_YYYY_N)")
                    .locatedBy(
                        "//*[contains(normalize-space(.),'PRG_') and " +
                        "(contains(normalize-space(.),'2026') or contains(normalize-space(.),'2025') or contains(normalize-space(.),'2027'))]");

    public static final Target BTN_ACEPTAR_EXITO =
            Target.the("botón Aceptar del popup de éxito")
                    .locatedBy("//button[contains(normalize-space(.),'Aceptar')]");

    // ─── Estado / pantalla cargada ────────────────────────────────────────────

    public static final Target SCREEN_RADICAR_CARGADA =
            Target.the("pantalla Radicar Solicitud cargada")
                    .locatedBy("//*[@aria-label='RadicarSolicitudesScreen']");

    public static final Target LBL_ESTADO_SOLICITUD =
            Target.the("estado de la solicitud")
                    .locatedBy("//*[contains(@aria-label,'estado') or contains(@aria-label,'Estado')]");
}
