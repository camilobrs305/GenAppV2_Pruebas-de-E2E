package co.com.bancolombia.certificacion.genapp.interactions;

import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Interaction;
import net.serenitybdd.screenplay.Tasks;
import net.serenitybdd.screenplay.abilities.BrowseTheWeb;
import net.serenitybdd.screenplay.targets.Target;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Interaction que dispara la secuencia de PointerEvents requerida por Power Apps Canvas.
 * Selenium element.click() solo genera MouseEvent — Power Apps usa pointerdown/pointerup.
 */
public class ClickPowerApps implements Interaction {

    private static final Logger log = LoggerFactory.getLogger(ClickPowerApps.class);

    private static final String JS_POINTER_CLICK =
        "var el = arguments[0];" +
        "var opt = {bubbles:true, cancelable:true, view:window, pointerType:'mouse', isPrimary:true, button:0, buttons:1};" +
        "el.dispatchEvent(new PointerEvent('pointerover',  opt));" +
        "el.dispatchEvent(new PointerEvent('pointerenter', opt));" +
        "el.dispatchEvent(new PointerEvent('pointerdown',  opt));" +
        "el.dispatchEvent(new MouseEvent('mousedown', {bubbles:true, cancelable:true, view:window, button:0, buttons:1}));" +
        "el.dispatchEvent(new PointerEvent('pointerup',   opt));" +
        "el.dispatchEvent(new MouseEvent('mouseup',  {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));" +
        "el.dispatchEvent(new MouseEvent('click',    {bubbles:true, cancelable:true, view:window, button:0, buttons:0}));";

    private final Target target;

    public ClickPowerApps(Target target) {
        this.target = target;
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        WebDriver driver = BrowseTheWeb.as(actor).getDriver();
        WebElement element = target.resolveFor(actor);
        ((JavascriptExecutor) driver).executeScript(JS_POINTER_CLICK, element);
        log.info("[ClickPowerApps] PointerEvent click en '{}'.", target.getName());
    }

    public static ClickPowerApps en(Target target) {
        return Tasks.instrumented(ClickPowerApps.class, target);
    }
}
