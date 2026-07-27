package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

public final class InformesPage {

    private InformesPage() {}

    // ─── Contenedores ─────────────────────────────────────────────────────────

    public static final Target CONTENEDOR_PRINCIPAL =
            Target.the("contenedor principal de Informes")
                    .locatedBy("//div[@data-control-name='cnt_SplitContent_Template']");

    public static final Target CONTENEDOR_FORMULARIO =
            Target.the("contenedor formulario de Informes")
                    .locatedBy("//div[@data-control-name='ctn_Form_Classic_1']");

    // ─── Título / indicador de pantalla cargada ────────────────────────────────

    public static final Target TITULO_RUTA =
            Target.the("título ruta Informes > General")
                    .locatedBy("//div[@data-control-name='TextCanvas1']//pre[normalize-space()='Informes > General']");

    // ─── Filtro: Nombre Flujo ─────────────────────────────────────────────────

    public static final Target COMBO_NOMBRE_FLUJO =
            Target.the("combo Nombre Flujo en Informes")
                    .locatedBy("//div[@data-control-name='input_ComboBox_FormClassic_1']//*[@role='button' and @aria-haspopup='dialog']");

    public static final Target VALOR_COMBO_NOMBRE_FLUJO =
            Target.the("valor seleccionado en combo Nombre Flujo")
                    .locatedBy("//div[@data-control-name='input_ComboBox_FormClassic_1']//span");

    // ─── Filtro: Fecha Inicio ─────────────────────────────────────────────────

    public static final Target INPUT_FECHA_INICIO =
            Target.the("input Fecha Inicio")
                    .locatedBy("//div[@data-control-name='input_Date_FormClassic_1']//input[@aria-label='input_Date_FormClassic']");

    public static final Target BTN_CALENDARIO_FECHA_INICIO =
            Target.the("botón calendario Fecha Inicio")
                    .locatedBy("//div[@data-control-name='input_Date_FormClassic_1']//*[@role='button' and contains(@aria-label,'Abrir el calendario')]");

    // ─── Filtro: Fecha Fin ────────────────────────────────────────────────────

    public static final Target INPUT_FECHA_FIN =
            Target.the("input Fecha Fin")
                    .locatedBy("//div[@data-control-name='input_Date_FormClassic_2']//input[@aria-label='input_Date_FormClassic']");

    public static final Target BTN_CALENDARIO_FECHA_FIN =
            Target.the("botón calendario Fecha Fin")
                    .locatedBy("//div[@data-control-name='input_Date_FormClassic_2']//*[@role='button' and contains(@aria-label,'Abrir el calendario')]");

    // ─── Tabla de resultados ──────────────────────────────────────────────────

    public static final Target CONTENEDOR_TABLA =
            Target.the("contenedor tabla de resultados")
                    .locatedBy("//div[@data-control-name='cnt_SplitTable_Classic_1']");

    public static final Target GALERIA_RESULTADOS =
            Target.the("galería de resultados del informe")
                    .locatedBy("//div[@data-control-name='GalTable_1']//*[@role='list']");

    public static final Target FILAS_RESULTADOS =
            Target.the("filas de resultados del informe")
                    .locatedBy("//div[@data-control-name='GalTable_1']//*[@role='listitem']");

    public static final Target PRIMERA_FILA =
            Target.the("primera fila del informe")
                    .locatedBy("(//div[@data-control-name='GalTable_1']//*[@role='listitem'])[1]");

    public static final Target MENSAJE_SIN_RESULTADOS =
            Target.the("mensaje sin resultados del informe")
                    .locatedBy("//div[@data-control-name='GalTable_1']//div[contains(normalize-space(),'No hay elementos')]");

    // ─── Botón Descargar Informe ──────────────────────────────────────────────

    public static final Target BTN_DESCARGAR_INFORME =
            Target.the("botón Descargar Informe")
                    .locatedBy("//div[@data-control-name='btn_Primary_Classic_2']//button");

    public static final Target BTN_DESCARGAR_INFORME_HABILITADO =
            Target.the("botón Descargar Informe habilitado")
                    .locatedBy("//div[@data-control-name='btn_Primary_Classic_2']//button[not(@disabled)]");

    // ─── Alias de compatibilidad con steps existentes ─────────────────────────

    /** Alias: indicador de pantalla cargada — usado por RC18-CP01 */
    public static final Target SCREEN_INFORMES_CARGADA = TITULO_RUTA;

    /** Alias: primer control de filtro — usado por RC18-CP02 */
    public static final Target CONTROLES_FILTRO = COMBO_NOMBRE_FLUJO;

    /** Alias: galería — usado por RC18-CP03 y RC19-CP02 */
    public static final Target RESULTADOS_INFORME = GALERIA_RESULTADOS;

    /** Alias: combo flujo — usado por RC19-CP01 */
    public static final Target DDL_FLUJO_INFORME = COMBO_NOMBRE_FLUJO;

    // ─── Opciones del combo (dropdown de opciones al abrir) ───────────────────

    public static final Target PRIMERA_OPCION_COMBO =
            Target.the("primera opción del combo")
                    .locatedBy("(//*[@role='option'])[1]");

    public static final Target RESULTADO_O_VACIO =
            Target.the("resultado o mensaje sin datos")
                    .locatedBy("//div[@data-control-name='GalTable_1']//*[@role='listitem' or contains(normalize-space(),'No hay elementos')]");
}
