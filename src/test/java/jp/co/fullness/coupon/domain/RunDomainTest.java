package jp.co.fullness.coupon.domain;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * ドメイン層の単体テストの起動クラス。
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.domain")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "jp.co.fullness.coupon.domain")
public class RunDomainTest {
}
