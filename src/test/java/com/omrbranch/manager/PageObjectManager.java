package com.omrbranch.manager;

import com.omrbranch.pages.BookHotelPage;
import com.omrbranch.pages.BookingConfirmationPage;
import com.omrbranch.pages.ExploreHotelPage;
import com.omrbranch.pages.LoginPage;
import com.omrbranch.pages.MyBookingPage;
import com.omrbranch.pages.SelectHotelPage;

/**
 * PageObjectManager ================= Responsible for: -> Creating and managing
 * Page Object instances -> Providing single instance per page (lazy
 * initialization)
 *
 * Used in: -> StepDefinition classes
 *
 * Design Pattern: -> Factory + Singleton (per test execution)
 */
public class PageObjectManager {

  private LoginPage loginPage;
  private ExploreHotelPage exploreHotelPage;
  private SelectHotelPage selectHotelPage;
  private BookHotelPage bookHotelPage;
  private BookingConfirmationPage bookingConfirmationPage;
  private MyBookingPage myBookingPage;

  // ----------------------------------------------------------
  // PAGE GETTERS (Lazy Initialization)
  // ----------------------------------------------------------

  public LoginPage getLoginPage() {
    if (loginPage == null) {
      loginPage = new LoginPage();
    }
    return loginPage;
  }

  public ExploreHotelPage getExploreHotelPage() {
    if (exploreHotelPage == null) {
      exploreHotelPage = new ExploreHotelPage();
    }
    return exploreHotelPage;
  }

  public SelectHotelPage getSelectHotelPage() {
    if (selectHotelPage == null) {
      selectHotelPage = new SelectHotelPage();
    }
    return selectHotelPage;
  }

  public BookHotelPage getBookHotelPage() {
    if (bookHotelPage == null) {
      bookHotelPage = new BookHotelPage();
    }
    return bookHotelPage;
  }

  public BookingConfirmationPage getBookingConfirmationPage() {
    if (bookingConfirmationPage == null) {
      bookingConfirmationPage = new BookingConfirmationPage();
    }
    return bookingConfirmationPage;
  }

  public MyBookingPage getMyBookingPage() {
    if (myBookingPage == null) {
      myBookingPage = new MyBookingPage();
    }
    return myBookingPage;
  }
}

