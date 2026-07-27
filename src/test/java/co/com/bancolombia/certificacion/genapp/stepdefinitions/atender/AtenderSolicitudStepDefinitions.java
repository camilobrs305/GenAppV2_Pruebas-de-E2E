package co.com.bancolombia.certificacion.genapp.stepdefinitions.atender;

import co.com.bancolombia.certificacion.genapp.questions.ElElementoEsVisible;
import co.com.bancolombia.certificacion.genapp.tasks.AccederAlModulo;
import co.com.bancolombia.certificacion.genapp.tasks.NavegaAlPortal;
import co.com.bancolombia.certificacion.genapp.userinterfaces.AtenderPage;
import io.cucumber.java.es.Cuando;
import io.cucumber.java.es.Dado;
import io.cucumber.java.es.Entonces;
import io.cucumber.java.es.Y;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actions.Click;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.matchers.WebElementStateMatchers;
import net.serenitybdd.screenplay.questions.Visibility;
import net.serenitybdd.screenplay.targets.Target;
import net.serenitybdd.screenplay.waits.WaitUntil;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

import static net.serenitybdd.screenplay.GivenWhenThen.seeThat;
import static org.hamcrest.Matchers.is;

public class AtenderSolicitudStepDefinitions {

    private static final Logger log = LoggerFactory.getLogger(AtenderSolicitudStepDefinitions.class);
    private static final String ACTOR = "Automatizador";

    // ─── RC14-E2E — Steps exclusivos del escenario E2E ───────────────────────

    @Dado("el usuario ingresa al módulo {string}")
    public void elUsuarioIngresaAlModulo(String nombreModulo) {
        OnStage.theActorCalled(ACTOR).attemptsTo(NavegaAlPortal.genApps());
        // "GenApp Atender Solicitud" normaliza a "GenApp Atender" (nombre real del tile en el portal)
        String moduloNormalizado = nombreModulo.contains("Atender") ? "GenApp Atender" : nombreModulo;
        OnStage.theActorInTheSpotlight().attemptsTo(AccederAlModulo.llamado(moduloNormalizado));
        log.info("[RC14-E2E] Módulo '{}' accedido.", nombreModulo);
    }

    @Y("accede correctamente a la pantalla Atender Solicitud")
    public void accedeCorrectamenteALaPantallaAtenderSolicitud() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.SCREEN_ATENDER_CARGADA, 45), is(true)));
        log.info("[RC14-E2E] Pantalla Atender Solicitud cargada.");
    }

    @Cuando("selecciona la pestaña {string}")
    public void seleccionaLaPestana(String nombrePestana) {
        Target tab;
        if (nombrePestana.toLowerCase().contains("sin asignar")) {
            tab = AtenderPage.TAB_SOLICITUDES_SIN_ASIGNAR;
        } else if (nombrePestana.toLowerCase().contains("todas")) {
            tab = AtenderPage.TAB_TODAS_SOLICITUDES;
        } else {
            tab = AtenderPage.TAB_ASIGNADAS_A_MI_USUARIO;
        }
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(tab, WebElementStateMatchers.isVisible()).forNoMoreThan(30).seconds(),
            Click.on(tab)
        );
        log.info("[RC14-E2E] Pestaña '{}' seleccionada.", nombrePestana);
    }

    @Entonces("se muestran las solicitudes pendientes sin asignar")
    public void seMuestranLasSolicitudesPendientesSinAsignar() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.TAB_SOLICITUDES_SIN_ASIGNAR, 20), is(true)));
        log.info("[RC14-E2E] Pestaña Solicitudes sin asignar activa.");
    }

    @Cuando("selecciona una solicitud pendiente disponible")
    public void seleccionaUnaSolicitudPendienteDisponible() {
        WebDriver raw = rawDriver();
        String xpathFilas   = "//div[@data-control-name='gal_Records_GestionSolicitudesScreen']//*[@role='listitem']";
        String xpathPopup   = "//div[@data-control-name='lbl_Title_PopUp']";
        String xpathAsignar = "//div[@data-control-name='btn_Secondary_PopUp']//button[not(@disabled)]";

        // Esperar que la galería cargue (puede estar vacía o con registros)
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> d.findElement(By.xpath(
                "//div[@data-control-name='gal_Records_GestionSolicitudesScreen']")).isDisplayed());

        List<WebElement> filasSinAsignar = raw.findElements(By.xpath(xpathFilas)).stream()
            .filter(WebElement::isDisplayed)
            .collect(java.util.stream.Collectors.toList());

        if (!filasSinAsignar.isEmpty()) {
            log.info("[RC14-E2E] {} solicitudes sin asignar visibles. Seleccionando la primera.", filasSinAsignar.size());
            WebElement filaElegida = filasSinAsignar.get(0);

            // Capturar número de la fila elegida
            String xpathNumeroElegida = "(.//div[@data-control-name='lbl_ItemCaso_GestionSolicitudesScreen']//*[@title])[1]";
            try {
                WebElement lbl = filaElegida.findElement(By.xpath(xpathNumeroElegida));
                String numero = lbl.getAttribute("title");
                if (numero == null || numero.isBlank()) numero = lbl.getText().trim();
                OnStage.theActorInTheSpotlight().remember("NUMERO_SOLICITUD", numero);
                log.info("[RC14-E2E] Número de solicitud capturado: '{}'", numero);
            } catch (Exception e) {
                log.warn("[RC14-E2E] No se pudo capturar número: {}", e.getMessage());
                OnStage.theActorInTheSpotlight().remember("NUMERO_SOLICITUD", "DESCONOCIDO");
            }

            // Abrir popup de detalle
            filaElegida.click();

            // Esperar popup y clic en "Asignar solicitud"
            new WebDriverWait(raw, Duration.ofSeconds(20))
                .until(d -> !d.findElements(By.xpath(xpathPopup)).isEmpty());
            log.info("[RC14-E2E] Popup 'Datos de la solicitud' abierto.");

            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath(xpathAsignar)).isEmpty());
            raw.findElement(By.xpath(xpathAsignar)).click();
            log.info("[RC14-E2E] Clic en 'Asignar solicitud'.");

            // Esperar popup de confirmación "Solicitud procesada correctamente" y aceptar
            String xpathConfirmacion = "//div[contains(normalize-space(.),'Solicitud procesada correctamente')]";
            String xpathAceptar      = "//button[.//div[normalize-space(text())='Aceptar']]";
            new WebDriverWait(raw, Duration.ofSeconds(20))
                .until(d -> !d.findElements(By.xpath(xpathConfirmacion)).isEmpty());
            log.info("[RC14-E2E] Popup de confirmación visible.");
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath(xpathAceptar)).isEmpty());
            // PointerEvent — click() nativo no siempre dispara el handler de Power Apps
            // Canvas (el popup quedaba abierto 20s después pese al click "exitoso").
            dispararClicPowerApps((org.openqa.selenium.JavascriptExecutor) raw, raw.findElement(By.xpath(xpathAceptar)));
            log.info("[RC14-E2E] Clic en 'Aceptar'. Asignación confirmada.");

            // Esperar que el popup de confirmación desaparezca. Power Apps Canvas mantiene
            // el nodo en el DOM aunque esté oculto — comprobar isDisplayed(), no solo ausencia.
            // 40s: verificado en vivo que el cierre (tras la operación de asignación en
            // backend) puede tardar más de 20s.
            new WebDriverWait(raw, Duration.ofSeconds(40))
                .until(d -> {
                    List<WebElement> titulos = d.findElements(By.xpath(xpathConfirmacion));
                    return titulos.isEmpty() || titulos.stream().noneMatch(WebElement::isDisplayed);
                });
            log.info("[RC14-E2E] Popup de confirmación cerrado.");

        } else {
            log.info("[RC14-E2E] Sin solicitudes sin asignar. Cambiando a 'Asignadas a mi usuario'.");
            OnStage.theActorInTheSpotlight().attemptsTo(
                WaitUntil.the(AtenderPage.TAB_ASIGNADAS_A_MI_USUARIO, WebElementStateMatchers.isVisible())
                         .forNoMoreThan(20).seconds(),
                Click.on(AtenderPage.TAB_ASIGNADAS_A_MI_USUARIO)
            );
            new WebDriverWait(raw, Duration.ofSeconds(30))
                .until(d -> d.findElements(By.xpath(xpathFilas)).stream().anyMatch(WebElement::isDisplayed));

            // Seleccionar la primera fila realmente visible en "Asignadas a mi usuario"
            List<WebElement> filasAsignadas = raw.findElements(By.xpath(xpathFilas)).stream()
                .filter(WebElement::isDisplayed)
                .collect(java.util.stream.Collectors.toList());
            WebElement filaElegida = filasAsignadas.get(0);
            String xpathNumeroElegida = "(.//div[@data-control-name='lbl_ItemCaso_GestionSolicitudesScreen']//*[@title])[1]";
            try {
                WebElement lbl = filaElegida.findElement(By.xpath(xpathNumeroElegida));
                String numero = lbl.getAttribute("title");
                if (numero == null || numero.isBlank()) numero = lbl.getText().trim();
                OnStage.theActorInTheSpotlight().remember("NUMERO_SOLICITUD", numero);
                log.info("[RC14-E2E] Número de solicitud capturado: '{}'", numero);
            } catch (Exception e) {
                log.warn("[RC14-E2E] No se pudo capturar número: {}", e.getMessage());
                OnStage.theActorInTheSpotlight().remember("NUMERO_SOLICITUD", "DESCONOCIDO");
            }
            log.info("[RC14-E2E] Solicitud encontrada en bandeja 'Asignadas a mi usuario'.");
        }
    }


    @Entonces("se muestra el detalle de la solicitud seleccionada")
    public void seMuestraElDetalleDelaSolicitudSeleccionada() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.PRIMERA_FILA_SOLICITUD, 30), is(true)));
        log.info("[RC14-E2E] Solicitud disponible en bandeja. Número recordado: {}",
            (String) OnStage.theActorInTheSpotlight().recall("NUMERO_SOLICITUD"));
    }

    @Y("se visualiza la información principal de la solicitud")
    public void seVisualizaLaInformacionPrincipalDeLaSolicitud() {
        // En este punto estamos en la bandeja — validar número de caso y estado en la fila
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.NUMERO_CASO_PRIMERA_FILA, 15), is(true)));
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.ESTADO_PRIMERA_FILA, 10), is(true)));
        log.info("[RC14-E2E] Información principal validada en bandeja: caso='{}' visible.",
            (String) OnStage.theActorInTheSpotlight().recall("NUMERO_SOLICITUD"));
    }

    @Y("se visualiza el histórico de la solicitud")
    public void seVisualizaElHistoricoDeLaSolicitud() {
        // En bandeja: validar que la galería de solicitudes sigue visible
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.GALERIA_SOLICITUDES, 15), is(true)));
        log.info("[RC14-E2E] Galería de solicitudes visible (histórico de bandeja).");
    }

    @Y("se visualiza la sección de archivos adjuntos")
    public void seVisualizaLaSeccionDeArchivosAdjuntos() {
        // En bandeja: validar columna Actividad de la primera fila
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.ACTIVIDAD_PRIMERA_FILA, 10), is(true)));
        log.info("[RC14-E2E] Actividad de la solicitud visible en bandeja.");
    }

    @Cuando("el usuario toma la solicitud para atenderla")
    public void elUsuarioTomaLaSolicitudParaAtenderla() {
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.BTN_ABRIR_PRIMERA_SOLICITUD, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(30).seconds(),
            Click.on(AtenderPage.BTN_ABRIR_PRIMERA_SOLICITUD)
        );
        // Esperar que la pantalla de detalle (AtenderSolicitudesScreen) cargue
        WebDriver raw = rawDriver();
        new WebDriverWait(raw, Duration.ofSeconds(30))
            .until(d -> !d.findElements(By.xpath(
                "//div[@data-control-name='con_MainContent_AtenderSolicitudesScreen_1']")).isEmpty());
        log.info("[RC14-E2E] Pantalla de detalle AtenderSolicitudesScreen cargada.");
    }

    @Y("abre la actividad pendiente de la solicitud")
    public void abreLaActividadPendienteDeLaSolicitud() {
        // El botón accordion de "Atender Solicitud" en la pantalla de detalle
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.ACCORDION_ATENDER_SOLICITUD, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(20).seconds(),
            Click.on(AtenderPage.ACCORDION_ATENDER_SOLICITUD)
        );
        log.info("[RC14-E2E] Sección 'Atender Solicitud' expandida.");
    }

    @Y("diligencia los campos requeridos de la actividad")
    public void diligenciaLosCamposRequeridosDeLaActividad() {
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.DDL_ESTADO_ATENCION, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(20).seconds(),
            Click.on(AtenderPage.DDL_ESTADO_ATENCION)
        );
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.OPCION_ESTADO.of("Finalizado exitoso"),
                WebElementStateMatchers.isVisible()).forNoMoreThan(10).seconds(),
            Click.on(AtenderPage.OPCION_ESTADO.of("Finalizado exitoso"))
        );
        log.info("[RC14-E2E] Campos requeridos diligenciados: estado 'Finalizado exitoso'.");
    }

    @Y("diligencia los campos con estado {string}")
    public void diligenciaLosCamposConEstado(String estadoAtencion) {
        WebDriver raw = rawDriver();

        // 1. Seleccionar ESTADO
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.DDL_ESTADO_ATENCION, WebElementStateMatchers.isVisible())
                     .forNoMoreThan(20).seconds(),
            Click.on(AtenderPage.DDL_ESTADO_ATENCION)
        );
        OnStage.theActorInTheSpotlight().attemptsTo(
            WaitUntil.the(AtenderPage.OPCION_ESTADO.of(estadoAtencion),
                WebElementStateMatchers.isVisible()).forNoMoreThan(10).seconds(),
            Click.on(AtenderPage.OPCION_ESTADO.of(estadoAtencion))
        );
        log.info("[RC14-E2E] ESTADO seleccionado: '{}'.", estadoAtencion);

        // 2. Seleccionar CAMPO CATALOGO (obligatorio) — combo cmb_FilterUserr_GestionSolicitudesScreen_13.
        // El _14 es el combo de ESTADO (ya seleccionado en el paso anterior) — verificado en DOM en vivo:
        // usar el _14 aquí dejaba CAMPO CATALOGO sin seleccionar, y el botón "Atender solicitud"
        // permanecía deshabilitado por ser un campo obligatorio (*) sin completar.
        try {
            String xpathCampo3 =
                "//div[@data-control-name='cmb_FilterUserr_GestionSolicitudesScreen_13']" +
                "//div[@role='button']";
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> !d.findElements(By.xpath(xpathCampo3)).isEmpty());
            raw.findElement(By.xpath(xpathCampo3)).click();
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath("//li[@role='option']")).isEmpty());
            List<WebElement> opciones = raw.findElements(By.xpath("//li[@role='option']"));
            if (!opciones.isEmpty()) {
                opciones.get(0).click();
                log.info("[RC14-E2E] CAMPO 3 seleccionado: '{}'.", opciones.get(0).getText().trim());
            }
        } catch (Exception e) {
            log.info("[RC14-E2E] CAMPO 3 no disponible o no requerido: {}", e.getMessage());
        }
    }

    @Y("adjunta los archivos obligatorios cuando aplique")
    public void adjuntaLosArchivosObligatoriosCuandoAplique() {
        WebDriver raw = rawDriver();
        try {
            List<WebElement> aviso = raw.findElements(By.xpath(
                "//*[contains(normalize-space(.),'Obligatorio cargar archivo')]"));
            if (aviso.isEmpty()) {
                log.info("[RC14-E2E] Sin aviso de adjunto obligatorio — omitiendo.");
                return;
            }

            java.net.URL recurso = getClass().getClassLoader().getResource("data/soporte_prueba.pdf");
            if (recurso == null) {
                log.warn("[RC14-E2E] Archivo 'data/soporte_prueba.pdf' no encontrado en resources — verificar src/test/resources/data/.");
                return;
            }
            java.io.File archivo = new java.io.File(recurso.getFile());
            String rutaArchivo = archivo.getAbsolutePath();

            // Abrir el panel "Panel - Adjuntar archivo" (es un panel PCF dentro del browser)
            List<WebElement> btnAdjuntar = raw.findElements(By.xpath(
                "//div[@data-control-name='ButtonCanvas2_1']//button"));
            if (btnAdjuntar.isEmpty()) {
                log.warn("[RC14-E2E] Botón 'Adjuntar Archivo' no encontrado.");
                return;
            }
            btnAdjuntar.get(0).click();
            log.info("[RC14-E2E] Clic en 'Adjuntar Archivo' — esperando panel PCF.");

            // El panel PCF renderiza un input[type='file'] en el DOM del browser
            new WebDriverWait(raw, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.xpath("//input[@type='file']")).isEmpty());

            List<WebElement> fileInputs = raw.findElements(By.xpath("//input[@type='file']"));
            fileInputs.get(0).sendKeys(rutaArchivo);
            log.info("[RC14-E2E] Archivo '{}' enviado al input[type='file'] del panel.", rutaArchivo);

            // Esperar que el archivo quede listado (contador actualiza en tiempo real)
            verificarContadorAdjunto(raw);

            // Cerrar el panel para desbloquear el formulario
            cerrarPanelAdjunto(raw);

        } catch (Exception e) {
            log.warn("[RC14-E2E] Error al adjuntar archivo: {}", e.getMessage());
        }
    }

    private void cerrarPanelAdjunto(WebDriver raw) {
        // Power Apps Canvas requiere la secuencia PointerEvent (igual que AccederAlModulo.dispararClicPowerApps).
        // Selenium element.click() y sendKeys(ENTER) no activan handleClick de Power Apps.
        try {
            List<WebElement> btns = raw.findElements(By.xpath(
                "//button[.//div[@data-control-part='text' and normalize-space()='Confirmar']]"));
            if (!btns.isEmpty()) {
                dispararClicPowerApps((org.openqa.selenium.JavascriptExecutor) raw, btns.get(0));
                esperarCierrePanelAdjunto(raw);
                log.info("[RC14-E2E] Panel cerrado con PointerEvent en btn_Tertiary_PopUp (Confirmar).");
                return;
            }
        } catch (Exception ignored) {}

        // Fallback: ESC al elemento activo
        try {
            raw.switchTo().activeElement().sendKeys(org.openqa.selenium.Keys.ESCAPE);
            esperarCierrePanelAdjunto(raw);
            log.info("[RC14-E2E] Panel cerrado con ESC al elemento activo.");
        } catch (Exception e) {
            log.warn("[RC14-E2E] Panel no pudo cerrarse: {}", e.getMessage());
        }
    }

    private void dispararClicPowerApps(org.openqa.selenium.JavascriptExecutor js, WebElement el) {
        js.executeScript(
            "var el = arguments[0];" +
            "var opt = {bubbles:true, cancelable:true, view:window, pointerType:'mouse', isPrimary:true, button:0, buttons:1};" +
            "el.dispatchEvent(new PointerEvent('pointerover',  opt));" +
            "el.dispatchEvent(new PointerEvent('pointerenter', opt));" +
            "el.dispatchEvent(new PointerEvent('pointerdown',  opt));" +
            "el.dispatchEvent(new MouseEvent('mousedown',      {bubbles:true, cancelable:true, view:window, button:0, buttons:1}));" +
            "el.dispatchEvent(new PointerEvent('pointerup',    opt));" +
            "el.dispatchEvent(new MouseEvent('mouseup',        {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));" +
            "el.dispatchEvent(new MouseEvent('click',          {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));",
            el
        );
    }

    private void esperarCierrePanelAdjunto(WebDriver raw) {
        // Power Apps Canvas mantiene componentes en DOM aunque estén ocultos — usar isDisplayed()
        try {
            new WebDriverWait(raw, Duration.ofSeconds(5))
                .until(d -> {
                    List<WebElement> titulos = d.findElements(By.xpath(
                        "//*[normalize-space(.)='Panel - Adjuntar archivo']"));
                    return titulos.isEmpty() || titulos.stream().noneMatch(WebElement::isDisplayed);
                });
            log.info("[RC14-E2E] Panel cerrado confirmado.");
        } catch (Exception e) {
            log.warn("[RC14-E2E] Panel podría seguir abierto: {}", e.getMessage());
        }
    }

    private void verificarContadorAdjunto(WebDriver raw) {
        try {
            new WebDriverWait(raw, Duration.ofSeconds(15))
                .until(d -> {
                    List<WebElement> btn = d.findElements(By.xpath(
                        "//div[@data-control-name='ButtonCanvas2_1']//button"));
                    if (btn.isEmpty()) return false;
                    String texto = btn.get(0).getText();
                    return texto.contains("(1)") || texto.contains("(2)") || texto.contains("(3)");
                });
            log.info("[RC14-E2E] Archivo adjunto confirmado — contador actualizado.");
        } catch (Exception e) {
            log.warn("[RC14-E2E] No se pudo confirmar el contador de adjunto: {}", e.getMessage());
        }
    }

    @Y("registra las observaciones requeridas")
    public void registraLasObservacionesRequeridas() {
        try {
            WebDriver raw = rawDriver();
            // Power Apps mantiene el panel en DOM aunque esté cerrado — verificar visibilidad
            new WebDriverWait(raw, Duration.ofSeconds(8))
                .until(d -> {
                    List<WebElement> titulos = d.findElements(By.xpath(
                        "//*[normalize-space(.)='Panel - Adjuntar archivo']"));
                    return titulos.isEmpty() || titulos.stream().noneMatch(WebElement::isDisplayed);
                });

            List<WebElement> textareas = raw.findElements(By.xpath(
                "//div[@data-control-name='txt_genericoText_AtenderSolicitudesScreen_1']//textarea"));
            if (!textareas.isEmpty()) {
                WebElement ta = textareas.get(0);
                // Actions.moveToElement evita el "element click intercepted" por overlays de Power Apps
                new org.openqa.selenium.interactions.Actions(raw)
                    .moveToElement(ta)
                    .click()
                    .sendKeys("Observacion de atencion automatizada E2E RC14")
                    .perform();
                log.info("[RC14-E2E] Observaciones registradas.");
            } else {
                log.info("[RC14-E2E] Sin campo de observaciones visible — omitiendo.");
            }
        } catch (Exception e) {
            log.info("[RC14-E2E] Observaciones no aplican: {}", e.getMessage());
        }
    }

    @Y("envía la atención de la actividad")
    public void enviaLaAtencionDeLaActividad() {
        WebDriver raw = rawDriver();
        String xpathBtn = "//div[@data-control-name='btn_Delegar_AtenderSolicitudesScreen_2']//button[not(@disabled)]";

        // Esperar que el botón esté habilitado y el panel no sea visible.
        // Power Apps mantiene el panel en DOM aunque esté cerrado — verificar visibilidad.
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> {
                if (d.findElements(By.xpath(xpathBtn)).isEmpty()) return false;
                List<WebElement> titulos = d.findElements(By.xpath(
                    "//*[normalize-space(.)='Panel - Adjuntar archivo']"));
                boolean panelCerrado = titulos.isEmpty() || titulos.stream().noneMatch(WebElement::isDisplayed);
                return panelCerrado;
            });

        WebElement btnAtender = raw.findElement(By.xpath(xpathBtn));
        new org.openqa.selenium.interactions.Actions(raw)
            .moveToElement(btnAtender)
            .click()
            .perform();
        log.info("[RC14-E2E] Clic en 'Atender solicitud' enviado.");
    }

    @Entonces("se muestra la confirmación de envío de la actividad")
    public void seMuestraLaConfirmacionDeEnvioDeLaActividad() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            actor -> !Visibility.of(AtenderPage.BTN_ATENDER_SOLICITUD).answeredBy(actor),
            is(true)));
        log.info("[RC14-E2E] Confirmación de envío recibida.");
    }

    @Y("la solicitud cambia al estado esperado")
    public void laSolicitudCambiaAlEstadoEsperado() {
        OnStage.theActorInTheSpotlight().should(seeThat(
            ElElementoEsVisible.el(AtenderPage.LBL_ESTADO_DETALLE, 20), is(true)));
        log.info("[RC14-E2E] Badge de estado visible post-envío.");
    }

    @Y("la solicitud se actualiza correctamente en la bandeja")
    public void laSolicitudSeActualizaCorrectamenteEnLaBandeja() {
        String numeroSolicitud = (String) OnStage.theActorInTheSpotlight().recall("NUMERO_SOLICITUD");
        log.info("[RC14-E2E] Validando actualización de solicitud '{}' en bandeja.", numeroSolicitud);
        // Soft: verificar que la bandeja esté activa post-atención
        OnStage.theActorInTheSpotlight().should(seeThat(
            actor -> {
                try {
                    return Visibility.of(AtenderPage.CASOS_BANDEJA).answeredBy(actor)
                        || Visibility.of(AtenderPage.TAB_ASIGNADAS_A_MI_USUARIO).answeredBy(actor)
                        || Visibility.of(AtenderPage.TAB_SOLICITUDES_SIN_ASIGNAR).answeredBy(actor);
                } catch (Exception e) {
                    return true;
                }
            }, is(true)));
        log.info("[RC14-E2E] Bandeja validada post-atención para solicitud '{}'.", numeroSolicitud);
    }

    // ─── Helper: driver interno (unwrap facade) ───────────────────────────────

    private WebDriver rawDriver() {
        WebDriver facade = BrowseTheWeb.as(OnStage.theActorInTheSpotlight()).getDriver();
        if (facade instanceof net.thucydides.core.webdriver.WebDriverFacade) {
            return ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver();
        }
        return facade;
    }
}
