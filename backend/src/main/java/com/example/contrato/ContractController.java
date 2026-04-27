package com.example.contrato;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
public class ContractController {

    @Value("${anthropic.api.key:}")
    private String apiKey;

    private final OkHttpClient client = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostMapping("/generate-contract")
public ResponseEntity<byte[]> generateContract(@Valid @org.springframework.web.bind.annotation.RequestBody ContractRequest request) throws IOException {
        String contractText = generateContractText(request);
        byte[] docxBytes = createDocx(contractText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "contrato.docx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(docxBytes);
    }

    private String generateContractText(ContractRequest request) throws IOException {
        String prompt = buildPrompt(request);

        if (apiKey == null || apiKey.isBlank()) {
            return buildFallbackContract(request);
        }

        ObjectNode jsonNode = objectMapper.createObjectNode();
        jsonNode.put("model", "claude-3-haiku-20240307");
        jsonNode.put("max_tokens", 2000);

        ArrayNode messages = jsonNode.putArray("messages");
        ObjectNode message = messages.addObject();
        message.put("role", "user");

        ObjectNode contentNode = message.putArray("content").addObject();
        contentNode.put("type", "text");
        contentNode.put("text", prompt);

        String json = objectMapper.writeValueAsString(jsonNode);

        RequestBody body = RequestBody.create(json, okhttp3.MediaType.parse("application/json"));
        Request req = new Request.Builder()
                .url("https://api.anthropic.com/v1/messages")
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", "2023-06-01")
                .post(body)
                .build();

        try (Response response = client.newCall(req).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No response body";
                throw new IOException("Claude API error: HTTP " + response.code() + " - " + errorBody);
            }
            String responseBody = response.body().string();
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode content = root.path("content");
            if (content.isArray() && content.size() > 0) {
                return content.get(0).path("text").asText();
            }
            throw new IOException("Unexpected response format from Claude API");
        }
    }

    private String buildPrompt(ContractRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("Genera un contrato de alquiler formal y profesional en español con los siguientes datos:\n\n");
        sb.append("- Inquilino: ").append(request.getTenantName()).append("\n");
        if (request.getTenantDni() != null && !request.getTenantDni().isBlank()) {
            sb.append("- DNI Inquilino: ").append(request.getTenantDni()).append("\n");
        }
        sb.append("- Arrendador: ").append(request.getLandlordName()).append("\n");
        if (request.getLandlordDni() != null && !request.getLandlordDni().isBlank()) {
            sb.append("- DNI Arrendador: ").append(request.getLandlordDni()).append("\n");
        }
        sb.append("- Dirección de la propiedad: ").append(request.getPropertyAddress()).append("\n");
        sb.append("- Monto de alquiler: ").append(request.getRentAmount()).append("\n");
        if (request.getDepositAmount() != null && !request.getDepositAmount().isBlank()) {
            sb.append("- Depósito de garantía: ").append(request.getDepositAmount()).append("\n");
        }
        sb.append("- Frecuencia de pago: ").append(request.getPaymentFrequency()).append("\n");
        sb.append("- Fecha de inicio: ").append(request.getStartDate()).append("\n");
        sb.append("- Fecha de fin: ").append(request.getEndDate()).append("\n");
        if (request.getSpecialClauses() != null && !request.getSpecialClauses().isBlank()) {
            sb.append("- Cláusulas especiales: ").append(request.getSpecialClauses()).append("\n");
        }
        sb.append("\nEl contrato debe incluir cláusulas estándar de contrato de alquiler, ser formal, claro y completo.");
        return sb.toString();
    }

    private String buildFallbackContract(ContractRequest request) {
        StringBuilder sb = new StringBuilder();
        sb.append("CONTRATO DE ALQUILER\n\n");
        sb.append("ENTRE LAS PARTES:\n\n");
        sb.append("ARRENDADOR: ").append(request.getLandlordName()).append("\n");
        if (request.getLandlordDni() != null && !request.getLandlordDni().isBlank()) {
            sb.append("DNI: ").append(request.getLandlordDni()).append("\n");
        }
        sb.append("\nE INQUILINO: ").append(request.getTenantName()).append("\n");
        if (request.getTenantDni() != null && !request.getTenantDni().isBlank()) {
            sb.append("DNI: ").append(request.getTenantDni()).append("\n");
        }
        sb.append("\n1. OBJETO DEL CONTRATO\n");
        sb.append("El arrendador cede en alquiler al inquilino la propiedad ubicada en: ")
          .append(request.getPropertyAddress()).append(".\n\n");
        sb.append("2. PLAZO\n");
        sb.append("El contrato tiene vigencia desde ").append(request.getStartDate())
          .append(" hasta ").append(request.getEndDate()).append(".\n\n");
        sb.append("3. CANON DE ALQUILER\n");
        sb.append("El inquilino pagará al arrendador la suma de ").append(request.getRentAmount())
          .append(" con frecuencia ").append(request.getPaymentFrequency().toLowerCase()).append(".\n");
        if (request.getDepositAmount() != null && !request.getDepositAmount().isBlank()) {
            sb.append("Depósito de garantía: ").append(request.getDepositAmount()).append(".\n");
        }
        sb.append("\n4. OBLIGACIONES DEL INQUILINO\n");
        sb.append("- Pagar el alquiler en tiempo y forma.\n");
        sb.append("- Mantener el inmueble en buenas condiciones.\n");
        sb.append("- Respetar las normas de convivencia y legislación vigente.\n");
        sb.append("- No realizar modificaciones sin consentimiento del arrendador.\n\n");
        sb.append("5. OBLIGACIONES DEL ARRENDADOR\n");
        sb.append("- Entregar la propiedad en condiciones habitables.\n");
        sb.append("- Realizar las reparaciones necesarias no imputables al inquilino.\n");
        sb.append("- Respetar la privacidad del inquilino.\n\n");
        if (request.getSpecialClauses() != null && !request.getSpecialClauses().isBlank()) {
            sb.append("6. CLÁUSULAS ESPECIALES\n");
            sb.append(request.getSpecialClauses()).append("\n\n");
        }
        sb.append("\nFIRMAS:\n\n");
        sb.append("_________________________          _________________________\n");
        sb.append("      ARRENDADOR                         INQUILINO\n");
        return sb.toString();
    }

    private byte[] createDocx(String text) throws IOException {
        XWPFDocument document = new XWPFDocument();

        String[] lines = text.split("\n");
        for (String line : lines) {
            XWPFParagraph paragraph = document.createParagraph();
            XWPFRun run = paragraph.createRun();
            run.setFontSize(12);
            run.setFontFamily("Calibri");
            if (line.trim().startsWith("CONTRATO") || line.trim().startsWith("ENTRE") || line.trim().startsWith("1.") ||
                line.trim().startsWith("2.") || line.trim().startsWith("3.") || line.trim().startsWith("4.") ||
                line.trim().startsWith("5.") || line.trim().startsWith("6.") || line.trim().startsWith("FIRMAS")) {
                run.setBold(true);
                if (line.trim().startsWith("CONTRATO")) {
                    run.setFontSize(16);
                    paragraph.setAlignment(org.apache.poi.xwpf.usermodel.ParagraphAlignment.CENTER);
                }
            }
            run.setText(line.isEmpty() ? " " : line);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        document.write(out);
        document.close();
        return out.toByteArray();
    }
}
