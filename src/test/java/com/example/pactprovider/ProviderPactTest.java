package com.example.pactprovider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import au.com.dius.pact.provider.junitsupport.loader.PactBrokerAuth;
import au.com.dius.pact.provider.spring.junit5.PactVerificationSpringProvider;
import com.example.pactprovider.entity.Product;
import com.example.pactprovider.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestPropertySource(properties = "server.port=8080")
@Provider("product-provider") // Must match exactly the provider name in the published Pact
@PactBroker(
        url = "https://research-d52824d7.pactflow.io",
        authentication = @PactBrokerAuth(token = "${PACT_BROKER_TOKEN}")
)
public class ProviderPactTest {

    @Mock // Use @MockBean to replace the actual service in the Spring Context
    private ProductService productService;

    @BeforeEach
    void setup(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", 8080));

        // Use the pactUrl from the webhook if it exists, otherwise it falls back to Broker defaults
        String pactUrl = System.getProperty("pact.filter.pacturl");
        if (pactUrl != null) {
            System.out.println("Verifying specific pact from URL: " + pactUrl);
        }

        System.setProperty("pact.verifier.publishResults", "true");
        System.setProperty("pact.provider.version", System.getenv("GITHUB_SHA") != null ? System.getenv("GITHUB_SHA") : "local");
    }

    @TestTemplate
    @ExtendWith(PactVerificationSpringProvider.class)
    void pactVerificationTestTemplate(PactVerificationContext context) {
        context.verifyInteraction();
    }

    @State("a product with ID 1 exists")
    public void setupProductWithId1() {
        // This is where you prepare your mock data
        Mockito.when(productService.getProductById(1L))
                .thenReturn(new Product(1L, "Product 1", 10.99));
    }
}