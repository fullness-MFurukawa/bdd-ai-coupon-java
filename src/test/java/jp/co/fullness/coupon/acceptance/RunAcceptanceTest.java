package jp.co.fullness.coupon.acceptance;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * 受け入れテストの起動クラス。
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.acceptance")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.coupon.acceptance")
public class RunAcceptanceTest {
}
