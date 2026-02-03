package com.omrbranch.stepdefinition;

import org.junit.Assert;

import com.omrbranch.base.BaseClass;
import com.omrbranch.manager.PageObjectManager;

import io.cucumber.java.en.*;

public class TC001_LoginSteps extends BaseClass{

	PageObjectManager pom = new PageObjectManager();
	

	@Given("User is on the OMR Branch hotel page")
	public void userIsOnTheOMRBranchHotelPage() {
		
	}
	@When("User enter {string} and {string} and click login")
	public void userEnterAndAndClickLogin(String userName, String password) throws InterruptedException  {
		
	 pom.getLoginPage().login(userName, password);
	 
	}
	@Then("User should verify success message after login {string}")
	public void userShouldVerifySuccessMessageAfterLogin(String expectedLoginMessageText) {
		
		String actualLoginMessageText = pom.getExploreHotelPage().getLoginMessageText();
		
		String[] split = expectedLoginMessageText.split(" ");
		
		if (actualLoginMessageText.contains(split[0]) && actualLoginMessageText.contains(split[1])) {
			Assert.assertTrue("Verify After Login", true);
			
		}else {
			
			Assert.assertTrue("Verify After Login", false);

		}
	}
	

	@Then("User should verify error message after login {string}")
	public void userShouldVerifyErrorMessageAfterLogin(String expectedLoginErrorMessage) {
		String actualLoginErrorMessage = pom.getLoginPage().getLoginErrorMessage();
		
		Assert.assertEquals("Verifying the Error Message", expectedLoginErrorMessage, actualLoginErrorMessage);
		
	}
	

	@When("User click on login button")
	public void userClickOnLoginButton() {
		
		pom.getLoginPage().clickLoginButton();
	}






	

//	@Then("User should verify error message after login {string}")
//	public void userShouldVerifyErrorMessageAfterLogin(String expectedLoginErrorMessage) {
//		
//		String actualLoginErrorMessage = pom.getLoginPage().getLoginErrorMessage();
//		
//		Assert.assertEquals("Verifying the Error Message", expectedLoginErrorMessage, actualLoginErrorMessage);
//	}
//	
//	@When("User click on login button")
//	public void userClickOnLoginButton() {
//		
//		
//	}
	

}


