
package jar;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
public class CropController {

    @Value("${KINDWISE_API_KEY:}")
    private String apiKey;

    private final RestClient client = RestClient.create();

    @PostMapping(
        value = "/api/crop-identification",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> identify(
        @RequestParam("image") MultipartFile image
    ) throws Exception {

        if (apiKey.isBlank()) {
            return ResponseEntity.status(503)
                .body(Map.of("error", "API key not configured."));
        }

        String photo = Base64.getEncoder()
            .encodeToString(image.getBytes());

        String result = client.post()
            .uri("https://crop.kindwise.com/api/v1/identification")
            .header("Api-Key", apiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("images", List.of(photo)))
            .retrieve()
            .body(String.class);

        return ResponseEntity.ok(result);
    }
}
