package com.omrbranch.constants;

/**
 * ConfigKeys
 * ==========
 * Centralized constants for Config.properties keys.
 *
 * Purpose:
 * -> Avoid hard-coded strings
 * -> Prevent typos in config access
 * -> Single source of truth for config keys
 *
 * NOTE:
 * -> This does NOT replace Config.properties
 * -> Only key names are stored here
 */
public final class ConfigKeys {

  private ConfigKeys() {
    // Prevent instantiation
  }

  // ----------------------------------------------------------
  // ENVIRONMENT
  // ----------------------------------------------------------
  public static final String ENVIRONMENT = "environment";
  public static final String QA_URL = "qaUrl";
  public static final String UAT_URL = "uatUrl";
  public static final String PROD_URL = "prodUrl";

  // ----------------------------------------------------------
  // RUN TARGET & PLATFORM
  // ----------------------------------------------------------
  public static final String RUN_TARGET = "runTarget";
  public static final String MOBILE_PLATFORM = "mobilePlatform";

  // ----------------------------------------------------------
  // EXECUTION FLAGS
  // ----------------------------------------------------------
  public static final String RUN_MOBILE_APP = "runMobileApp";
  public static final String RUN_MOBILE_BROWSER = "runMobileBrowser";

  public static final String HYBRID_FLOW_ORDER = "hybridFlowOrder";
  public static final String CLOSE_APP_BEFORE_BROWSER = "closeAppBeforeBrowser";
  public static final String CLOSE_BROWSER_AFTER_FLOW = "closeBrowserAfterFlow";

  // ----------------------------------------------------------
  // APPIUM - COMMON
  // ----------------------------------------------------------
  public static final String APPIUM_SERVER_URL = "appiumServerUrl";
  public static final String NO_RESET = "noReset";
  public static final String FULL_RESET = "fullReset";
  public static final String NEW_COMMAND_TIMEOUT = "newCommandTimeout";
  public static final String TIMEOUT = "timeout";

  // ----------------------------------------------------------
  // ANDROID - LOCAL
  // ----------------------------------------------------------
  public static final String ANDROID_AUTOMATION_NAME = "androidAutomationName";
  public static final String ANDROID_DEVICE_NAME = "androidDeviceName";
  public static final String ANDROID_UDID = "androidUdid";
  public static final String ANDROID_APP_PACKAGE = "androidAppPackage";
  public static final String ANDROID_APP_ACTIVITY = "androidAppActivity";
  public static final String ANDROID_BROWSER_NAME = "androidBrowserName";
  public static final String ANDROID_CHROME_ARGS = "androidChromeArgs";

  // ----------------------------------------------------------
  // IOS - LOCAL
  // ----------------------------------------------------------
  public static final String IOS_AUTOMATION_NAME = "iosAutomationName";
  public static final String IOS_DEVICE_NAME = "iosDeviceName";
  public static final String IOS_UDID = "iosUdid";
  public static final String IOS_BUNDLE_ID = "iosBundleId";
  public static final String IOS_BROWSER_NAME = "iosBrowserName";
  public static final String IOS_WDA_LOCAL_PORT = "iosWdaLocalPort";
  public static final String IOS_USE_NEW_WDA = "iosUseNewWDA";

  // ----------------------------------------------------------
  // BROWSERSTACK - COMMON
  // ----------------------------------------------------------
  public static final String BS_USER = "bsUser";
  public static final String BS_KEY = "bsKey";
  public static final String BS_SERVER_URL = "bsServerUrl";

  public static final String BS_PROJECT = "bsProject";
  public static final String BS_BUILD = "bsBuild";
  public static final String BS_SESSION_NAME = "bsSessionName";

  public static final String BS_REAL_MOBILE = "bsRealMobile";
  public static final String BS_DEBUG = "bsDebug";
  public static final String BS_NETWORK_LOGS = "bsNetworkLogs";
  public static final String BS_DEVICE_LOGS = "bsDeviceLogs";
  public static final String BS_CONSOLE_LOGS = "bsConsoleLogs";

  // ----------------------------------------------------------
  // BROWSERSTACK - ANDROID
  // ----------------------------------------------------------
  public static final String BS_ANDROID_DEVICE = "bsAndroidDevice";
  public static final String BS_ANDROID_OS_VERSION = "bsAndroidOsVersion";
  public static final String BS_ANDROID_BROWSER_NAME = "bsAndroidBrowserName";
  public static final String BS_ANDROID_APP_URL = "bsAndroidAppUrl";

  // ----------------------------------------------------------
  // BROWSERSTACK - IOS
  // ----------------------------------------------------------
  public static final String BS_IOS_DEVICE = "bsIosDevice";
  public static final String BS_IOS_OS_VERSION = "bsIosOsVersion";
  public static final String BS_IOS_BROWSER_NAME = "bsIosBrowserName";
  public static final String BS_IOS_APP_URL = "bsIosAppUrl";

  // ----------------------------------------------------------
  // REPORTING
  // ----------------------------------------------------------
  public static final String JSON_FILE_PATH = "jsonFilePath";
  public static final String JVM_FILE_PATH = "jvmFilePath";
  public static final String SCREENSHOT_PATH = "screenshotPath";

  public static final String REPORT_AUTHOR = "reportAuthor";
  public static final String PROJECT_NAME = "projectName";
}

