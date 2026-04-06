package com.cardiff.comm;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "spring.datasource.driver-class-name=org.mariadb.jdbc.Driver",

                // Use main database
                "spring.datasource.url=jdbc:mariadb://localhost:3306/community",
                "spring.datasource.username=root",
                "spring.datasource.password=comsc",

                // Disable test database
                "spring.test.database.replace=NONE",
                "spring.sql.init.mode=never",
                "spring.jpa.hibernate.ddl-auto=none",
        }
)
public class WebDriverPageTests {
        @Value("${local.server.port}")
        private int port;

        WebDriver webDriver;

        @BeforeAll
        static void setupClass() {
            WebDriverManager.firefoxdriver().setup();
        }

        @BeforeEach
        void setupTest() {
            FirefoxOptions options = new FirefoxOptions();
            options.addArguments("--headless");
            webDriver = new FirefoxDriver(options);
        }

        @AfterEach
        void teardown() {
            webDriver.quit();
        }
        //Test for other web-driver
        @Test
        public void testAllLogins() throws InterruptedException {
            this.webDriver.get("http://localhost:" + Integer.toString(port) + "/");
            this.webDriver.findElement(By.id("resident_access_code")).sendKeys("CaRdiff*r0ck25$");
            this.webDriver.findElement(By.id("login_submit_button")).click();
            Thread.sleep(2000);

            this.webDriver.findElement(By.linkText("Logout")).click();
            this.webDriver.findElement(By.id("LogoutButton")).click();
            Thread.sleep(5000);

            this.webDriver.get("http://localhost:" + Integer.toString(port) + "/organiser_login");
            this.webDriver.findElement(By.id("organiser_username")).sendKeys("Org1");
            this.webDriver.findElement(By.id("organiser_access_code")).sendKeys("Org12345");
            this.webDriver.findElement(By.id("login_submit_button")).click();
            Thread.sleep(2000);

            this.webDriver.findElement(By.linkText("Logout")).click();
            this.webDriver.findElement(By.id("LogoutButton")).click();
            Thread.sleep(5000);

            this.webDriver.get("http://localhost:" + Integer.toString(port) + "/admin_login");
            this.webDriver.findElement(By.id("organiser_username")).sendKeys("Admin1");
            this.webDriver.findElement(By.id("organiser_access_code")).sendKeys("Admin12345");
            this.webDriver.findElement(By.id("login_submit_button")).click();
            Thread.sleep(2000);

            this.webDriver.findElement(By.linkText("Logout")).click();
            this.webDriver.findElement(By.id("LogoutButton")).click();
            Thread.sleep(5000);

        }
        @Test
        public void testFullResidentAndAdminFlow() throws InterruptedException {

            this.webDriver.get("http://localhost:" + Integer.toString(port) + "/");
            this.webDriver.findElement(By.id("resident_access_code")).sendKeys("CaRdiff*r0ck25$");
            this.webDriver.findElement(By.id("login_submit_button")).click();
            Thread.sleep(2000);


            this.webDriver.findElement(By.linkText("Contact Local Administrator")).click();
            Thread.sleep(2000);


            this.webDriver.findElement(By.id("reviewName")).sendKeys("Ashley");
            this.webDriver.findElement(By.id("reviewEmail")).sendKeys("ashleyrocks2025@hotmail.com");
            this.webDriver.findElement(By.id("reviewComment")).sendKeys("This is a comment that is definitely more than twenty words long to ensure validation passes correctly");
            this.webDriver.findElement(By.id("review_submit_button")).click();
            Thread.sleep(2000);


            org.openqa.selenium.Alert alert = webDriver.switchTo().alert();
            System.out.println("Alert text: " + alert.getText());
            alert.accept();
            Thread.sleep(2000);


            this.webDriver.findElement(By.linkText("Logout")).click();
            this.webDriver.findElement(By.id("LogoutButton")).click();
            Thread.sleep(2000);

            this.webDriver.get("http://localhost:" + Integer.toString(port) + "/admin_login");
            this.webDriver.findElement(By.id("organiser_username")).sendKeys("Admin1");
            this.webDriver.findElement(By.id("organiser_access_code")).sendKeys("Admin12345");
            this.webDriver.findElement(By.id("login_submit_button")).click();
            Thread.sleep(2000);

            this.webDriver.findElement(By.linkText("View Resident's Comments")).click();
            assertTrue(webDriver.findElement(By.id("residentTableBody")).getText().contains("Ashley"));
            Thread.sleep(2000);

            this.webDriver.findElement(By.linkText("Logout")).click();
            this.webDriver.findElement(By.id("LogoutButton")).click();
            Thread.sleep(2000);
        }

}
