package co.com.bancolombia.certificacion.genapp.userinterfaces;

import net.serenitybdd.screenplay.targets.Target;

/**
 * UI Map de la página de login.
 * Define únicamente Targets (localizadores); no contiene lógica de negocio.
 * Compatible con Screenplay Pattern — no extiende PageObject.
 *
 * Ajustar los selectores CSS/XPath al HTML real de la aplicación bajo prueba.
 */
public final class LoginPage {

    private LoginPage() {
    }

    // Microsoft AAD / MCAS login page selectors
    public static final Target USERNAME_FIELD =
            Target.the("campo de correo electrónico")
                    .locatedBy("input[name='loginfmt'], input[type='email']");

    public static final Target NEXT_BUTTON =
            Target.the("botón Siguiente")
                    .locatedBy("input[id='idSIButton9'], input[type='submit']");

    public static final Target PASSWORD_FIELD =
            Target.the("campo de contraseña")
                    .locatedBy("input[name='passwd'], input[type='password']");

    public static final Target LOGIN_BUTTON =
            Target.the("botón Iniciar sesión")
                    .locatedBy("input[id='idSIButton9'], input[type='submit']");

    public static final Target STAY_SIGNED_IN_BUTTON =
            Target.the("botón Sí (mantener sesión)")
                    .locatedBy("input[id='idSIButton9']");

    public static final Target STAY_SIGNED_IN_NO_BUTTON =
            Target.the("botón No (no mantener sesión)")
                    .locatedBy("input[id='idBtn_Back']");

    public static final Target WELCOME_MESSAGE =
            Target.the("aplicación PowerApps cargada")
                    .locatedBy("iframe[name='fullscreen-app-host'], #fullscreen-app-host, [data-automation-id='publishedAppIframe']");

    public static final Target ERROR_MESSAGE =
            Target.the("mensaje de error de autenticación")
                    .locatedBy("#passwordError, #usernameError, [id*='Error'], .alert");
}
