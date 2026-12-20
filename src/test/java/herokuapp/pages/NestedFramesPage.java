package herokuapp.pages;

import ru.playwright.forge.annotation.ElementTitle;
import ru.playwright.forge.annotation.FindByXpath;
import ru.playwright.forge.annotation.PageObject;
import ru.playwright.forge.annotation.Required;
import ru.playwright.forge.element.Div;

@PageObject(name = "Nested Frames")
public class NestedFramesPage extends BasePage<NestedFramesPage> {

    @FindByXpath("//frame[@name='frame-top']")
    @Required
    @ElementTitle("Верхний фрейм")
    public Div frameTop;

    @Override
    protected String path() {
        return "/nested_frames";
    }
}
