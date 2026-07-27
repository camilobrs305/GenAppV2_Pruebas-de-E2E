package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

public final class AtenderPage {

    private AtenderPage() {}

    // ─── Pantalla principal ───────────────────────────────────────────────────

    public static final Target SCREEN_ATENDER_CARGADA =
            Target.the("pantalla Gestión de Solicitudes cargada")
                    .locatedBy("//div[@data-control-name='con_ContentWrapper_GestionSolicitudesScreen']");

    public static final Target TITULO_PANTALLA =
            Target.the("título pantalla Seleccione una solicitud")
                    .locatedBy("//div[@data-control-name='lbl_Title_GestionSolicitudesScreen']//div[contains(normalize-space(),'Seleccione una solicitud')]");

    // ─── Pestañas de navegación ───────────────────────────────────────────────

    public static final Target TAB_SOLICITUDES_SIN_ASIGNAR =
            Target.the("pestaña Solicitudes sin asignar")
                    .locatedBy("//button[.//div[normalize-space()='Solicitudes sin asignar']]");

    public static final Target TAB_ASIGNADAS_A_MI_USUARIO =
            Target.the("pestaña Solicitudes asignadas a mi usuario")
                    .locatedBy("//button[.//div[normalize-space()='Solicitudes asignadas a mi usuario']]");

    public static final Target TAB_TODAS_SOLICITUDES =
            Target.the("pestaña Todas las solicitudes")
                    .locatedBy("//button[.//div[normalize-space()='Todas las solicitudes']]");

    // ─── Filtros ──────────────────────────────────────────────────────────────

    public static final Target CAMPO_NUMERO_CASO =
            Target.the("campo búsqueda número de caso")
                    .locatedBy("//input[@appmagic-control='txt_busqueda_GestionSolicitudesScreentextbox']");

    public static final Target COMBO_FLUJO =
            Target.the("combo filtro flujo")
                    .locatedBy("//div[@data-control-name='cmb_FilterService_GestionSolicitudesScreen']//*[@role='button' and @aria-haspopup='dialog']");

    public static final Target COMBO_ESTADO =
            Target.the("combo filtro estado")
                    .locatedBy("//div[@data-control-name='cmb_FilterActivity_GestionSolicitudesScreen']//*[@role='button' and @aria-haspopup='dialog']");

    public static final Target COMBO_USUARIO =
            Target.the("combo filtro usuario")
                    .locatedBy("//div[@data-control-name='cmb_FilterUserr_GestionSolicitudesScreen']//*[@role='button' and @aria-haspopup='dialog']");

    public static final Target OPCION_COMBO =
            Target.the("opción '{0}' en combo")
                    .locatedBy("//li[@role='option' and normalize-space(.)='{0}']");

    public static final Target BTN_REFRESCAR =
            Target.the("botón Refrescar buzón")
                    .locatedBy("//div[@data-control-name='btn_RefreshMailbox_GestionSolicitudesScreen']//button");

    // ─── Galería de solicitudes ───────────────────────────────────────────────

    public static final Target GALERIA_SOLICITUDES =
            Target.the("galería de solicitudes")
                    .locatedBy("//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='list']");

    public static final Target FILAS_SOLICITUDES =
            Target.the("filas de solicitudes")
                    .locatedBy("//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem']");

    public static final Target PRIMERA_FILA_SOLICITUD =
            Target.the("primera solicitud en la galería")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]");

    public static final Target NUMERO_CASO_PRIMERA_FILA =
            Target.the("número de caso de la primera solicitud")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]//div[@data-control-name='lbl_ItemCaso_GestionSolicitudesScreen']//*[@title]");

    public static final Target ESTADO_PRIMERA_FILA =
            Target.the("estado de la primera solicitud")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]//div[@data-control-name='lbl_ItemEstado_GestionSolicitudesScreen']//*[@title]");

    public static final Target ACTIVIDAD_PRIMERA_FILA =
            Target.the("actividad de la primera solicitud")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]//div[@data-control-name='lbl_ItemActividad_GestionSolicitudesScreen']//*[@title]");

    // ─── Acciones sobre primera solicitud ────────────────────────────────────

    public static final Target BTN_ABRIR_PRIMERA_SOLICITUD =
            Target.the("botón abrir primera solicitud")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]//div[@data-control-name='btn_principal_solicitudes_GestionSolicitudesScreen']//button");

    public static final Target BTN_TOMAR_SOLICITUD =
            Target.the("botón Asignarme esta solicitud")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]//button[@title='Asignarme  esta solicitud']");

    // ─── Popup Datos de la solicitud ─────────────────────────────────────────

    public static final Target POPUP_DATOS_SOLICITUD =
            Target.the("popup Panel - Datos de la solicitud")
                    .locatedBy("//div[@data-control-name='lbl_Title_PopUp']/ancestor::div[contains(@class,'appmagic-autolayout')][1]");

    public static final Target TITULO_POPUP =
            Target.the("título del popup")
                    .locatedBy("//div[@data-control-name='lbl_Title_PopUp']//div[normalize-space()='Panel - Datos de la solicitud']");

    public static final Target DESCRIPCION_POPUP =
            Target.the("descripción del popup")
                    .locatedBy("//div[@data-control-name='lbl_Description_PopUp']//div[@data-control-part='text']");

    public static final Target BTN_CERRAR_POPUP =
            Target.the("botón Cerrar del popup")
                    .locatedBy("//div[@data-control-name='btn_Tertiary_PopUp']//button[not(@disabled)]");

    public static final Target BTN_ASIGNAR_SOLICITUD =
            Target.the("botón Asignar solicitud del popup")
                    .locatedBy("//div[@data-control-name='btn_Secondary_PopUp']//button[not(@disabled)]");

    public static final Target BTN_ASIGNAR_SOLICITUD_DESHABILITADO =
            Target.the("botón Asignar solicitud deshabilitado")
                    .locatedBy("//div[@data-control-name='btn_Secondary_PopUp']//button[@disabled]");

    public static final Target BTN_ACEPTAR_CONFIRMACION =
            Target.the("botón Aceptar del popup de confirmación")
                    .locatedBy("//button[.//div[normalize-space(text())='Aceptar']]");

    public static final Target MSG_SOLICITUD_PROCESADA =
            Target.the("mensaje Solicitud procesada correctamente")
                    .locatedBy("//div[contains(normalize-space(.),'Solicitud procesada correctamente')]");

    // ─── Mensajes de estado ───────────────────────────────────────────────────

    public static final Target MENSAJE_SIN_REGISTROS =
            Target.the("mensaje Sin registros")
                    .locatedBy("//div[@data-control-name='lbl_Title_AtenderSolicitudesScreen_4']//div[normalize-space()='No se encontraron registros.']");

    // ─── Paginación ───────────────────────────────────────────────────────────

    public static final Target TEXTO_PAGINACION =
            Target.the("texto de paginación")
                    .locatedBy("//div[@data-control-name='lbl_Pag_PaginationGalStructures_GestionSolicitudesScreen']//div[contains(normalize-space(),'Página')]");

    public static final Target BTN_PAGINA_SIGUIENTE =
            Target.the("botón página siguiente")
                    .locatedBy("//div[@data-control-name='ico_NextPag_PaginationGalStructures_GestionSolicitudesScreen']//*[@role='button']");

    // ─── Pantalla detalle / atención (AtenderSolicitudesScreen) ─────────────

    public static final Target SCREEN_DETALLE_CARGADA =
            Target.the("pantalla detalle atención cargada")
                    .locatedBy("//div[@data-control-name='con_MainContent_AtenderSolicitudesScreen_1']");

    public static final Target LBL_NUMERO_CASO_DETALLE =
            Target.the("número de caso en el detalle")
                    .locatedBy("//div[@data-control-name='lbl_ItemCaso_AtenderSolicitudesScreen_10']//*[@title]");

    public static final Target LBL_USUARIO_SOLICITANTE_DETALLE =
            Target.the("usuario solicitante en el detalle")
                    .locatedBy("//div[@data-control-name='lbl_ItemCaso_AtenderSolicitudesScreen_11']//*[@title]");

    public static final Target LBL_FECHA_SOLICITUD_DETALLE =
            Target.the("fecha de solicitud en el detalle")
                    .locatedBy("//div[@data-control-name='lbl_ItemCaso_AtenderSolicitudesScreen_12']//*[@title]");

    public static final Target LBL_ESTADO_DETALLE =
            Target.the("estado de la solicitud en el detalle")
                    .locatedBy("//div[@data-control-name='Label1_1']//div[@data-control-part='text']");

    public static final Target BTN_VER_HISTORIAL =
            Target.the("botón Ver historial solicitud")
                    .locatedBy("//div[@data-control-name='btn_Tertiary_PopUp_1']//button");

    public static final Target BTN_VER_ARCHIVOS_ADJUNTOS_DETALLE =
            Target.the("botón Ver archivos adjuntos")
                    .locatedBy("//div[@data-control-name='ButtonCanvas1']//button");

    // ─── Sección Detalle Solicitud (accordion) ───────────────────────────────

    public static final Target ACCORDION_DETALLE_SOLICITUD =
            Target.the("botón desplegar Detalle Solicitud")
                    .locatedBy("//div[@data-control-name='btn_desplegar_pestaña_DetalleSolicitud_AtenderSolicitudesScreen_1']//button");

    public static final Target GALERIA_DETALLE_SOLICITUD =
            Target.the("galería detalle solicitud")
                    .locatedBy("//div[@data-control-name='gal_detallesolicitud_popup_AtenderSolicitudesScreen_1']//*[@role='list']");

    // ─── Sección Atender Solicitud (accordion) ───────────────────────────────

    public static final Target ACCORDION_ATENDER_SOLICITUD =
            Target.the("botón desplegar Atender Solicitud")
                    .locatedBy("//div[@data-control-name='btn_desplegar_pestaña_AtenderSolicitud_AtenderSolicitudesScreen_1']//button");

    public static final Target GALERIA_FORMULARIO_ATENCION =
            Target.the("galería formulario de atención")
                    .locatedBy("//div[@data-control-name='gal_Records_AtenderSolicitudesScreen_1']//*[@role='list']");

    // ─── Formulario de atención ───────────────────────────────────────────────

    public static final Target DDL_ESTADO_ATENCION =
            Target.the("dropdown ESTADO del formulario de atención")
                    .locatedBy("(//div[@data-control-name='cmb_FilterUserr_GestionSolicitudesScreen_14']//div[@role='button' and @aria-label='input_FilterStatus_Example'])[1]");

    public static final Target DDL_CAMPO3_ATENCION =
            Target.the("dropdown CAMPO 3 del formulario de atención")
                    .locatedBy("(//div[@data-control-name='cmb_FilterUserr_GestionSolicitudesScreen_14']//div[@role='button' and @aria-label='input_FilterStatus_Example'])[2]");

    public static final Target OPCION_ESTADO =
            Target.the("opción de estado '{0}'")
                    .locatedBy("//li[@role='option' and normalize-space(.)='{0}']");

    public static final Target TXT_OBSERVACION_ATENCION =
            Target.the("textarea observación del formulario de atención")
                    .locatedBy("//div[@data-control-name='txt_genericoText_AtenderSolicitudesScreen_1']//textarea");

    public static final Target BTN_ADJUNTAR_ARCHIVO =
            Target.the("botón Adjuntar Archivo")
                    .locatedBy("//div[@data-control-name='ButtonCanvas2_1']//button");

    public static final Target BTN_ATENDER_SOLICITUD =
            Target.the("botón Atender solicitud")
                    .locatedBy("//div[@data-control-name='btn_Delegar_AtenderSolicitudesScreen_2']//button[not(@disabled)]");

    public static final Target BTN_VOLVER_ATENCION =
            Target.the("botón Volver en atención")
                    .locatedBy("//div[@data-control-name='btn_Tertiary_PopUp_3']//button");

    // ─── Archivos adjuntos ────────────────────────────────────────────────────

    public static final Target BTN_VER_ADJUNTOS =
            Target.the("botón Ver archivos adjuntos")
                    .locatedBy("//div[@data-control-name='ButtonCanvas1']//button[.//span[contains(normalize-space(),'Ver archivos adjuntos')]]");

    public static final Target GAL_ADJUNTOS =
            Target.the("galería de archivos adjuntos")
                    .locatedBy("//*[@aria-label='gal_Adjuntos' or contains(normalize-space(.),'adjunto') and @role='list']");

    // ─── Columnas / legacy RC13 ───────────────────────────────────────────────

    public static final Target COLUMNAS_BANDEJA =
            Target.the("columnas de la bandeja")
                    .locatedBy("//*[@role='columnheader' or contains(@aria-label,'col_')]");

    public static final Target CASOS_BANDEJA =
            Target.the("casos en la bandeja")
                    .locatedBy("//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem']");

    public static final Target PRIMER_CASO_BANDEJA =
            Target.the("primer caso en la bandeja")
                    .locatedBy("(//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem'])[1]");

    public static final Target PESTANAS_NAVEGACION_BANDEJA =
            Target.the("pestañas de navegación de la bandeja")
                    .locatedBy("//button[.//div[contains(normalize-space(),'Solicitudes')]]");
}
