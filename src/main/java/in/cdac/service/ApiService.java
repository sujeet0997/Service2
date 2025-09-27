package in.cdac.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class ApiService {

    @Value("${uidai.subscription.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String sendData(String data) {
 
        return restTemplate.postForObject(apiUrl, data, String.class);
    }
}
