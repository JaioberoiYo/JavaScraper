// Import the Robot Browser (Selenium) tools
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.NoSuchElementException; // Import this for safety

// Import the "Label Maker" (Jackson) tools
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.time.Duration; 
import java.util.ArrayList;
import java.util.List;

public class Scrape {

    // Helper function to safely get text
    private static String safeGetText(WebElement row, By locator) {
        try {
            return row.findElement(locator).getText();
        } catch (NoSuchElementException e) {
            return null; // Return null if not found
        }
    }

    public static void main(String[] args) {
        
        String url = "https://akleg.gov/senate.php";
        
        List<Senator> senators = new ArrayList<>();
        WebDriver driver = new ChromeDriver();

        try {
            driver.get(url);

            System.out.println("Waiting for the senator container (id='tab1-2') to load...");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.id("tab1-2")));
            
            System.out.println("Container found! Now scraping...");

            List<WebElement> rows = driver.findElements(By.cssSelector("div#tab1-2 ul.item > li"));

            for (WebElement row : rows) {
                Senator senator = new Senator();
                
                // Name and URL
                try {
                    WebElement nameLink = row.findElement(By.cssSelector("a strong.name"));
                    WebElement link = row.findElement(By.tagName("a"));
                    senator.setName(nameLink.getText());
                    senator.setUrl(link.getAttribute("href"));
                    senator.setTitle("Senator");
                } catch (NoSuchElementException e) {
                    continue; 
                }

                // Party
                senator.setParty(safeGetText(row, By.xpath(".//dt[text()='Party:']/following-sibling::dd[1]")));

                // Position (District)
                senator.setPosition(safeGetText(row, By.xpath(".//dt[text()='District:']/following-sibling::dd[1]")));
                
                // Phone
                senator.setPhone(safeGetText(row, By.xpath(".//dt[text()='Phone:']/following-sibling::dd[1]")));
                
                // Address (from City)
                senator.setAddress(safeGetText(row, By.xpath(".//dt[text()='City:']/following-sibling::dd[1]")));

                // --- THIS IS THE FIX ---
                // Email (Finds the <a> tag and gets its 'href' attribute)
                try {
                    WebElement emailLink = row.findElement(By.cssSelector("a[href^='mailto:']"));
                    String mailtoHref = emailLink.getAttribute("href");
                    
                    // The href is "mailto:Senator.Jesse.Bjorkman@akleg.gov"
                    // We remove the "mailto:" part.
                    if (mailtoHref != null && mailtoHref.startsWith("mailto:")) {
                        senator.setEmail(mailtoHref.substring("mailto:".length()));
                    } else {
                        senator.setEmail(mailtoHref); // Fallback
                    }
                } catch (NoSuchElementException e) {
                    senator.setEmail(null); // Set to null if no email link is found
                }
                // --- END OF FIX ---

                senators.add(senator);
            }

            // All senators scraped, now write to JSON
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.writeValue(new File("senators.json"), senators);

            System.out.println("Success! Scraped " + senators.size() + " senators to senators.json");

        } catch (Exception e) {
            System.err.println("An error occurred during scraping:");
            e.printStackTrace();
        } finally {
            // ALWAYS close the browser
            if (driver != null) {
                driver.quit();
            }
        }
    }
}