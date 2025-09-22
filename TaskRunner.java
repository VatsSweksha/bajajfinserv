package com.example.bajaj_finserv_task;

import com.example.bajaj_finserv_task.dto.SolutionRequest;
import com.example.bajaj_finserv_task.dto.WebhookRequest;
import com.example.bajaj_finserv_task.dto.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class TaskRunner implements CommandLineRunner {

    private final RestTemplate restTemplate;

    // SQL Query for ODD registration numbers
    private static final String SQL_QUERY_ODD = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1 ORDER BY p.AMOUNT DESC LIMIT 1;";

    // SQL Query for EVEN registration numbers
    private static final String SQL_QUERY_EVEN = "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, (SELECT COUNT(*) FROM EMPLOYEE e2 WHERE e2.DEPARTMENT = e1.DEPARTMENT AND e2.DOB > e1.DOB) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE e1 JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID ORDER BY e1.EMP_ID DESC;";

    public TaskRunner(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("🚀 Application started. Beginning task execution...");

        // --- Step 1: Generate Webhook ---
        // IMPORTANT: Replace these details with your own.
        WebhookRequest webhookRequest = new WebhookRequest(SwekshaVats, 2211301224, swekshagungun@gmail.com);
        String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        System.out.println("Sending POST request to generate webhook with regNo: " + webhookRequest.getRegNo());
        WebhookResponse webhookResponse = restTemplate.postForObject(generateUrl, webhookRequest, WebhookResponse.class);

        if (webhookResponse == null || webhookResponse.getAccessToken() == null) {
            System.err.println("Failed to get webhook URL or access token.");
            return;
        }
        System.out.println("✅ Webhook generated successfully.");

        // --- Step 2: Choose the SQL Query ---
        String regNo = webhookRequest.getRegNo();
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));

        String finalQuery;
        if (lastTwoDigits % 2 != 0) {
            finalQuery = SQL_QUERY_ODD;
            System.out.println("Registration number ends in ODD digits. Using Query 1.");
        } else {
            finalQuery = SQL_QUERY_EVEN;
            System.out.println("Registration number ends in EVEN digits. Using Query 2.");
        }
        System.out.println("Final SQL Query: " + finalQuery);

        // --- Step 3: Submit the Solution ---
        SolutionRequest solutionRequest = new SolutionRequest(finalQuery);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", webhookResponse.getAccessToken());

        HttpEntity<SolutionRequest> entity = new HttpEntity<>(solutionRequest, headers);
        String submitUrl = webhookResponse.getWebhookUrl();

        System.out.println("Submitting final query to the webhook URL...");
        ResponseEntity<String> submissionResponse = restTemplate.exchange(submitUrl, HttpMethod.POST, entity, String.class);

        System.out.println("✅ Submission complete.");
        System.out.println("Status Code: " + submissionResponse.getStatusCode());
        System.out.println("Response Body: " + submissionResponse.getBody());
    }
}