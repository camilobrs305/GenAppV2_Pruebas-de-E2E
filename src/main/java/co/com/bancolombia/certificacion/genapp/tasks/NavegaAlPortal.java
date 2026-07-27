package co.com.bancolombia.certificacion.genapp.tasks;

import co.com.bancolombia.certificacion.genapp.utils.EnvironmentReader;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.actions.Open;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

public class NavegaAlPortal implements Task {

    private static final Logger log = LoggerFactory.getLogger(NavegaAlPortal.class);

    private final String url;

    public NavegaAlPortal(String url) {
        this.url = url;
    }

    @Override
    @Step("{0} navega al Portal GenApps en '#url'")
    public <T extends Actor> void performAs(T actor) {
        log.info("[NavegaAlPortal] Navegando a: {}", url);
        actor.attemptsTo(Open.url(url));

        var driver = BrowseTheWeb.as(actor).getDriver();

        // Esperar readyState complete
        new WebDriverWait(driver, Duration.ofSeconds(30))
            .until(d -> "complete".equals(
                ((JavascriptExecutor) d).executeScript("return document.readyState")));

        String currentUrl = driver.getCurrentUrl();
        log.info("[NavegaAlPortal] URL tras navegación: {}", currentUrl);

        // Manejar login Microsoft Azure AD (CI: sesión sin autenticar)
        if (currentUrl.contains("login.microsoftonline.com") || currentUrl.contains("login.microsoft.com")) {
            log.info("[NavegaAlPortal] Login Microsoft detectado. Autenticando con credenciales de automatización.");
            manejarLoginMicrosoft(driver);
            currentUrl = driver.getCurrentUrl();
            log.info("[NavegaAlPortal] URL post-login: {}", currentUrl);
        }

        // Manejar MCAS "Aviso de redirección"
        if (currentUrl.contains("certificate-checker") || currentUrl.contains("mcas-proxyweb")) {
            log.warn("[NavegaAlPortal] MCAS detectado. URL: {}", currentUrl);
            try {
                // Diagnóstico: loguear body para identificar estructura de la página MCAS
                try {
                    String bodyText = driver.findElement(By.tagName("body")).getText();
                    log.info("[NavegaAlPortal] MCAS body[0..300]: {}", bodyText.length() > 300 ? bodyText.substring(0, 300) : bodyText);
                    String bodyHtml = (String) ((JavascriptExecutor) driver).executeScript(
                        "return document.body.innerHTML.substring(0, 500);");
                    log.info("[NavegaAlPortal] MCAS HTML[0..500]: {}", bodyHtml);
                } catch (Exception diagEx) {
                    log.warn("[NavegaAlPortal] No se pudo leer body MCAS: {}", diagEx.getMessage());
                }

                // Estrategia 1: enlace con href a powerapps o texto de continuación (ES/EN)
                var links = driver.findElements(By.xpath(
                    "//a[contains(@href,'powerapps.com') or contains(@href,'mcas.ms') " +
                    "or contains(normalize-space(text()),'Continuar') " +
                    "or contains(normalize-space(text()),'Continue') " +
                    "or contains(normalize-space(text()),'continuar') " +
                    "or contains(normalize-space(text()),'Proceed') " +
                    "or contains(normalize-space(.),'Proceed')]"));

                // Estrategia 2: cualquier enlace o botón visible en la página
                if (links.isEmpty()) {
                    links = driver.findElements(By.cssSelector("a.redirect-link, a[class*='redirect'], main a, a[href*='powerapps'], a[href*='mcas']"));
                }

                // Estrategia 3: cualquier elemento clicable con texto relevante
                if (links.isEmpty()) {
                    links = driver.findElements(By.xpath(
                        "//*[self::a or self::button][normalize-space(.)!='']"));
                    log.info("[NavegaAlPortal] MCAS elementos clicables encontrados: {}", links.size());
                    if (!links.isEmpty()) {
                        log.info("[NavegaAlPortal] Primer elemento clicable: tag={} text='{}'",
                            links.get(0).getTagName(), links.get(0).getText());
                    }
                }

                if (!links.isEmpty()) {
                    log.info("[NavegaAlPortal] Clic MCAS en: '{}'", links.get(0).getText());
                    try {
                        links.get(0).click();
                    } catch (Exception ex) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", links.get(0));
                    }
                    new WebDriverWait(driver, Duration.ofSeconds(30))
                        .until(d -> !d.getCurrentUrl().contains("certificate-checker"));
                    currentUrl = driver.getCurrentUrl();
                log.info("[NavegaAlPortal] URL post-MCAS: {}", currentUrl);
                } else {
                    // Estrategia 4: extraer originalUrl del query string y navegar directamente
                    log.warn("[NavegaAlPortal] Sin enlace en MCAS. Intentando navegar via originalUrl.");
                    try {
                        java.net.URI uri = new java.net.URI(currentUrl);
                        String query = uri.getQuery();
                        if (query != null && query.contains("originalUrl=")) {
                            String originalUrl = java.net.URLDecoder.decode(
                                query.replaceAll(".*originalUrl=([^&]*).*", "$1"),
                                java.nio.charset.StandardCharsets.UTF_8);
                            log.info("[NavegaAlPortal] Navegando a originalUrl: {}", originalUrl);
                            driver.navigate().to(originalUrl);
                            new WebDriverWait(driver, Duration.ofSeconds(30))
                                .until(d -> !d.getCurrentUrl().contains("certificate-checker"));
                            log.info("[NavegaAlPortal] URL post-originalUrl: {}", driver.getCurrentUrl());
                        }
                    } catch (Exception navEx) {
                        log.error("[NavegaAlPortal] Error navegando a originalUrl: {}", navEx.getMessage());
                    }
                }
            } catch (Exception e) {
                log.warn("[NavegaAlPortal] Error manejando MCAS: {}", e.getMessage());
            }
        }

        // Verificar si tras MCAS apareció login Microsoft (CI: sesión sin autenticar)
        currentUrl = driver.getCurrentUrl();
        if (currentUrl.contains("login.microsoftonline.com") || currentUrl.contains("login.microsoft.com")) {
            log.info("[NavegaAlPortal] Login Microsoft detectado post-MCAS. URL: {}", currentUrl);
            manejarLoginMicrosoft(driver);
            currentUrl = driver.getCurrentUrl();
            log.info("[NavegaAlPortal] URL post-login (post-MCAS): {}", currentUrl);
        }

        // Esperar a que el iframe fullscreen-app-host aparezca en el DOM (máx 30s)
        try {
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> !d.findElements(By.cssSelector(
                    "iframe[name='fullscreen-app-host'], iframe#fullscreen-app-host")).isEmpty());
            log.info("[NavegaAlPortal] iframe fullscreen-app-host detectado.");
        } catch (Exception e) {
            log.warn("[NavegaAlPortal] iframe fullscreen-app-host no apareció en 30s: {}", e.getMessage());
        }

        // Nota: el diálogo de consentimiento "Permitir" aparece DENTRO del iframe.
        // Su manejo se hace en CambiarAlIframe después de hacer switchTo().frame().
    }

    private void manejarLoginMicrosoft(WebDriver driver) {
        String username = EnvironmentReader.getAutomationUsername();
        String password = EnvironmentReader.getAutomationPassword();

        if (username.isBlank() || password.isBlank()) {
            log.error("[NavegaAlPortal] AUTOMATION_USERNAME o AUTOMATION_PASSWORD no configurados. Login omitido.");
            return;
        }

        try {
            // ── Paso 1: ingresar email ────────────────────────────────────────
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> !d.findElements(By.cssSelector("input[type='email'], #i0116")).isEmpty());
            WebElement emailInput = driver.findElement(By.cssSelector("input[type='email'], #i0116"));
            emailInput.clear();
            emailInput.sendKeys(username);
            log.info("[NavegaAlPortal] Email ingresado.");

            // Click en Siguiente
            WebElement nextBtn = driver.findElement(By.cssSelector("#idSIButton9, input[type='submit']"));
            nextBtn.click();
            log.info("[NavegaAlPortal] Clic en Siguiente.");

            // ── Paso 2: ingresar contraseña ───────────────────────────────────
            new WebDriverWait(driver, Duration.ofSeconds(30))
                .until(d -> !d.findElements(By.cssSelector("input[type='password'], #i0118")).isEmpty());
            WebElement passwordInput = driver.findElement(By.cssSelector("input[type='password'], #i0118"));
            passwordInput.clear();
            passwordInput.sendKeys(password);
            log.info("[NavegaAlPortal] Contraseña ingresada.");

            // Click en Iniciar sesión
            WebElement signInBtn = driver.findElement(By.cssSelector("#idSIButton9, input[type='submit']"));
            signInBtn.click();
            log.info("[NavegaAlPortal] Clic en Iniciar sesión.");

            // ── Paso 3: "¿Mantener la sesión iniciada?" → No ──────────────────
            try {
                new WebDriverWait(driver, Duration.ofSeconds(15))
                    .until(d -> !d.findElements(By.cssSelector("#idBtn_Back, #declineButton")).isEmpty());
                driver.findElement(By.cssSelector("#idBtn_Back, #declineButton")).click();
                log.info("[NavegaAlPortal] Clic en No (mantener sesión).");
            } catch (Exception e) {
                log.debug("[NavegaAlPortal] Pantalla 'mantener sesión' no apareció.");
            }

            // Esperar redirección de vuelta a Power Apps
            new WebDriverWait(driver, Duration.ofSeconds(60))
                .until(d -> !d.getCurrentUrl().contains("login.microsoftonline.com")
                         && !d.getCurrentUrl().contains("login.microsoft.com"));
            log.info("[NavegaAlPortal] Login completado. URL: {}", driver.getCurrentUrl());

        } catch (Exception e) {
            log.error("[NavegaAlPortal] Error durante login Microsoft: {}", e.getMessage());
        }
    }

    public static NavegaAlPortal genApps() {
        return Tasks.instrumented(NavegaAlPortal.class, EnvironmentReader.getBaseUrl());
    }

    public static NavegaAlPortal enUrl(String url) {
        return Tasks.instrumented(NavegaAlPortal.class, url);
    }
}
