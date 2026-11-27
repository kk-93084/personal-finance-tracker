package com.financetracker;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@Transactional
class FinanceTrackerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .build();
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/transactions"))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/summary"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void registerLoginAndDuplicateEmailHandledCleanly() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Alice","email":"alice@example.com","password":"password123"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.token").isNotEmpty())
            .andExpect(jsonPath("$.user.email", is("alice@example.com")));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Alice 2","email":"ALICE@example.com","password":"password123"}
                    """))
            .andExpect(status().isConflict());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"password123"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"email":"alice@example.com","password":"wrongpass"}
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void fullTransactionBudgetSummaryFlowAndUserIsolation() throws Exception {
        String aliceToken = registerAndGetToken("Alice", "alice.flow@example.com");
        String bobToken = registerAndGetToken("Bob", "bob.flow@example.com");

        Long foodCategoryId = findCategoryId(aliceToken, "Food", "EXPENSE");
        Long salaryCategoryId = findCategoryId(aliceToken, "Salary", "INCOME");

        // Reject category/type mismatch
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"INCOME","categoryId":%d,"amount":100.00,"description":"Bad","transactionDate":"2026-11-05"}
                    """.formatted(foodCategoryId)))
            .andExpect(status().isBadRequest());

        // Alice logs income + expense in 2026-11
        mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"INCOME","categoryId":%d,"amount":3000.00,"description":"November Paycheck","transactionDate":"2026-11-01"}
                    """.formatted(salaryCategoryId)))
            .andExpect(status().isCreated());

        MvcResult expenseResult = mockMvc.perform(post("/api/transactions")
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"EXPENSE","categoryId":%d,"amount":120.50,"description":"Groceries","transactionDate":"2026-11-10"}
                    """.formatted(foodCategoryId)))
            .andExpect(status().isCreated())
            .andReturn();

        Long aliceTxId = objectMapper.readTree(expenseResult.getResponse().getContentAsString())
            .get("id").asLong();

        // Alice sets monthly budget for Food = 200.00
        MvcResult budgetResult = mockMvc.perform(put("/api/budgets?month=2026-11")
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"categoryId":%d,"monthlyLimit":200.00}
                    """.formatted(foodCategoryId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.spent", is(120.5)))
            .andExpect(jsonPath("$.remaining", is(79.5)))
            .andExpect(jsonPath("$.overBudget", is(false)))
            .andReturn();

        Long aliceBudgetId = objectMapper.readTree(budgetResult.getResponse().getContentAsString())
            .get("id").asLong();

        // Reject budget on INCOME category
        mockMvc.perform(put("/api/budgets")
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"categoryId":%d,"monthlyLimit":500.00}
                    """.formatted(salaryCategoryId)))
            .andExpect(status().isBadRequest());

        // Alice updates expense to 250.00 -> over budget
        mockMvc.perform(put("/api/transactions/" + aliceTxId)
                .header("Authorization", "Bearer " + aliceToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"EXPENSE","categoryId":%d,"amount":250.00,"description":"Groceries + Dinner","transactionDate":"2026-11-10"}
                    """.formatted(foodCategoryId)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.amount", is(250.0)));

        // Monthly summary reflects updated totals and overBudget=true
        mockMvc.perform(get("/api/summary?month=2026-11")
                .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalIncome", is(3000.0)))
            .andExpect(jsonPath("$.totalExpense", is(250.0)))
            .andExpect(jsonPath("$.netBalance", is(2750.0)))
            .andExpect(jsonPath("$.budgets", hasSize(1)))
            .andExpect(jsonPath("$.budgets[0].remaining", is(-50.0)))
            .andExpect(jsonPath("$.budgets[0].overBudget", is(true)));

        // Bob cannot see, edit, or delete Alice's records
        mockMvc.perform(get("/api/transactions?month=2026-11")
                .header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(put("/api/transactions/" + aliceTxId)
                .header("Authorization", "Bearer " + bobToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"type":"EXPENSE","categoryId":%d,"amount":1.00,"description":"Hacked","transactionDate":"2026-11-10"}
                    """.formatted(foodCategoryId)))
            .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/transactions/" + aliceTxId)
                .header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/budgets/" + aliceBudgetId)
                .header("Authorization", "Bearer " + bobToken))
            .andExpect(status().isNotFound());

        // Alice can delete her own transaction and budget
        mockMvc.perform(delete("/api/transactions/" + aliceTxId)
                .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isNoContent());

        mockMvc.perform(delete("/api/budgets/" + aliceBudgetId)
                .header("Authorization", "Bearer " + aliceToken))
            .andExpect(status().isNoContent());
    }

    private String registerAndGetToken(String name, String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"%s","email":"%s","password":"password123"}
                    """.formatted(name, email)))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private Long findCategoryId(String token, String name, String type) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/categories?type=" + type)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode array = objectMapper.readTree(result.getResponse().getContentAsString());
        for (JsonNode node : array) {
            if (name.equalsIgnoreCase(node.get("name").asText())) {
                return node.get("id").asLong();
            }
        }
        throw new IllegalStateException("Category not found: " + name);
    }
}
