package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

/**
 * UI Map del Portal GenApps (Power Apps).
 *
 * Arquitectura de la página:
 *   - Página principal: contiene el encabezado y el iframe de la aplicación.
 *   - iframe "fullscreen-app-host": contiene los tiles y botones de los módulos.
 *
 * Los Targets con {0} son paramétricos → usar .of("valor") al invocarlos.
 * Ajustar selectores según el DOM real del portal en cada ambiente.
 */
public final class PortalGenAppsPage {

    private PortalGenAppsPage() {
    }

    // ─── Página principal (contexto fuera del iframe) ──────────────────────────

    /**
     * Iframe principal que contiene la aplicación Power Apps.
     * Verificar "está adjunto a la página" = elemento presente en el DOM principal.
     */
    public static final Target IFRAME_FULLSCREEN_APP_HOST =
            Target.the("iframe fullscreen-app-host")
                    .locatedBy("iframe[name='fullscreen-app-host'], iframe#fullscreen-app-host");

    /**
     * Título del portal — texto visible en el encabezado de la página principal.
     * {0} = texto esperado del título.
     */
    public static final Target TITULO_PORTAL =
            Target.the("título '{0}' en el portal")
                    .locatedBy("//*[normalize-space(text())='{0}' or normalize-space(.)='{0}' or @title='{0}' or @aria-label='{0}']");

    // ─── Dentro del iframe fullscreen-app-host ─────────────────────────────────

    /**
     * Tile de módulo por nombre (aria-label o título visible).
     * {0} = nombre del módulo (ej: "GenApp Radicar").
     *
     * Power Apps renderiza tiles con aria-label o con texto visible.
     * Selector ajustable según inspección del DOM real.
     */
    // Power Apps canvas apps render tile containers with role='presentation'
    // and interactive elements (including Navegar button) with role='button'.
    // There are no <button> HTML elements — everything is <div role='button'>.
    // data-control-name='lbl_TituloApp_Title' es el div contenedor del label.
    // El texto visible está en el div hijo con class='appmagic-label-text'.
    public static final Target TILE_MODULO =
            Target.the("tile '{0}'")
                    .locatedBy(
                        "//div[@data-control-name='lbl_TituloApp_Title']" +
                        "//*[@class='appmagic-label-text' and normalize-space(text())='{0}']"
                    );

    // btn_Navegador contiene el <button data-control-part='button'> del tile.
    // Se ubica por el texto del label dentro del mismo cnt_AppMenu.
    public static final Target BOTON_NAVEGAR_MODULO =
            Target.the("botón Navegar del módulo '{0}'")
                    .locatedBy(
                        "//div[@data-control-name='lbl_TituloApp_Title']" +
                        "//*[@class='appmagic-label-text' and normalize-space(text())='{0}']" +
                        "/ancestor::div[@data-control-name='cnt_AppMenu']" +
                        "//button[@data-control-part='button']"
                    );
}
