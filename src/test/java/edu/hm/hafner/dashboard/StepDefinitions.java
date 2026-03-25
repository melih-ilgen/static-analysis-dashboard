package edu.hm.hafner.dashboard;

import static org.assertj.core.api.Assertions.*;

import edu.umd.cs.findbugs.annotations.CheckForNull;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.cucumber.spring.CucumberContextConfiguration;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Step definitions for the Cucumber tests.
 *
 * @author Ullrich Hafner
 */
@SpringBootTest
@AutoConfigureMockMvc
@EntityScan(basePackages = "edu.hm.hafner.dashboard.persistence")
@CucumberContextConfiguration
@SuppressWarnings({"checkstyle:MissingJavadocMethod", "PMD.SignatureDeclareThrowsException"})
public class StepDefinitions {
    @Autowired
    private MockMvc mockMvc;

    @CheckForNull
    private MvcResult result;

    private MvcResult getResult() {
        return Objects.requireNonNull(result);
    }

    @When("the client calls {string}")
    public void theClientCalls(final String url) throws Exception {
        MockHttpServletRequestBuilder builder = MockMvcRequestBuilders.get(url);

        result = mockMvc.perform(builder).andReturn();
    }

    @Then("the client receives status code of {int}")
    public void theClientReceivesStatusCodeOf(final int status) {
        assertThat(getResult().getResponse().getStatus()).isEqualTo(status);
    }

    @And("the content type is {string}")
    public void theContentTypeIs(final String type) {
        assertThat(getResult().getResponse().getContentType()).isEqualTo(type);
    }

    @And("the view has the name {string}")
    public void theViewHasTheId(final String view) {
        var modelAndView = assertThat(getResult().getModelAndView()).isNotNull().actual();
        assertThat(modelAndView.getViewName()).isEqualTo(view);
    }
}
