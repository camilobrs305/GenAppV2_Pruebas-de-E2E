package co.com.bancolombia.certificacion.genapp.tasks.proceso;

import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * Agrupa las operaciones CRUD sobre usuarios del flujo:
 * crear, editar (primer usuario), cambiar estado (primer usuario), eliminar (primer usuario).
 */
public class GestionarUsuarioDelFlujo implements Task {

    public enum Operacion { CREAR, EDITAR, CAMBIAR_ESTADO, ELIMINAR }

    private static final Logger log = LoggerFactory.getLogger(GestionarUsuarioDelFlujo.class);
    private static final String IFRAME = "fullscreen-app-host";

    private final Operacion operacion;
    private final Map<String, String> datos;

    public GestionarUsuarioDelFlujo(Operacion operacion, Map<String, String> datos) {
        this.operacion = operacion;
        this.datos = datos;
    }

    public static GestionarUsuarioDelFlujo crear(Map<String, String> datos) {
        return Tasks.instrumented(GestionarUsuarioDelFlujo.class, Operacion.CREAR, datos);
    }

    public static GestionarUsuarioDelFlujo editarElPrimero() {
        return Tasks.instrumented(GestionarUsuarioDelFlujo.class, Operacion.EDITAR, (Map<String, String>) null);
    }

    public static GestionarUsuarioDelFlujo cambiarEstadoDelPrimero() {
        return Tasks.instrumented(GestionarUsuarioDelFlujo.class, Operacion.CAMBIAR_ESTADO, (Map<String, String>) null);
    }

    public static GestionarUsuarioDelFlujo eliminarElPrimero() {
        return Tasks.instrumented(GestionarUsuarioDelFlujo.class, Operacion.ELIMINAR, (Map<String, String>) null);
    }

    @Override
    @Step("{0} gestiona usuario del flujo: {operacion}")
    public <T extends Actor> void performAs(T actor) {
        WebDriver facade = BrowseTheWeb.as(actor).getDriver();
        WebDriver raw = facade instanceof net.thucydides.core.webdriver.WebDriverFacade
            ? ((net.thucydides.core.webdriver.WebDriverFacade) facade).getProxiedDriver() : facade;
        JavascriptExecutor js = (JavascriptExecutor) raw;

        reentrarIframe(raw);

        switch (operacion) {
            case CREAR:       crearUsuario(raw, js, datos); break;
            case EDITAR:      editarPrimerUsuario(raw, js); break;
            case CAMBIAR_ESTADO: cambiarEstadoPrimerUsuario(raw, js); break;
            case ELIMINAR:    eliminarPrimerUsuario(raw, js); break;
        }

        resyncFacade(facade);
    }

    private void crearUsuario(WebDriver raw, JavascriptExecutor js, Map<String, String> datos) {
        // Click en botón crear usuario
        clickBoton(raw, js, "Crear usuario", "Agregar usuario", "Nuevo usuario");
        log.info("[GestionarUsuarioDelFlujo] Popup crear usuario abierto.");

        // Esperar que el formulario esté disponible
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath("//input[@aria-label='GenApp']")).isEmpty());

        if (datos != null) {
            llenarInputPorIndice(raw, js, 0, datos.getOrDefault("nombre", "Usuario Auto"));
            llenarInputPorIndice(raw, js, 1, datos.getOrDefault("correo", "auto@bancolombia.com.co"));

            // Dropdowns: área, rol, actividad
            seleccionarDropdown(raw, js, 0, datos.getOrDefault("area", "TI"));
            seleccionarDropdown(raw, js, 1, datos.getOrDefault("rol", "RADICAR"));
            seleccionarDropdown(raw, js, 2, datos.getOrDefault("actividad", "Radicación"));
        }

        clickBoton(raw, js, "Guardar usuario", "Guardar", "Crear");
        log.info("[GestionarUsuarioDelFlujo] Usuario guardado.");
    }

    private void editarPrimerUsuario(WebDriver raw, JavascriptExecutor js) {
        seleccionarPrimerItem(raw, js);
        clickBoton(raw, js, "Editar");
        log.info("[GestionarUsuarioDelFlujo] Editando primer usuario.");

        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> !d.findElements(By.xpath("//input[@aria-label='GenApp']")).isEmpty());

        // Modificar nombre con sufijo _EDIT
        List<WebElement> inputs = raw.findElements(By.xpath("//input[@aria-label='GenApp']"));
        if (!inputs.isEmpty()) {
            WebElement inp = inputs.get(0);
            String valActual = inp.getAttribute("value");
            String nuevoVal = (valActual != null && !valActual.isEmpty()) ? valActual + "_EDIT" : "USUARIO_EDIT";
            inp.click(); inp.clear(); inp.sendKeys(nuevoVal);
            js.executeScript("arguments[0].blur();", inp);
        }

        clickBoton(raw, js, "Guardar usuario", "Guardar");
        log.info("[GestionarUsuarioDelFlujo] Usuario editado y guardado.");
    }

    private void cambiarEstadoPrimerUsuario(WebDriver raw, JavascriptExecutor js) {
        seleccionarPrimerItem(raw, js);
        log.info("[GestionarUsuarioDelFlujo] Cambiando estado del primer usuario.");

        // Buscar toggle de estado
        List<WebElement> toggles = raw.findElements(By.xpath("//*[@role='switch']"));
        if (!toggles.isEmpty()) {
            js.executeScript("arguments[0].click();", toggles.get(0));
            try { Thread.sleep(500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            log.info("[GestionarUsuarioDelFlujo] Toggle de estado cambiado.");
        } else {
            // Intentar botón de habilitar/deshabilitar
            clickBoton(raw, js, "Habilitar", "Deshabilitar", "Activar");
        }
    }

    private void eliminarPrimerUsuario(WebDriver raw, JavascriptExecutor js) {
        int itemsAntes = raw.findElements(By.xpath("//*[@role='listitem']")).size();
        seleccionarPrimerItem(raw, js);
        clickBoton(raw, js, "Eliminar");
        confirmarEliminacion(raw, js);
        new WebDriverWait(raw, Duration.ofSeconds(15))
            .until(d -> d.findElements(By.xpath("//*[@role='listitem']")).size() < itemsAntes);
        log.info("[GestionarUsuarioDelFlujo] Usuario eliminado.");
    }

    private void seleccionarPrimerItem(WebDriver raw, JavascriptExecutor js) {
        new WebDriverWait(raw, Duration.ofSeconds(20))
            .until(d -> !d.findElements(By.xpath("//*[@role='listitem']")).isEmpty());
        try { Thread.sleep(400); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        js.executeScript(
            "var items=document.querySelectorAll('[role=\"listitem\"]');" +
            "if(items.length>0) items[0].click();");
    }

    private void llenarInputPorIndice(WebDriver raw, JavascriptExecutor js, int indice, String valor) {
        try {
            List<WebElement> inputs = raw.findElements(By.xpath("//input[@aria-label='GenApp']"));
            if (indice < inputs.size()) {
                WebElement inp = inputs.get(indice);
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", inp);
                inp.click(); inp.clear(); inp.sendKeys(valor);
                js.executeScript("arguments[0].blur();", inp);
            }
        } catch (Exception e) {
            log.warn("[GestionarUsuarioDelFlujo] Error llenando input[{}]: {}", indice, e.getMessage());
        }
    }

    private void seleccionarDropdown(WebDriver raw, JavascriptExecutor js, int indice, String valor) {
        try {
            List<WebElement> ddls = raw.findElements(By.xpath("//*[@aria-label='input_FilterStatus_Example']"));
            if (indice < ddls.size()) {
                js.executeScript("arguments[0].click();", ddls.get(indice));
                new WebDriverWait(raw, Duration.ofSeconds(10))
                    .until(d -> !d.findElements(By.xpath("//*[@role='option']")).isEmpty());
                try { Thread.sleep(300); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                js.executeScript(
                    "var opts=document.querySelectorAll('[role=\"option\"]');" +
                    "if(opts.length>0) opts[0].click();");
                new WebDriverWait(raw, Duration.ofSeconds(5))
                    .until(d -> d.findElements(By.xpath("//*[@role='option']")).isEmpty());
            }
        } catch (Exception e) {
            log.warn("[GestionarUsuarioDelFlujo] Error seleccionando dropdown[{}]: {}", indice, e.getMessage());
        }
    }

    private void clickBoton(WebDriver raw, JavascriptExecutor js, String... textos) {
        for (String texto : textos) {
            List<WebElement> btns = raw.findElements(By.xpath(
                "//button[contains(@class,'appmagic-button-container') and .//div[normalize-space(text())='" + texto + "']]"));
            if (!btns.isEmpty()) {
                js.executeScript(
                    "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                    "for(var i=0;i<btns.length;i++){" +
                    "  if((btns[i].textContent||'').replace(/\\s+/g,' ').trim()===arguments[0]){btns[i].click();break;}" +
                    "}", texto);
                return;
            }
        }
        log.warn("[GestionarUsuarioDelFlujo] No se encontró botón con textos: {}", (Object) textos);
    }

    private void confirmarEliminacion(WebDriver raw, JavascriptExecutor js) {
        try {
            new WebDriverWait(raw, Duration.ofSeconds(5))
                .until(d -> !d.findElements(By.xpath(
                    "//button[contains(@class,'appmagic-button-container') and " +
                    "(.//div[normalize-space(text())='Confirmar'] or .//div[normalize-space(text())='Aceptar'] or .//div[normalize-space(text())='Sí'])]"
                )).isEmpty());
            js.executeScript(
                "var btns=document.querySelectorAll('button.appmagic-button-container');" +
                "for(var i=0;i<btns.length;i++){" +
                "  var t=(btns[i].textContent||'').replace(/\\s+/g,' ').trim();" +
                "  if(t==='Confirmar'||t==='Aceptar'||t==='Sí'){btns[i].click();break;}" +
                "}");
        } catch (Exception e) {
            log.info("[GestionarUsuarioDelFlujo] Sin diálogo de confirmación.");
        }
    }

    private void reentrarIframe(WebDriver raw) {
        raw.switchTo().defaultContent();
        new WebDriverWait(raw, Duration.ofSeconds(10))
            .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
        raw.switchTo().frame(raw.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
    }

    private void resyncFacade(WebDriver facade) {
        try {
            facade.switchTo().defaultContent();
            new WebDriverWait(facade, Duration.ofSeconds(10))
                .until(d -> !d.findElements(By.cssSelector("iframe[name='" + IFRAME + "']")).isEmpty());
            facade.switchTo().frame(facade.findElement(By.cssSelector("iframe[name='" + IFRAME + "']")));
        } catch (Exception e) {
            log.warn("[GestionarUsuarioDelFlujo] Error re-sync facade: {}", e.getMessage());
        }
    }
}
