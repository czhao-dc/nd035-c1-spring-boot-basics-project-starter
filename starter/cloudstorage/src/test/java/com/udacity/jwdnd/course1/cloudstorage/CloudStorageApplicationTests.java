package com.udacity.jwdnd.course1.cloudstorage;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.web.server.LocalServerPort;

import java.io.File;
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CloudStorageApplicationTests {

	@LocalServerPort
	private int port;

	private WebDriver driver;

	@BeforeAll
	static void beforeAll() {
		WebDriverManager.chromedriver().setup();
	}

	@BeforeEach
	public void beforeEach() {
		this.driver = new ChromeDriver();
	}

	@AfterEach
	public void afterEach() {
		if (this.driver != null) {
			driver.quit();
		}
	}

	@Test
	public void getLoginPage() {
		driver.get("http://localhost:" + this.port + "/login");
		Assertions.assertEquals("Login", driver.getTitle());
	}

	/**
	 * PLEASE DO NOT DELETE THIS method.
	 * Helper method for Udacity-supplied sanity checks.
	 **/
	private void doMockSignUp(String firstName, String lastName, String userName, String password){
		// Create a dummy account for logging in later.

		// Visit the sign-up page.
		WebDriverWait webDriverWait = new WebDriverWait(driver, 2);
		driver.get("http://localhost:" + this.port + "/signup");
		webDriverWait.until(ExpectedConditions.titleContains("Sign Up"));
		
		// Fill out credentials
		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputFirstName")));
		WebElement inputFirstName = driver.findElement(By.id("inputFirstName"));
		inputFirstName.click();
		inputFirstName.sendKeys(firstName);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputLastName")));
		WebElement inputLastName = driver.findElement(By.id("inputLastName"));
		inputLastName.click();
		inputLastName.sendKeys(lastName);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputUsername")));
		WebElement inputUsername = driver.findElement(By.id("inputUsername"));
		inputUsername.click();
		inputUsername.sendKeys(userName);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputPassword")));
		WebElement inputPassword = driver.findElement(By.id("inputPassword"));
		inputPassword.click();
		inputPassword.sendKeys(password);

		// Attempt to sign up.
		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("buttonSignUp")));
		WebElement buttonSignUp = driver.findElement(By.id("buttonSignUp"));
		buttonSignUp.click();

		/* Check that the sign up was successful. 
		// You may have to modify the element "success-msg" and the sign-up 
		// success message below depening on the rest of your code.
		*/
		Assertions.assertTrue(driver.findElement(By.id("success-msg")).getText().contains("You successfully signed up!"));
	}

	
	
	/**
	 * PLEASE DO NOT DELETE THIS method.
	 * Helper method for Udacity-supplied sanity checks.
	 **/
	private void doLogIn(String userName, String password)
	{
		// Log in to our dummy account.
		driver.get("http://localhost:" + this.port + "/login");
		WebDriverWait webDriverWait = new WebDriverWait(driver, 2);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputUsername")));
		WebElement loginUserName = driver.findElement(By.id("inputUsername"));
		loginUserName.click();
		loginUserName.sendKeys(userName);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("inputPassword")));
		WebElement loginPassword = driver.findElement(By.id("inputPassword"));
		loginPassword.click();
		loginPassword.sendKeys(password);

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
		WebElement loginButton = driver.findElement(By.id("login-button"));
		loginButton.click();

		webDriverWait.until(ExpectedConditions.titleContains("Home"));

	}

	/**
	 * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the 
	 * rest of your code. 
	 * This test is provided by Udacity to perform some basic sanity testing of 
	 * your code to ensure that it meets certain rubric criteria. 
	 * 
	 * If this test is failing, please ensure that you are handling redirecting users 
	 * back to the login page after a succesful sign up.
	 * Read more about the requirement in the rubric: 
	 * https://review.udacity.com/#!/rubrics/2724/view 
	 */
	@Test
	public void testRedirection() {
		// Create a test account
		doMockSignUp("Redirection","Test","RT","123");
		
		// Check if we have been redirected to the log in page.
		Assertions.assertEquals("http://localhost:" + this.port + "/login", driver.getCurrentUrl());
	}

	/**
	 * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the 
	 * rest of your code. 
	 * This test is provided by Udacity to perform some basic sanity testing of 
	 * your code to ensure that it meets certain rubric criteria. 
	 * 
	 * If this test is failing, please ensure that you are handling bad URLs 
	 * gracefully, for example with a custom error page.
	 * 
	 * Read more about custom error pages at: 
	 * https://attacomsian.com/blog/spring-boot-custom-error-page#displaying-custom-error-page
	 */
	@Test
	public void testBadUrl() {
		// Create a test account
		doMockSignUp("URL","Test","UT","123");
		doLogIn("UT", "123");
		
		// Try to access a random made-up URL.
		driver.get("http://localhost:" + this.port + "/some-random-page");
		Assertions.assertFalse(driver.getPageSource().contains("Whitelabel Error Page"));
	}

	@Test	public void testUnauthorizedAccess() {
		// Try to access home page without logging in
		driver.get("http://localhost:" + this.port + "/home");

		// Verify that we are redirected to the login page
		Assertions.assertEquals("http://localhost:" + this.port + "/login", driver.getCurrentUrl());
		Assertions.assertEquals("Login", driver.getTitle());

		// Verify that we cannot access notes, credentials, or files
		Assertions.assertFalse(driver.getPageSource().contains("nav-notes-tab"));
	}

	@Test
	public void testSignupLoginLogout() {
		// Create a user
		String username = "testuser1";
		String password = "testpassword1";
		doMockSignUp("John", "Doe", username, password);

		// Login
		doLogIn(username, password);

		// Verify home page is accessible
		Assertions.assertEquals("Home", driver.getTitle());

		// Logout
		WebDriverWait webDriverWait = new WebDriverWait(driver, 2);
		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("logout-button")));
		WebElement logoutButton = driver.findElement(By.id("logout-button"));
		logoutButton.click();

		// Verify we are on the login page
		webDriverWait.until(ExpectedConditions.titleContains("Login"));
		Assertions.assertEquals("Login", driver.getTitle());

		// Verify home page is no longer accessible
		driver.get("http://localhost:" + this.port + "/home");
		Assertions.assertNotEquals("Home", driver.getTitle());
		Assertions.assertEquals("Login", driver.getTitle());
	}

	@Test
	public void testNoteCreationEditingDeletion() {
		// Create and log in user
		String username = "noteuser";
		String password = "notepassword";
		doMockSignUp("Note", "User", username, password);
		doLogIn(username, password);

		WebDriverWait wait = new WebDriverWait(driver, 10);

		// 1. Create a note and verify it is displayed.
		String noteTitle = "My First Note";
		String noteDescription = "This is the description for my first note.";
		createNote(wait, noteTitle, noteDescription);

		// Go back to home and verify note is there
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title")));
		Assertions.assertEquals(noteTitle, driver.findElement(By.id("note-title")).getText());
		Assertions.assertEquals(noteDescription, driver.findElement(By.id("note-description")).getText());

		// 2. Edit an existing note and verify that the changes are displayed.
		String updatedNoteTitle = "Updated Note Title";
		String updatedNoteDescription = "This is the updated description.";
		editNote(wait, updatedNoteTitle, updatedNoteDescription);

		// Go back to home and verify changes
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title")));
		Assertions.assertEquals(updatedNoteTitle, driver.findElement(By.id("note-title")).getText());
		Assertions.assertEquals(updatedNoteDescription, driver.findElement(By.id("note-description")).getText());

		// 3. Delete a note and verify that the note is no longer displayed.
		deleteNote(wait);

		// Go back to home and verify note is gone
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		Assertions.assertTrue(driver.findElements(By.id("note-title")).isEmpty());
	}

	@Test
	public void testCredentialCreationEditingDeletion() {
		// Create and log in user
		String username = "creduser";
		String password = "credpassword";
		doMockSignUp("Credential", "User", username, password);
		doLogIn(username, password);

		WebDriverWait wait = new WebDriverWait(driver, 10);

		// 1. Create a set of credentials and verify display
		String url = "www.example.com";
		String credUsername = "myuser";
		String credPassword = "mypassword";
		createCredential(wait, url, credUsername, credPassword);

		// Go back to home and verify credential is there
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cred-url")));
		Assertions.assertEquals(url, driver.findElement(By.id("cred-url")).getText());
		Assertions.assertEquals(credUsername, driver.findElement(By.id("cred-username")).getText());
		Assertions.assertNotEquals(credPassword, driver.findElement(By.id("cred-password")).getText());

		// 2. View, verify unencrypted password, and edit
		String updatedUrl = "www.anotherexample.com";
		String updatedUsername = "anotheruser";
		editCredential(wait, credPassword, updatedUrl, updatedUsername);

		// Go back to home and verify changes
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cred-url")));
		Assertions.assertEquals(updatedUrl, driver.findElement(By.id("cred-url")).getText());
		Assertions.assertEquals(updatedUsername, driver.findElement(By.id("cred-username")).getText());

		// 3. Delete the credential
		deleteCredential(wait);

		// Go back to home and verify credential is gone
		driver.get("http://localhost:" + this.port + "/home");
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		Assertions.assertTrue(driver.findElements(By.id("cred-url")).isEmpty());
	}

	// Helper methods for Note tests
	private void createNote(WebDriverWait wait, String title, String description) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("add-new-note-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title-field"))).sendKeys(title);
		driver.findElement(By.id("note-description-field")).sendKeys(description);
		wait.until(ExpectedConditions.elementToBeClickable(By.id("note-modal-save-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	private void editNote(WebDriverWait wait, String updatedTitle, String updatedDescription) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-note-button"))).click();
		WebElement titleField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("note-title-field")));
		titleField.clear();
		titleField.sendKeys(updatedTitle);
		WebElement descField = driver.findElement(By.id("note-description-field"));
		descField.clear();
		descField.sendKeys(updatedDescription);
		wait.until(ExpectedConditions.elementToBeClickable(By.id("note-modal-save-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	private void deleteNote(WebDriverWait wait) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-notes-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("delete-note-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	// Helper methods for Credential tests
	private void createCredential(WebDriverWait wait, String url, String username, String password) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("add-new-credential-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("credential-url-field"))).sendKeys(url);
		driver.findElement(By.id("credential-username-field")).sendKeys(username);
		driver.findElement(By.id("credential-password-field")).sendKeys(password);
		wait.until(ExpectedConditions.elementToBeClickable(By.id("credential-modal-save-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	private void editCredential(WebDriverWait wait, String originalPassword, String updatedUrl, String updatedUsername) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("edit-credential-button"))).click();
		WebElement passwordField = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("credential-password-field")));
		Assertions.assertEquals(originalPassword, passwordField.getAttribute("value"));

		WebElement urlField = driver.findElement(By.id("credential-url-field"));
		urlField.clear();
		urlField.sendKeys(updatedUrl);

		WebElement usernameField = driver.findElement(By.id("credential-username-field"));
		usernameField.clear();
		usernameField.sendKeys(updatedUsername);

		wait.until(ExpectedConditions.elementToBeClickable(By.id("credential-modal-save-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	private void deleteCredential(WebDriverWait wait) {
		wait.until(ExpectedConditions.elementToBeClickable(By.id("nav-credentials-tab"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.id("delete-credential-button"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("success-msg")));
	}

	/**
	 * PLEASE DO NOT DELETE THIS TEST. You may modify this test to work with the 
	 * rest of your code. 
	 * This test is provided by Udacity to perform some basic sanity testing of 
	 * your code to ensure that it meets certain rubric criteria. 
	 * 
	 * If this test is failing, please ensure that you are handling uploading large files (>1MB),
	 * gracefully in your code. 
	 * 
	 * Read more about file size limits here: 
	 * https://spring.io/guides/gs/uploading-files/ under the "Tuning File Upload Limits" section.
	 */
	@Test
	public void testLargeUpload() {
		// Create a test account
		doMockSignUp("Large File","Test","LFT","123");
		doLogIn("LFT", "123");

		// Try to upload an arbitrary large file
		WebDriverWait webDriverWait = new WebDriverWait(driver, 2);
		String fileName = "upload5m.zip";

		webDriverWait.until(ExpectedConditions.visibilityOfElementLocated(By.id("fileUpload")));
		WebElement fileSelectButton = driver.findElement(By.id("fileUpload"));
		fileSelectButton.sendKeys(new File(fileName).getAbsolutePath());

		WebElement uploadButton = driver.findElement(By.id("uploadButton"));
		uploadButton.click();
		try {
			webDriverWait.until(ExpectedConditions.presenceOfElementLocated(By.id("success")));
		} catch (org.openqa.selenium.TimeoutException e) {
			System.out.println("Large File upload failed");
		}
		Assertions.assertFalse(driver.getPageSource().contains("HTTP Status 403 – Forbidden"));

	}



}
