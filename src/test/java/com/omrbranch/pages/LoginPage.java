package com.omrbranch.pages;

import org.openqa.selenium.By;

import com.omrbranch.base.DriverManager;
import com.omrbranch.utils.ElementActionsUtil;

/**
 * LoginPage ========= Supports: -> Native App locators -> Mobile Browser
 * locators
 */
public class LoginPage {

  private final ElementActionsUtil actions = new ElementActionsUtil();

  // ==========================================================
  // APP LOCATORS
  // ==========================================================
  private final By appTxtEmail = By.xpath("//android.widget.EditText[@content-desc='Email Address']");

  private final By appTxtPassword = By.xpath("//android.widget.EditText[@content-desc='Password']");

  private final By appBtnLogin = By.xpath("//android.view.ViewGroup[@resource-id='login_button']");

  private final By appLoginErrorMessage = By.xpath("//android.widget.TextView[@resource-id='login_error_message']");

  // ==========================================================
  // MOBILE BROWSER LOCATORS
  // ==========================================================
  private final By webTxtEmail = By.id("email");
  private final By webTxtPassword = By.id("pass");
  private final By webBtnLogin = By.xpath("//button[@value='login']");
  private final By webLoginErrorMessage = By.id("errorMessage");

  // ==========================================================
  // LOCATOR RESOLVER
  // ==========================================================

  private boolean isApp() {
    return DriverManager.getAppDriver() != null;
  }

  private By emailField() {
    return isApp() ? appTxtEmail : webTxtEmail;
  }

  private By passwordField() {
    return isApp() ? appTxtPassword : webTxtPassword;
  }

  private By loginButton() {
    return isApp() ? appBtnLogin : webBtnLogin;
  }

  private By loginErrorMessage() {
    return isApp() ? appLoginErrorMessage : webLoginErrorMessage;
  }

  // ==========================================================
  // PAGE ACTIONS
  // ==========================================================

  public void login(String userName, String password) throws InterruptedException {
    actions.type(emailField(), userName);
    actions.type(passwordField(), password);
    actions.click(loginButton());
    
  }

  public String getLoginErrorMessage() {
    return actions.getText(loginErrorMessage());
  }
  
  public void clickLoginButton() {
	  
	  actions.click(loginButton());
}
}
