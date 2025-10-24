package com.expenses.ExpenseTracker;

import org.springframework.web.bind.annotation.*;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.*;

@RestController
@RequestMapping("/expenses") // All endpoints start with /expenses
@CrossOrigin(origins = "*")
public class ExpenseController {

    private final DynamoDbClient dynamoDb;

    public ExpenseController() {
        this.dynamoDb = DynamoDbClient.builder()
                .region(software.amazon.awssdk.regions.Region.AP_SOUTH_1)
                .build();
    }

    // Add a new expense
    @PostMapping
    public Map<String, String> addExpense(@RequestBody Expense expense) {
        expense.setExpenseId(UUID.randomUUID().toString());

        Map<String, AttributeValue> item = new HashMap<>();
        item.put("expenseId", AttributeValue.builder().s(expense.getExpenseId()).build());
        item.put("amount", AttributeValue.builder().n(String.valueOf(expense.getAmount())).build());
        item.put("category", AttributeValue.builder().s(expense.getCategory()).build());
        item.put("description", AttributeValue.builder().s(expense.getDescription()).build());
        item.put("date", AttributeValue.builder().s(expense.getDate()).build());

        PutItemRequest request = PutItemRequest.builder()
                .tableName("Expenses")
                .item(item)
                .build();

        dynamoDb.putItem(request);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense added successfully!");
        response.put("expenseId", expense.getExpenseId());
        return response;
    }

    // Get all expenses
    @GetMapping
    public List<Expense> getExpenses() {
        ScanRequest scanRequest = ScanRequest.builder()
                .tableName("Expenses")
                .build();
        ScanResponse response = dynamoDb.scan(scanRequest);

        List<Expense> expenses = new ArrayList<>();
        for (Map<String, AttributeValue> item : response.items()) {
            Expense e = new Expense();
            e.setExpenseId(item.get("expenseId").s());
            e.setAmount(Double.parseDouble(item.get("amount").n()));
            e.setCategory(item.get("category").s());
            e.setDescription(item.get("description").s());
            e.setDate(item.get("date").s());
            expenses.add(e);
        }
        return expenses;
    }


    // Root mapping to show simple JSON message instead of white label
    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense Tracker API is running! Use /expenses to GET or POST data.");
        return response;
    }
}
