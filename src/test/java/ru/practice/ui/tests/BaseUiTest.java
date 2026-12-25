package ru.practice.ui.tests;

import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.cookies;
import static com.codeborne.selenide.Selenide.open;

abstract class BaseUiTest {
    static {
        SelenideLogger.addListener("allure", new AllureSelenide()
                .screenshots(true)
                .savePageSource(true));
    }

    @BeforeEach
    void openSiteWithCleanCookies() {
        open("/");
        cookies().clear();
    }
}