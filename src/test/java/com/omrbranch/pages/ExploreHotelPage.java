package com.omrbranch.pages;

import org.openqa.selenium.By;

import com.omrbranch.base.BaseClass;
import com.omrbranch.utils.ElementActionsUtil;

public class ExploreHotelPage extends BaseClass{
	
	private final ElementActionsUtil actions = new ElementActionsUtil();
	
	By textLoginMessage = By.xpath("//android.widget.TextView[@resource-id='header_welcome']");
	
	public String getLoginMessageText() {
		
		return actions.getText(textLoginMessage);
	}

}
